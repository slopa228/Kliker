package com.example.data

import androidx.compose.ui.graphics.Color
import java.util.Calendar
import kotlin.math.pow
import kotlin.math.roundToLong
import kotlin.math.sqrt

data class AnimalDefinition(
    val id: Int,
    val nameRu: String,
    val assetPath: String,
    val unlockCost: Long,
    val baseCoinsPerTap: Double,
    val baseCoinsPerSec: Double,
    val baseLevelCost: Long,
    val levelCostFactor: Double = 1.48,
    val maxLevel: Int = 25,
    val auraColor: Color,
    val isSecret: Boolean = false,
    val secretCode: String? = null,
    val customSoundKey: String? = null
)

enum class UpgradeType {
    TAP_POWER,
    AUTO_INCOME,
    ANIMAL_STRENGTH,
    GLOBAL_MULTIPLIER
}

data class UpgradeDefinition(
    val id: String,
    val titleRu: String,
    val descriptionRu: String,
    val type: UpgradeType,
    val baseCost: Long,
    val costFactor: Double,
    val valuePerLevel: Double,
    val maxLevel: Int
)

enum class AchievementType {
    TAPS,
    TOTAL_COINS,
    UNLOCKED_ANIMALS,
    UPGRADES_BOUGHT,
    MAX_ANIMAL_LEVEL
}

data class AchievementDefinition(
    val id: String,
    val titleRu: String,
    val descriptionRu: String,
    val type: AchievementType,
    val targetValue: Long,
    val bonusCoins: Long
)

enum class BackgroundStyle {
    NEON,
    FOREST,
    SAVANNA,
    OCEAN,
    COSMOS
}

data class BackgroundTheme(
    val id: String,
    val nameRu: String,
    val descriptionRu: String,
    val cost: Long,
    val topColor: Color,
    val midColor: Color,
    val bottomColor: Color,
    val accentColor: Color,
    val style: BackgroundStyle
)

data class DailyRewardDay(
    val day: Int,
    val baseCoins: Long,
    val isGrand: Boolean = false
)

data class OfflineRewardInfo(
    val secondsAway: Long,
    val coinsEarned: Double
)

data class GameSettings(
    val soundEnabled: Boolean = true,
    val musicEnabled: Boolean = false,
    val vibrationEnabled: Boolean = true,
    val animationsEnabled: Boolean = true
)

data class GameState(
    val coins: Double = 0.0,
    val totalCoinsEarned: Double = 0.0,
    val runCoinsEarned: Double = 0.0,
    val totalTaps: Long = 0L,
    val selectedAnimalId: Int = 1,
    val unlockedAnimalIds: Set<Int> = setOf(1),
    val animalLevels: Map<Int, Int> = mapOf(1 to 1),
    val upgradeLevels: Map<String, Int> = emptyMap(),
    val claimedAchievementIds: Set<String> = emptySet(),
    val activatedCodes: Set<String> = emptySet(),
    val prestigeStars: Long = 0L,
    val prestigeCount: Int = 0,
    val dailyStreak: Int = 0,
    val lastDailyClaimDay: Long = 0L,
    val selectedBackgroundId: String = "obsidian",
    val unlockedBackgroundIds: Set<String> = setOf("obsidian"),
    val lastActiveTimestampMs: Long = 0L,
    val settings: GameSettings = GameSettings()
) {
    fun levelOf(animalId: Int): Int = animalLevels[animalId] ?: 1
    fun upgradeLevel(upgradeId: String): Int = upgradeLevels[upgradeId] ?: 0
    fun totalUpgradesBought(): Int = upgradeLevels.values.sum() +
        animalLevels.values.sumOf { (it - 1).coerceAtLeast(0) }
}

object GameCatalog {
    val animals: List<AnimalDefinition> = listOf(
        AnimalDefinition(
            id = 1,
            nameRu = "Муравей",
            assetPath = "animals/01_ant.png",
            unlockCost = 0L,
            baseCoinsPerTap = 1.0,
            baseCoinsPerSec = 0.0,
            baseLevelCost = 25L,
            auraColor = Color(0xFFFF4D2E)
        ),
        AnimalDefinition(
            id = 2,
            nameRu = "Мышь",
            assetPath = "animals/02_mouse.png",
            unlockCost = 100L,
            baseCoinsPerTap = 3.0,
            baseCoinsPerSec = 1.0,
            baseLevelCost = 70L,
            auraColor = Color(0xFFFFB74D)
        ),
        AnimalDefinition(
            id = 3,
            nameRu = "Кролик",
            assetPath = "animals/03_rabbit.png",
            unlockCost = 450L,
            baseCoinsPerTap = 7.0,
            baseCoinsPerSec = 3.0,
            baseLevelCost = 180L,
            auraColor = Color(0xFF00E676)
        ),
        AnimalDefinition(
            id = 4,
            nameRu = "Кот",
            assetPath = "animals/04_cat.png",
            unlockCost = 1_500L,
            baseCoinsPerTap = 15.0,
            baseCoinsPerSec = 8.0,
            baseLevelCost = 420L,
            auraColor = Color(0xFFFFD54F)
        ),
        AnimalDefinition(
            id = 5,
            nameRu = "Лиса",
            assetPath = "animals/05_fox.png",
            unlockCost = 4_800L,
            baseCoinsPerTap = 32.0,
            baseCoinsPerSec = 20.0,
            baseLevelCost = 1_100L,
            auraColor = Color(0xFF38BDF8)
        ),
        AnimalDefinition(
            id = 6,
            nameRu = "Собака",
            assetPath = "animals/06_dog.png",
            unlockCost = 14_000L,
            baseCoinsPerTap = 68.0,
            baseCoinsPerSec = 45.0,
            baseLevelCost = 2_800L,
            auraColor = Color(0xFF4ADE80)
        ),
        AnimalDefinition(
            id = 7,
            nameRu = "Волк",
            assetPath = "animals/07_wolf.png",
            unlockCost = 42_000L,
            baseCoinsPerTap = 145.0,
            baseCoinsPerSec = 105.0,
            baseLevelCost = 7_500L,
            auraColor = Color(0xFF60A5FA)
        ),
        AnimalDefinition(
            id = 8,
            nameRu = "Лев",
            assetPath = "animals/08_lion.png",
            unlockCost = 125_000L,
            baseCoinsPerTap = 320.0,
            baseCoinsPerSec = 240.0,
            baseLevelCost = 20_000L,
            auraColor = Color(0xFFA855F7)
        ),
        AnimalDefinition(
            id = 9,
            nameRu = "Медведь",
            assetPath = "animals/09_bear.png",
            unlockCost = 380_000L,
            baseCoinsPerTap = 720.0,
            baseCoinsPerSec = 560.0,
            baseLevelCost = 58_000L,
            auraColor = Color(0xFFE879F9)
        ),
        AnimalDefinition(
            id = 10,
            nameRu = "Слон",
            assetPath = "animals/10_elephant.png",
            unlockCost = 1_200_000L,
            baseCoinsPerTap = 1_650.0,
            baseCoinsPerSec = 1_350.0,
            baseLevelCost = 160_000L,
            auraColor = Color(0xFFF472B6)
        )
    )

    val upgrades: List<UpgradeDefinition> = listOf(
        UpgradeDefinition(
            id = "tap_boost",
            titleRu = "Сила нажатия",
            descriptionRu = "+2 монеты к каждому нажатию",
            type = UpgradeType.TAP_POWER,
            baseCost = 40L,
            costFactor = 1.55,
            valuePerLevel = 2.0,
            maxLevel = 50
        ),
        UpgradeDefinition(
            id = "auto_income",
            titleRu = "Автодоход",
            descriptionRu = "+2 монеты каждую секунду",
            type = UpgradeType.AUTO_INCOME,
            baseCost = 65L,
            costFactor = 1.58,
            valuePerLevel = 2.0,
            maxLevel = 50
        ),
        UpgradeDefinition(
            id = "animal_strength",
            titleRu = "Сила животного",
            descriptionRu = "+15% к базовому доходу питомца",
            type = UpgradeType.ANIMAL_STRENGTH,
            baseCost = 180L,
            costFactor = 1.72,
            valuePerLevel = 0.15,
            maxLevel = 30
        ),
        UpgradeDefinition(
            id = "global_multiplier",
            titleRu = "Общий заработок",
            descriptionRu = "+20% ко всем монетам в игре",
            type = UpgradeType.GLOBAL_MULTIPLIER,
            baseCost = 500L,
            costFactor = 1.88,
            valuePerLevel = 0.20,
            maxLevel = 25
        )
    )

    val achievements: List<AchievementDefinition> = listOf(
        AchievementDefinition(
            id = "taps_100",
            titleRu = "Первая сотня",
            descriptionRu = "Сделайте 100 нажатий",
            type = AchievementType.TAPS,
            targetValue = 100L,
            bonusCoins = 150L
        ),
        AchievementDefinition(
            id = "taps_1000",
            titleRu = "Мастер клика",
            descriptionRu = "Сделайте 1 000 нажатий",
            type = AchievementType.TAPS,
            targetValue = 1_000L,
            bonusCoins = 1_200L
        ),
        AchievementDefinition(
            id = "coins_1000",
            titleRu = "Первая тысяча",
            descriptionRu = "Заработайте 1 000 монет",
            type = AchievementType.TOTAL_COINS,
            targetValue = 1_000L,
            bonusCoins = 300L
        ),
        AchievementDefinition(
            id = "coins_10000",
            titleRu = "Золотой запас",
            descriptionRu = "Заработайте 10 000 монет",
            type = AchievementType.TOTAL_COINS,
            targetValue = 10_000L,
            bonusCoins = 2_500L
        ),
        AchievementDefinition(
            id = "unlock_new",
            titleRu = "Новый друг",
            descriptionRu = "Откройте новое животное",
            type = AchievementType.UNLOCKED_ANIMALS,
            targetValue = 2L,
            bonusCoins = 250L
        ),
        AchievementDefinition(
            id = "unlock_all",
            titleRu = "Вся коллекция",
            descriptionRu = "Откройте всех 10 животных",
            type = AchievementType.UNLOCKED_ANIMALS,
            targetValue = 10L,
            bonusCoins = 250_000L
        ),
        AchievementDefinition(
            id = "buy_upgrades_5",
            titleRu = "Путь силы",
            descriptionRu = "Купите 5 улучшений или уровней",
            type = AchievementType.UPGRADES_BOUGHT,
            targetValue = 5L,
            bonusCoins = 500L
        ),
        AchievementDefinition(
            id = "max_level",
            titleRu = "Абсолютный предел",
            descriptionRu = "Доведите любое животное до макс. уровня",
            type = AchievementType.MAX_ANIMAL_LEVEL,
            targetValue = 25L,
            bonusCoins = 50_000L
        )
    )

    val secretAnimals: List<AnimalDefinition> = listOf(
        AnimalDefinition(
            id = 101,
            nameRu = "Лягушка (Ква)",
            assetPath = "animals/secret_kva.jpg",
            unlockCost = 0L,
            baseCoinsPerTap = 100_000.0,
            baseCoinsPerSec = 10_000.0,
            baseLevelCost = 250_000L,
            auraColor = Color(0xFF39FF14),
            isSecret = true,
            secretCode = "kva",
            customSoundKey = "kva"
        ),
        AnimalDefinition(
            id = 102,
            nameRu = "Артём",
            assetPath = "animals/secret_artem.jpg",
            unlockCost = 0L,
            baseCoinsPerTap = 50_000.0,
            baseCoinsPerSec = 5_000.0,
            baseLevelCost = 50_000L,
            auraColor = Color(0xFF38BDF8),
            isSecret = true,
            secretCode = "artem",
            customSoundKey = null
        )
    )

    val backgrounds: List<BackgroundTheme> = listOf(
        BackgroundTheme(
            id = "obsidian",
            nameRu = "Неон",
            descriptionRu = "Классическая тёмная арена",
            cost = 0L,
            topColor = Color(0xFF101524),
            midColor = Color(0xFF0B0E17),
            bottomColor = Color(0xFF090B12),
            accentColor = Color(0xFFFFC107),
            style = BackgroundStyle.NEON
        ),
        BackgroundTheme(
            id = "forest",
            nameRu = "Ночной лес",
            descriptionRu = "Изумрудные сумерки и светлячки",
            cost = 2_500L,
            topColor = Color(0xFF0B251C),
            midColor = Color(0xFF071A14),
            bottomColor = Color(0xFF040F0B),
            accentColor = Color(0xFF10E584),
            style = BackgroundStyle.FOREST
        ),
        BackgroundTheme(
            id = "savanna",
            nameRu = "Саванна",
            descriptionRu = "Золотой закат и тёплая пыльца",
            cost = 15_000L,
            topColor = Color(0xFF351A10),
            midColor = Color(0xFF21100B),
            bottomColor = Color(0xFF120906),
            accentColor = Color(0xFFFF9800),
            style = BackgroundStyle.SAVANNA
        ),
        BackgroundTheme(
            id = "ocean",
            nameRu = "Океан",
            descriptionRu = "Глубинный сапфир и пузырьки",
            cost = 60_000L,
            topColor = Color(0xFF0B2239),
            midColor = Color(0xFF061626),
            bottomColor = Color(0xFF030C17),
            accentColor = Color(0xFF38BDF8),
            style = BackgroundStyle.OCEAN
        ),
        BackgroundTheme(
            id = "cosmos",
            nameRu = "Космос",
            descriptionRu = "Галактика со звёздной пылью",
            cost = 200_000L,
            topColor = Color(0xFF22113B),
            midColor = Color(0xFF130924),
            bottomColor = Color(0xFF080412),
            accentColor = Color(0xFFE879F9),
            style = BackgroundStyle.COSMOS
        )
    )

    val dailyRewards: List<DailyRewardDay> = listOf(
        DailyRewardDay(1, 250L),
        DailyRewardDay(2, 600L),
        DailyRewardDay(3, 1_200L),
        DailyRewardDay(4, 2_500L),
        DailyRewardDay(5, 5_000L),
        DailyRewardDay(6, 10_000L),
        DailyRewardDay(7, 25_000L, isGrand = true)
    )

    val allAnimals: List<AnimalDefinition> = animals + secretAnimals

    private val animalsById: Map<Int, AnimalDefinition> = allAnimals.associateBy { it.id }
    private val backgroundsById: Map<String, BackgroundTheme> = backgrounds.associateBy { it.id }
    private val secretsByCode: Map<String, AnimalDefinition> = secretAnimals
        .mapNotNull { animal -> animal.secretCode?.lowercase()?.let { it to animal } }
        .toMap()
    private val dailyRewardsByDay: Map<Int, DailyRewardDay> = dailyRewards.associateBy { it.day }

    fun animalById(id: Int): AnimalDefinition = animalsById[id] ?: animals.first()
    fun backgroundById(id: String): BackgroundTheme = backgroundsById[id] ?: backgrounds.first()
    fun dailyRewardByDay(day: Int): DailyRewardDay = dailyRewardsByDay[day] ?: dailyRewards.first()
    fun secretByCode(rawCode: String): AnimalDefinition? {
        val normalized = rawCode.trim().lowercase()
        if (normalized.isEmpty()) return null
        return secretsByCode[normalized]
    }
}

object GameMath {
    const val OFFLINE_MIN_SECONDS = 60L
    const val OFFLINE_MAX_SECONDS = 8L * 3600L
    const val OFFLINE_EFFICIENCY = 0.50
    const val CRIT_CHANCE = 0.03
    const val CRIT_MULTIPLIER = 10.0
    const val PRESTIGE_COIN_THRESHOLD = 1_000_000.0
    const val PRESTIGE_STAR_BONUS = 0.25

    fun animalLevelUpCost(animal: AnimalDefinition, currentLevel: Int): Long {
        if (currentLevel >= animal.maxLevel) return Long.MAX_VALUE
        val raw = animal.baseLevelCost * animal.levelCostFactor.pow((currentLevel - 1).coerceAtLeast(0))
        return raw.roundToLong().coerceAtLeast(1L)
    }

    fun upgradeCost(upgrade: UpgradeDefinition, currentLevel: Int): Long {
        if (currentLevel >= upgrade.maxLevel) return Long.MAX_VALUE
        val raw = upgrade.baseCost * upgrade.costFactor.pow(currentLevel.coerceAtLeast(0))
        return raw.roundToLong().coerceAtLeast(1L)
    }

    fun prestigeMultiplier(state: GameState): Double =
        1.0 + state.prestigeStars * PRESTIGE_STAR_BONUS

    fun globalMultiplier(state: GameState): Double {
        val lvl = state.upgradeLevel("global_multiplier")
        return (1.0 + lvl * 0.20) * prestigeMultiplier(state)
    }

    fun animalStrengthMultiplier(state: GameState): Double {
        val lvl = state.upgradeLevel("animal_strength")
        return 1.0 + lvl * 0.15
    }

    fun coinsPerTap(state: GameState, boostMultiplier: Double = 1.0): Double {
        val animal = GameCatalog.animalById(state.selectedAnimalId)
        val animalLevel = state.levelOf(animal.id)
        val levelMult = 1.0 + (animalLevel - 1) * 0.28
        val tapBonus = state.upgradeLevel("tap_boost") * 2.0
        val animalPower = animal.baseCoinsPerTap * levelMult * animalStrengthMultiplier(state)
        return (animalPower + tapBonus) * globalMultiplier(state) * boostMultiplier
    }

    fun coinsPerSecond(state: GameState, boostMultiplier: Double = 1.0): Double {
        val animalStrength = animalStrengthMultiplier(state)
        val fromAnimals = state.unlockedAnimalIds.sumOf { id ->
            val animal = GameCatalog.animalById(id)
            val level = state.levelOf(id)
            val levelMult = 1.0 + (level - 1) * 0.22
            animal.baseCoinsPerSec * levelMult * animalStrength
        }
        val autoBonus = state.upgradeLevel("auto_income") * 2.0
        return (fromAnimals + autoBonus) * globalMultiplier(state) * boostMultiplier
    }

    fun animalEffectiveTap(animal: AnimalDefinition, state: GameState): Double {
        val level = state.levelOf(animal.id)
        val levelMult = 1.0 + (level - 1) * 0.28
        val tapBonus = state.upgradeLevel("tap_boost") * 2.0
        return (animal.baseCoinsPerTap * levelMult * animalStrengthMultiplier(state) + tapBonus) *
            globalMultiplier(state)
    }

    fun animalEffectiveSec(animal: AnimalDefinition, state: GameState): Double {
        val level = state.levelOf(animal.id)
        val levelMult = 1.0 + (level - 1) * 0.22
        return animal.baseCoinsPerSec * levelMult * animalStrengthMultiplier(state) * globalMultiplier(state)
    }

    fun comboMultiplier(meter: Float): Int = when {
        meter >= 0.92f -> 5
        meter >= 0.72f -> 4
        meter >= 0.48f -> 3
        meter >= 0.24f -> 2
        else -> 1
    }

    fun canPrestige(state: GameState): Boolean {
        val allStandardUnlocked = state.unlockedAnimalIds.count { it in 1..10 } >= GameCatalog.animals.size
        return allStandardUnlocked || state.runCoinsEarned >= PRESTIGE_COIN_THRESHOLD
    }

    fun pendingPrestigeStars(state: GameState): Long {
        if (!canPrestige(state)) return 0L
        val fromCoins = sqrt((state.runCoinsEarned.coerceAtLeast(0.0)) / 250_000.0).toLong()
        return fromCoins.coerceAtLeast(1L)
    }

    fun nextLockedAnimal(state: GameState): AnimalDefinition? =
        GameCatalog.animals.firstOrNull { it.id !in state.unlockedAnimalIds }

    fun achievementProgress(def: AchievementDefinition, state: GameState): Long = when (def.type) {
        AchievementType.TAPS -> state.totalTaps
        AchievementType.TOTAL_COINS -> state.totalCoinsEarned.toLong()
        AchievementType.UNLOCKED_ANIMALS -> state.unlockedAnimalIds.count { id -> id in 1..10 }.toLong()
        AchievementType.UPGRADES_BOUGHT -> state.totalUpgradesBought().toLong()
        AchievementType.MAX_ANIMAL_LEVEL -> state.animalLevels.values.maxOrNull()?.toLong() ?: 1L
    }

    fun isAchievementReady(def: AchievementDefinition, state: GameState): Boolean =
        def.id !in state.claimedAchievementIds && achievementProgress(def, state) >= def.targetValue

    fun claimableAchievementsCount(state: GameState): Int =
        GameCatalog.achievements.count { isAchievementReady(it, state) }

    fun localEpochDay(nowMs: Long = System.currentTimeMillis()): Long {
        val cal = Calendar.getInstance().apply { timeInMillis = nowMs }
        val year = cal.get(Calendar.YEAR)
        val dayOfYear = cal.get(Calendar.DAY_OF_YEAR)
        return year.toLong() * 1000L + dayOfYear.toLong()
    }

    fun isConsecutiveDay(lastDay: Long, todayDay: Long): Boolean {
        if (lastDay <= 0L) return false
        if (todayDay == lastDay + 1L) return true
        // Handle year rollover (e.g. Dec 31 -> Jan 1)
        val lastYear = lastDay / 1000L
        val todayYear = todayDay / 1000L
        val todayDoy = todayDay % 1000L
        return todayYear == lastYear + 1L && todayDoy == 1L
    }

    fun isDailyRewardAvailable(state: GameState, todayDay: Long = localEpochDay()): Boolean =
        state.lastDailyClaimDay != todayDay

    fun nextDailyRewardDay(state: GameState, todayDay: Long = localEpochDay()): Int {
        if (state.lastDailyClaimDay == todayDay) {
            return state.dailyStreak.coerceIn(1, 7)
        }
        return if (isConsecutiveDay(state.lastDailyClaimDay, todayDay)) {
            ((state.dailyStreak % 7) + 1)
        } else {
            1
        }
    }

    fun dailyRewardCoins(day: Int, state: GameState): Long {
        val def = GameCatalog.dailyRewardByDay(day)
        return (def.baseCoins * prestigeMultiplier(state)).roundToLong()
    }

    fun computeOfflineEarnings(state: GameState, nowMs: Long = System.currentTimeMillis()): OfflineRewardInfo? {
        if (state.lastActiveTimestampMs <= 0L) return null
        val elapsedSec = ((nowMs - state.lastActiveTimestampMs) / 1000L).coerceAtLeast(0L)
        if (elapsedSec < OFFLINE_MIN_SECONDS) return null
        val cappedSec = elapsedSec.coerceAtMost(OFFLINE_MAX_SECONDS)
        val cps = coinsPerSecond(state)
        if (cps <= 0.0) return null
        val earned = cps * cappedSec * OFFLINE_EFFICIENCY
        return if (earned >= 1.0) OfflineRewardInfo(cappedSec, earned) else null
    }
}

object NumberFormatter {
    fun format(value: Double): String {
        val abs = kotlin.math.abs(value)
        return when {
            abs >= 1_000_000_000.0 -> formatScaled(value / 1_000_000_000.0, 2, "B")
            abs >= 1_000_000.0 -> formatScaled(value / 1_000_000.0, 2, "M")
            abs >= 10_000.0 -> formatScaled(value / 1_000.0, 1, "K")
            abs >= 1_000.0 -> formatWithSpaces(value.roundToLong())
            else -> {
                val rounded = value.roundToLong()
                if (abs(value - rounded.toDouble()) < 0.0001) {
                    rounded.toString()
                } else {
                    formatScaled(value, 1, "")
                }
            }
        }
    }

    private fun abs(v: Double): Double = kotlin.math.abs(v)

    private fun formatScaled(value: Double, decimals: Int, suffix: String): String {
        val factor = if (decimals == 2) 100.0 else 10.0
        val scaled = (value * factor).roundToLong()
        val negative = scaled < 0L
        val absScaled = if (negative) -scaled else scaled
        val divisor = factor.toLong()
        val intPart = absScaled / divisor
        val fracPart = absScaled % divisor
        val sb = StringBuilder(12)
        if (negative) sb.append('-')
        sb.append(intPart)
        sb.append(',')
        if (decimals == 2 && fracPart < 10L) sb.append('0')
        sb.append(fracPart)
        if (suffix.isNotEmpty()) sb.append(suffix)
        return sb.toString()
    }

    fun formatLong(value: Long): String = format(value.toDouble())

    fun formatDurationRu(totalSeconds: Long): String {
        val hours = totalSeconds / 3600L
        val minutes = (totalSeconds % 3600L) / 60L
        return when {
            hours > 0 && minutes > 0 -> "$hours ч $minutes мин"
            hours > 0 -> "$hours ч"
            else -> "$minutes мин"
        }
    }

    private fun formatWithSpaces(value: Long): String {
        val s = value.toString()
        val sb = StringBuilder()
        var count = 0
        for (i in s.length - 1 downTo 0) {
            sb.append(s[i])
            count++
            if (count % 3 == 0 && i != 0 && s[i - 1] != '-') sb.append(' ')
        }
        return sb.reverse().toString()
    }
}
