package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.SoundAndHapticsManager
import com.example.data.AchievementDefinition
import com.example.data.AnimalDefinition
import com.example.data.GameCatalog
import com.example.data.GameMath
import com.example.data.GameState
import com.example.data.GameStorage
import com.example.data.NumberFormatter
import com.example.data.UpgradeDefinition
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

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
    val createdAtMs: Long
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

    private var lastPopupId = 0L
    private var lastBannerId = 0L
    private var lastSaveMs = 0L
    private val notifiedReadyAchievements = mutableSetOf<String>()

    init {
        val initial = _state.value
        GameCatalog.achievements.forEach { ach ->
            if (GameMath.isAchievementReady(ach, initial)) {
                notifiedReadyAchievements.add(ach.id)
            }
        }
        audio.setMusicEnabled(initial.settings.musicEnabled)
        startPassiveIncomeLoop()
    }

    private fun startPassiveIncomeLoop() {
        viewModelScope.launch {
            var tickCount = 0
            while (true) {
                delay(200L)
                tickCount++
                val current = _state.value
                val cps = GameMath.coinsPerSecond(current)
                if (cps > 0.0) {
                    val delta = cps * 0.2
                    _state.update { s ->
                        s.copy(
                            coins = s.coins + delta,
                            totalCoinsEarned = s.totalCoinsEarned + delta
                        )
                    }
                    checkNewAchievementNotifications(_state.value)
                    if (tickCount % 10 == 0) {
                        saveNow()
                    }
                }
                // Prune expired floating coin labels
                val now = System.currentTimeMillis()
                val activePopups = _floatingCoins.value
                if (activePopups.isNotEmpty()) {
                    val filtered = activePopups.filter { now - it.createdAtMs < 820L }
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

    fun selectTab(tab: GameTab) {
        _currentTab.value = tab
    }

    fun onAnimalTap(offsetXFraction: Float = 0.5f, offsetYFraction: Float = 0.42f) {
        val current = _state.value
        val activeAnimal = GameCatalog.animalById(current.selectedAnimalId)
        val gain = GameMath.coinsPerTap(current)
        val updated = current.copy(
            coins = current.coins + gain,
            totalCoinsEarned = current.totalCoinsEarned + gain,
            totalTaps = current.totalTaps + 1L
        )
        _state.value = updated

        audio.playTap(
            soundEnabled = updated.settings.soundEnabled,
            vibrationEnabled = updated.settings.vibrationEnabled,
            customSoundKey = activeAnimal.customSoundKey
        )

        if (updated.settings.animationsEnabled) {
            val now = System.currentTimeMillis()
            val popup = FloatingCoinText(
                id = ++lastPopupId,
                text = "+${NumberFormatter.format(gain)}",
                offsetXFraction = offsetXFraction.coerceIn(0.18f, 0.82f),
                offsetYFraction = offsetYFraction.coerceIn(0.20f, 0.72f),
                createdAtMs = now
            )
            _floatingCoins.update { list -> (list + popup).takeLast(12) }
        }

        checkNewAchievementNotifications(updated)

        val now = System.currentTimeMillis()
        if (now - lastSaveMs >= 1_200L) {
            saveNow()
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
            subtitle = "+${NumberFormatter.format(secret.baseCoinsPerTap)} монет за клик",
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
        storage.save(_state.value)
        lastSaveMs = System.currentTimeMillis()
    }

    fun onAppPaused() {
        saveNow()
        audio.setMusicEnabled(false)
    }

    fun onAppResumed() {
        audio.setMusicEnabled(_state.value.settings.musicEnabled)
    }

    private fun checkNewAchievementNotifications(state: GameState) {
        GameCatalog.achievements.forEach { ach ->
            if (GameMath.isAchievementReady(ach, state) && notifiedReadyAchievements.add(ach.id)) {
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
