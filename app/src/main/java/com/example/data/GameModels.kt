package com.example.data

import androidx.compose.ui.graphics.Color
import kotlin.math.pow
import kotlin.math.roundToLong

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

data class GameSettings(
    val soundEnabled: Boolean = true,
    val musicEnabled: Boolean = false,
    val vibrationEnabled: Boolean = true,
    val animationsEnabled: Boolean = true
)

data class GameState(
    val coins: Double = 0.0,
    val totalCoinsEarned: Double = 0.0,
    val totalTaps: Long = 0L,
    val selectedAnimalId: Int = 1,
    val unlockedAnimalIds: Set<Int> = setOf(1),
    val animalLevels: Map<Int, Int> = mapOf(1 to 1),
    val upgradeLevels: Map<String, Int> = emptyMap(),
    val claimedAchievementIds: Set<String> = emptySet(),
    val activatedCodes: Set<String> = emptySet(),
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

    val allAnimals: List<AnimalDefinition> = animals + secretAnimals

    fun animalById(id: Int): AnimalDefinition = allAnimals.firstOrNull { it.id == id } ?: animals.first()
    fun secretByCode(rawCode: String): AnimalDefinition? {
        val normalized = rawCode.trim().lowercase()
        if (normalized.isEmpty()) return null
        return secretAnimals.firstOrNull { it.secretCode?.lowercase() == normalized }
    }
}

object GameMath {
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

    fun globalMultiplier(state: GameState): Double {
        val lvl = state.upgradeLevel("global_multiplier")
        return 1.0 + lvl * 0.20
    }

    fun animalStrengthMultiplier(state: GameState): Double {
        val lvl = state.upgradeLevel("animal_strength")
        return 1.0 + lvl * 0.15
    }

    fun coinsPerTap(state: GameState): Double {
        val animal = GameCatalog.animalById(state.selectedAnimalId)
        val animalLevel = state.levelOf(animal.id)
        val levelMult = 1.0 + (animalLevel - 1) * 0.28
        val tapBonus = state.upgradeLevel("tap_boost") * 2.0
        val animalPower = animal.baseCoinsPerTap * levelMult * animalStrengthMultiplier(state)
        return (animalPower + tapBonus) * globalMultiplier(state)
    }

    fun coinsPerSecond(state: GameState): Double {
        val animalStrength = animalStrengthMultiplier(state)
        val fromAnimals = state.unlockedAnimalIds.sumOf { id ->
            val animal = GameCatalog.animalById(id)
            val level = state.levelOf(id)
            val levelMult = 1.0 + (level - 1) * 0.22
            animal.baseCoinsPerSec * levelMult * animalStrength
        }
        val autoBonus = state.upgradeLevel("auto_income") * 2.0
        return (fromAnimals + autoBonus) * globalMultiplier(state)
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
}

object NumberFormatter {
    fun format(value: Double): String {
        val abs = kotlin.math.abs(value)
        return when {
            abs >= 1_000_000_000.0 -> String.format(java.util.Locale.US, "%.2fB", value / 1_000_000_000.0)
                .replace('.', ',')
            abs >= 1_000_000.0 -> String.format(java.util.Locale.US, "%.2fM", value / 1_000_000.0)
                .replace('.', ',')
            abs >= 10_000.0 -> String.format(java.util.Locale.US, "%.1fK", value / 1_000.0)
                .replace('.', ',')
            abs >= 1_000.0 -> formatWithSpaces(value.roundToLong())
            value == value.roundToLong().toDouble() -> value.roundToLong().toString()
            else -> String.format(java.util.Locale.US, "%.1f", value).replace('.', ',')
        }
    }

    fun formatLong(value: Long): String = format(value.toDouble())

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
