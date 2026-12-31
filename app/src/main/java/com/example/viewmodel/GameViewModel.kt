package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.SoundAndHapticsManager
import com.example.data.AchievementDefinition
import com.example.data.AnimalDefinition
import com.example.data.BackgroundTheme
import com.example.data.GameCatalog
import com.example.data.GameMath
import com.example.data.GameState
import com.example.data.GameStorage
import com.example.data.NumberFormatter
import com.example.data.OfflineRewardInfo
import com.example.data.UpgradeDefinition
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.math.max
import kotlin.random.Random

enum class GameTab(val labelRu: String) {
    PLAY("Игра"),
    SHOP("Магазин"),
    UPGRADES("Прокачка"),
    ACHIEVEMENTS("Награды"),
    SETTINGS("Опции")
}

data class FloatingCoinText(
    val id: Long,
    val text: String,
    val offsetXFraction: Float,
    val offsetYFraction: Float,
    val createdAtMs: Long,
    val isCrit: Boolean = false
)

enum class GoldenBonusType {
    COIN_BURST,
    DOUBLE_BOOST
}

data class GoldenBonusOrb(
    val id: Long,
    val type: GoldenBonusType,
    val startYFraction: Float,
    val spawnTimeMs: Long,
    val durationMs: Long = 9_500L,
    val fromLeft: Boolean = true
)

data class BannerNotice(
    val id: Long,
    val title: String,
    val subtitle: String,
    val isAchievement: Boolean = false
)

class GameViewModel(application: Application) : AndroidViewModel(application) {
    private val storage = GameStorage(application.applicationContext)
    private val audio = SoundAndHapticsManager(application.applicationContext)

    private val _state = MutableStateFlow(storage.load())
    val state: StateFlow<GameState> = _state.asStateFlow()

    private val _currentTab = MutableStateFlow(GameTab.PLAY)
    val currentTab: StateFlow<GameTab> = _currentTab.asStateFlow()

    private val _floatingCoins = MutableStateFlow<List<FloatingCoinText>>(emptyList())
    val floatingCoins: StateFlow<List<FloatingCoinText>> = _floatingCoins.asStateFlow()

    private val _banner = MutableStateFlow<BannerNotice?>(null)
    val banner: StateFlow<BannerNotice?> = _banner.asStateFlow()

    private val _comboMeter = MutableStateFlow(0f)
    val comboMeter: StateFlow<Float> = _comboMeter.asStateFlow()

    private val _boostRemainingSeconds = MutableStateFlow(0)
    val boostRemainingSeconds: StateFlow<Int> = _boostRemainingSeconds.asStateFlow()

    private val _activeGoldenBonus = MutableStateFlow<GoldenBonusOrb?>(null)
    val activeGoldenBonus: StateFlow<GoldenBonusOrb?> = _activeGoldenBonus.asStateFlow()

    private val _offlineReward = MutableStateFlow<OfflineRewardInfo?>(null)
    val offlineReward: StateFlow<OfflineRewardInfo?> = _offlineReward.asStateFlow()

    private var lastPopupId = 0L
    private var lastBannerId = 0L
    private var lastOrbId = 0L
    private var lastSaveMs = 0L
    private var lastTapMs = 0L
    private var boostEndTimeMs = 0L
    private var nextBonusSpawnMs = 0L
    private val saveLock = Any()
    private val notifiedReadyAchievements = mutableSetOf<String>()

    init {
        val initial = _state.value
        GameCatalog.achievements.forEach { ach ->
            if (GameMath.isAchievementReady(ach, initial)) {
                notifiedReadyAchievements.add(ach.id)
            }
        }
        val now = System.currentTimeMillis()
        checkOfflineReward(now)
        scheduleNextGoldenBonus(now, minSec = 32, maxSec = 48)
        audio.setMusicEnabled(initial.settings.musicEnabled)
        startGameLoop()
    }

    private fun startGameLoop() {
        viewModelScope.launch {
            var tickCount = 0
            while (true) {
                delay(200L)
                tickCount++
                val now = System.currentTimeMillis()

                // Boost countdown
                val boostLeft = ((boostEndTimeMs - now) / 1000L).toInt().coerceAtLeast(0)
                if (boostLeft != _boostRemainingSeconds.value) {
                    _boostRemainingSeconds.value = boostLeft
                }
                val boostMult = if (boostLeft > 0) 2.0 else 1.0

                // Passive income tick
                val current = _state.value
                val cps = GameMath.coinsPerSecond(current, boostMult)
                if (cps > 0.0) {
                    val delta = cps * 0.2
                    _state.update { s ->
                        s.copy(
                            coins = s.coins + delta,
                            totalCoinsEarned = s.totalCoinsEarned + delta,
                            runCoinsEarned = s.runCoinsEarned + delta
                        )
                    }
                    if (tickCount % 5 == 0) {
                        checkNewAchievementNotifications(_state.value)
                    }
                    if (tickCount % 25 == 0) {
                        saveAsync()
                    }
                }

                // Combo meter decay after short pause
                val idleMs = now - lastTapMs
                val curCombo = _comboMeter.value
                if (curCombo > 0f && idleMs > 550L) {
                    val decay = if (idleMs > 1_400L) 0.065f else 0.025f
                    _comboMeter.value = (curCombo - decay).coerceAtLeast(0f)
                }

                // Golden Bonus orb lifecycle
                val orb = _activeGoldenBonus.value
                if (orb != null && now - orb.spawnTimeMs >= orb.durationMs) {
                    _activeGoldenBonus.value = null
                    scheduleNextGoldenBonus(now, minSec = 45, maxSec = 70)
                } else if (orb == null && _currentTab.value == GameTab.PLAY && now >= nextBonusSpawnMs) {
                    val type = if (Random.nextFloat() < 0.45f) GoldenBonusType.DOUBLE_BOOST else GoldenBonusType.COIN_BURST
                    _activeGoldenBonus.value = GoldenBonusOrb(
                        id = ++lastOrbId,
                        type = type,
                        startYFraction = 0.24f + Random.nextFloat() * 0.34f,
                        spawnTimeMs = now,
                        durationMs = 9_500L,
                        fromLeft = Random.nextBoolean()
                    )
                }

                // Prune expired floating coin labels
                val activePopups = _floatingCoins.value
                if (activePopups.isNotEmpty()) {
                    val filtered = activePopups.filter { now - it.createdAtMs < 860L }
                    if (filtered.size != activePopups.size) {
                        _floatingCoins.value = filtered
                    }
                }

                // Auto-clear banner after 2.6 seconds
                val b = _banner.value
                if (b != null && now - b.id > 2_600L) {
                    _banner.value = null
                }
            }
        }
    }

    private fun scheduleNextGoldenBonus(nowMs: Long, minSec: Int, maxSec: Int) {
        val waitSec = Random.nextInt(minSec, maxSec + 1)
        nextBonusSpawnMs = nowMs + waitSec * 1_000L
    }

    private fun checkOfflineReward(nowMs: Long) {
        if (_offlineReward.value != null) return
        val reward = GameMath.computeOfflineEarnings(_state.value, nowMs)
        if (reward != null) {
            _offlineReward.value = reward
        }
    }

    fun collectOfflineReward() {
        val reward = _offlineReward.value ?: return
        _offlineReward.value = null
        val updated = _state.value.copy(
            coins = _state.value.coins + reward.coinsEarned,
            totalCoinsEarned = _state.value.totalCoinsEarned + reward.coinsEarned,
            runCoinsEarned = _state.value.runCoinsEarned + reward.coinsEarned,
            lastActiveTimestampMs = System.currentTimeMillis()
        )
        _state.value = updated
        audio.playAchievement(updated.settings.soundEnabled, updated.settings.vibrationEnabled)
        showBanner(
            title = "Оффлайн-доход собран!",
            subtitle = "+${NumberFormatter.format(reward.coinsEarned)} монет",
            isAchievement = true
        )
        checkNewAchievementNotifications(updated)
        saveNow()
    }

    fun selectTab(tab: GameTab) {
        _currentTab.value = tab
    }

    fun activeBoostMultiplier(): Double =
        if (_boostRemainingSeconds.value > 0) 2.0 else 1.0

    fun onAnimalTap(offsetXFraction: Float = 0.5f, offsetYFraction: Float = 0.42f) {
        val now = System.currentTimeMillis()
        lastTapMs = now

        val newCombo = (_comboMeter.value + 0.085f).coerceAtMost(1f)
        _comboMeter.value = newCombo
        val comboMult = GameMath.comboMultiplier(newCombo)
        val isCrit = Random.nextDouble() < GameMath.CRIT_CHANCE
        val boostMult = activeBoostMultiplier()
        val critMult = if (isCrit) GameMath.CRIT_MULTIPLIER else 1.0

        val current = _state.value
        val activeAnimal = GameCatalog.animalById(current.selectedAnimalId)
        val gain = GameMath.coinsPerTap(current, boostMult) * comboMult * critMult

        val updated = current.copy(
            coins = current.coins + gain,
            totalCoinsEarned = current.totalCoinsEarned + gain,
            runCoinsEarned = current.runCoinsEarned + gain,
            totalTaps = current.totalTaps + 1L
        )
        _state.value = updated

        if (isCrit) {
            audio.playSuccess(updated.settings.soundEnabled, updated.settings.vibrationEnabled)
        } else {
            audio.playTap(
                soundEnabled = updated.settings.soundEnabled,
                vibrationEnabled = updated.settings.vibrationEnabled,
                customSoundKey = activeAnimal.customSoundKey
            )
        }

        if (updated.settings.animationsEnabled) {
            val label = if (isCrit) {
                "КРИТ! +${NumberFormatter.format(gain)}"
            } else {
                "+${NumberFormatter.format(gain)}"
            }
            val popup = FloatingCoinText(
                id = ++lastPopupId,
                text = label,
                offsetXFraction = offsetXFraction.coerceIn(0.18f, 0.82f),
                offsetYFraction = offsetYFraction.coerceIn(0.20f, 0.72f),
                createdAtMs = now,
                isCrit = isCrit
            )
            _floatingCoins.update { list -> (list + popup).takeLast(10) }
        }

        checkNewAchievementNotifications(updated)

        if (now - lastSaveMs >= 2_500L) {
            saveAsync(updated)
        }
    }

    fun collectGoldenBonus() {
        val orb = _activeGoldenBonus.value ?: return
        val now = System.currentTimeMillis()
        _activeGoldenBonus.value = null
        scheduleNextGoldenBonus(now, minSec = 45, maxSec = 75)

        val current = _state.value
        when (orb.type) {
            GoldenBonusType.COIN_BURST -> {
                val boostMult = activeBoostMultiplier()
                val reward = max(
                    100.0,
                    GameMath.coinsPerTap(current, boostMult) * 30.0 +
                        GameMath.coinsPerSecond(current, boostMult) * 20.0
                )
                val updated = current.copy(
                    coins = current.coins + reward,
                    totalCoinsEarned = current.totalCoinsEarned + reward,
                    runCoinsEarned = current.runCoinsEarned + reward
                )
                _state.value = updated
                audio.playAchievement(updated.settings.soundEnabled, updated.settings.vibrationEnabled)
                showBanner(
                    title = "Золотой бонус!",
                    subtitle = "+${NumberFormatter.format(reward)} монет",
                    isAchievement = true
                )
                checkNewAchievementNotifications(updated)
                saveNow()
            }
            GoldenBonusType.DOUBLE_BOOST -> {
                boostEndTimeMs = max(boostEndTimeMs, now) + 30_000L
                _boostRemainingSeconds.value = ((boostEndTimeMs - now) / 1000L).toInt().coerceAtLeast(1)
                audio.playAchievement(current.settings.soundEnabled, current.settings.vibrationEnabled)
                showBanner(
                    title = "Буст ×2 активирован!",
                    subtitle = "Весь доход удвоен на 30 секунд",
                    isAchievement = true
                )
            }
        }
    }

    fun unlockOrSelectAnimal(animal: AnimalDefinition) {
        val current = _state.value
        if (animal.id in current.unlockedAnimalIds) {
            if (current.selectedAnimalId != animal.id) {
                val updated = current.copy(selectedAnimalId = animal.id)
                _state.value = updated
                audio.playTap(updated.settings.soundEnabled, updated.settings.vibrationEnabled)
                saveNow()
            }
            return
        }

        if (current.coins < animal.unlockCost) return

        val updated = current.copy(
            coins = (current.coins - animal.unlockCost).coerceAtLeast(0.0),
            unlockedAnimalIds = current.unlockedAnimalIds + animal.id,
            animalLevels = current.animalLevels + (animal.id to (current.animalLevels[animal.id] ?: 1)),
            selectedAnimalId = animal.id
        )
        _state.value = updated
        audio.playSuccess(updated.settings.soundEnabled, updated.settings.vibrationEnabled)
        showBanner(
            title = "Открыто: ${animal.nameRu}!",
            subtitle = "Новое животное выбрано для игры",
            isAchievement = false
        )
        checkNewAchievementNotifications(updated)
        saveNow()
    }

    fun unlockNextAnimal(): Boolean {
        val next = GameMath.nextLockedAnimal(_state.value) ?: return false
        if (_state.value.coins < next.unlockCost) return false
        unlockOrSelectAnimal(next)
        return true
    }

    fun levelUpAnimal(animal: AnimalDefinition) {
        val current = _state.value
        if (animal.id !in current.unlockedAnimalIds) return
        val lvl = current.levelOf(animal.id)
        if (lvl >= animal.maxLevel) return
        val cost = GameMath.animalLevelUpCost(animal, lvl)
        if (current.coins < cost) return

        val updated = current.copy(
            coins = (current.coins - cost).coerceAtLeast(0.0),
            animalLevels = current.animalLevels + (animal.id to (lvl + 1))
        )
        _state.value = updated
        audio.playSuccess(updated.settings.soundEnabled, updated.settings.vibrationEnabled)
        showBanner(
            title = "${animal.nameRu}: ур. ${lvl + 1}",
            subtitle = "Доход животного увеличен!",
            isAchievement = false
        )
        checkNewAchievementNotifications(updated)
        saveNow()
    }

    fun redeemCode(rawCode: String): Boolean {
        val trimmed = rawCode.trim()
        val secret = GameCatalog.secretByCode(trimmed)
        if (secret == null) {
            showBanner(
                title = "Неверный код",
                subtitle = "Проверьте правильность ввода кода",
                isAchievement = false
            )
            return false
        }

        val current = _state.value
        val codeKey = secret.secretCode!!.lowercase()
        val alreadyActive = codeKey in current.activatedCodes && secret.id in current.unlockedAnimalIds

        val updated = current.copy(
            unlockedAnimalIds = current.unlockedAnimalIds + secret.id,
            animalLevels = current.animalLevels + (secret.id to (current.animalLevels[secret.id] ?: 1)),
            selectedAnimalId = secret.id,
            activatedCodes = current.activatedCodes + codeKey
        )
        _state.value = updated
        saveNow()

        if (secret.customSoundKey != null) {
            audio.playCustomSound(secret.customSoundKey, updated.settings.soundEnabled)
        } else {
            audio.playSuccess(updated.settings.soundEnabled, updated.settings.vibrationEnabled)
        }

        showBanner(
            title = if (alreadyActive) "Уже открыто: ${secret.nameRu}" else "Секрет открыт: ${secret.nameRu}!",
            subtitle = "+${NumberFormatter.format(secret.baseCoinsPerTap)}/клик • +${NumberFormatter.format(secret.baseCoinsPerSec)}/сек",
            isAchievement = true
        )
        _currentTab.value = GameTab.PLAY
        return true
    }

    fun buyUpgrade(upgrade: UpgradeDefinition) {
        val current = _state.value
        val lvl = current.upgradeLevel(upgrade.id)
        if (lvl >= upgrade.maxLevel) return
        val cost = GameMath.upgradeCost(upgrade, lvl)
        if (current.coins < cost) return

        val updated = current.copy(
            coins = (current.coins - cost).coerceAtLeast(0.0),
            upgradeLevels = current.upgradeLevels + (upgrade.id to (lvl + 1))
        )
        _state.value = updated
        audio.playSuccess(updated.settings.soundEnabled, updated.settings.vibrationEnabled)
        checkNewAchievementNotifications(updated)
        saveNow()
    }

    fun claimAchievement(def: AchievementDefinition) {
        val current = _state.value
        if (!GameMath.isAchievementReady(def, current)) return

        val updated = current.copy(
            coins = current.coins + def.bonusCoins,
            totalCoinsEarned = current.totalCoinsEarned + def.bonusCoins,
            runCoinsEarned = current.runCoinsEarned + def.bonusCoins,
            claimedAchievementIds = current.claimedAchievementIds + def.id
        )
        _state.value = updated
        audio.playAchievement(updated.settings.soundEnabled, updated.settings.vibrationEnabled)
        showBanner(
            title = "Награда получена!",
            subtitle = "${def.titleRu}: +${NumberFormatter.formatLong(def.bonusCoins)} монет",
            isAchievement = true
        )
        checkNewAchievementNotifications(updated)
        saveNow()
    }

    fun claimDailyReward() {
        val current = _state.value
        val today = GameMath.localEpochDay()
        if (!GameMath.isDailyRewardAvailable(current, today)) return

        val rewardDay = GameMath.nextDailyRewardDay(current, today)
        val bonus = GameMath.dailyRewardCoins(rewardDay, current)
        val updated = current.copy(
            coins = current.coins + bonus,
            totalCoinsEarned = current.totalCoinsEarned + bonus,
            runCoinsEarned = current.runCoinsEarned + bonus,
            dailyStreak = rewardDay,
            lastDailyClaimDay = today
        )
        _state.value = updated
        audio.playAchievement(updated.settings.soundEnabled, updated.settings.vibrationEnabled)
        showBanner(
            title = "Ежедневный бонус: День $rewardDay!",
            subtitle = "+${NumberFormatter.formatLong(bonus)} монет",
            isAchievement = true
        )
        checkNewAchievementNotifications(updated)
        saveNow()
    }

    fun performPrestige(): Boolean {
        val current = _state.value
        if (!GameMath.canPrestige(current)) return false
        val gainedStars = GameMath.pendingPrestigeStars(current)

        val keptSecretIds = current.unlockedAnimalIds.filter { it >= 100 }.toSet()
        val keptSecretLevels = current.animalLevels.filterKeys { it in keptSecretIds }

        val updated = current.copy(
            coins = 0.0,
            runCoinsEarned = 0.0,
            selectedAnimalId = 1,
            unlockedAnimalIds = setOf(1) + keptSecretIds,
            animalLevels = mapOf(1 to 1) + keptSecretLevels,
            upgradeLevels = emptyMap(),
            prestigeStars = current.prestigeStars + gainedStars,
            prestigeCount = current.prestigeCount + 1
        )
        _state.value = updated
        _comboMeter.value = 0f
        boostEndTimeMs = 0L
        _boostRemainingSeconds.value = 0
        audio.playAchievement(updated.settings.soundEnabled, updated.settings.vibrationEnabled)
        showBanner(
            title = "Перерождение завершено!",
            subtitle = "+$gainedStars ⭐ навсегда (+${gainedStars * 25}% к доходу)",
            isAchievement = true
        )
        _currentTab.value = GameTab.PLAY
        saveNow()
        return true
    }

    fun unlockOrSelectBackground(theme: BackgroundTheme) {
        val current = _state.value
        if (theme.id in current.unlockedBackgroundIds) {
            if (current.selectedBackgroundId != theme.id) {
                val updated = current.copy(selectedBackgroundId = theme.id)
                _state.value = updated
                audio.playTap(updated.settings.soundEnabled, updated.settings.vibrationEnabled)
                saveNow()
            }
            return
        }
        if (current.coins < theme.cost) return
        val updated = current.copy(
            coins = (current.coins - theme.cost).coerceAtLeast(0.0),
            unlockedBackgroundIds = current.unlockedBackgroundIds + theme.id,
            selectedBackgroundId = theme.id
        )
        _state.value = updated
        audio.playSuccess(updated.settings.soundEnabled, updated.settings.vibrationEnabled)
        showBanner(
            title = "Фон открыт: ${theme.nameRu}",
            subtitle = "Арена обновлена!",
            isAchievement = false
        )
        saveNow()
    }

    fun toggleSound() {
        _state.update { s ->
            s.copy(settings = s.settings.copy(soundEnabled = !s.settings.soundEnabled))
        }
        saveNow()
    }

    fun toggleMusic() {
        _state.update { s ->
            val enabled = !s.settings.musicEnabled
            audio.setMusicEnabled(enabled)
            s.copy(settings = s.settings.copy(musicEnabled = enabled))
        }
        saveNow()
    }

    fun toggleVibration() {
        _state.update { s ->
            val enabled = !s.settings.vibrationEnabled
            if (enabled) audio.playTap(soundEnabled = false, vibrationEnabled = true)
            s.copy(settings = s.settings.copy(vibrationEnabled = enabled))
        }
        saveNow()
    }

    fun toggleAnimations() {
        _state.update { s ->
            val enabled = !s.settings.animationsEnabled
            if (!enabled) _floatingCoins.value = emptyList()
            s.copy(settings = s.settings.copy(animationsEnabled = enabled))
        }
        saveNow()
    }

    fun resetProgress() {
        notifiedReadyAchievements.clear()
        _floatingCoins.value = emptyList()
        _activeGoldenBonus.value = null
        _offlineReward.value = null
        _comboMeter.value = 0f
        boostEndTimeMs = 0L
        _boostRemainingSeconds.value = 0
        val fresh = storage.reset()
        audio.setMusicEnabled(fresh.settings.musicEnabled)
        _state.value = fresh
        _currentTab.value = GameTab.PLAY
        showBanner(
            title = "Прогресс сброшен",
            subtitle = "Игра начата заново с Муравья",
            isAchievement = false
        )
    }

    fun saveNow() {
        val now = System.currentTimeMillis()
        val stamped = _state.value.copy(lastActiveTimestampMs = now)
        synchronized(saveLock) {
            storage.save(stamped)
        }
        lastSaveMs = now
    }

    private fun saveAsync(snapshot: GameState = _state.value) {
        val now = System.currentTimeMillis()
        val stamped = snapshot.copy(lastActiveTimestampMs = now)
        lastSaveMs = now
        viewModelScope.launch(Dispatchers.IO) {
            synchronized(saveLock) {
                storage.save(stamped)
            }
        }
    }

    fun onAppPaused() {
        saveNow()
        audio.setMusicEnabled(false)
    }

    fun onAppResumed() {
        val now = System.currentTimeMillis()
        checkOfflineReward(now)
        audio.setMusicEnabled(_state.value.settings.musicEnabled)
    }

    private fun checkNewAchievementNotifications(state: GameState) {
        if (notifiedReadyAchievements.size >= GameCatalog.achievements.size) return
        GameCatalog.achievements.forEach { ach ->
            if (ach.id !in notifiedReadyAchievements && GameMath.isAchievementReady(ach, state)) {
                notifiedReadyAchievements.add(ach.id)
                showBanner(
                    title = "Достижение: ${ach.titleRu}",
                    subtitle = "Заберите +${NumberFormatter.formatLong(ach.bonusCoins)} монет в «Наградах»",
                    isAchievement = true
                )
            }
        }
    }

    private fun showBanner(title: String, subtitle: String, isAchievement: Boolean) {
        val now = System.currentTimeMillis()
        lastBannerId = now.coerceAtLeast(lastBannerId + 1)
        _banner.value = BannerNotice(
            id = lastBannerId,
            title = title,
            subtitle = subtitle,
            isAchievement = isAchievement
        )
    }

    override fun onCleared() {
        super.onCleared()
        saveNow()
        audio.release()
    }
}
