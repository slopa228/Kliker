package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.GameCatalog
import com.example.data.GameMath
import com.example.data.GameSettings
import com.example.data.GameState
import com.example.data.GameStorage
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class AnimalClickerGameTest {

    @Test
    fun allTenAnimalsExistInExactOrderAndAssetsAreBundled() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val expectedOrder = listOf(
            "Муравей" to "animals/01_ant.png",
            "Мышь" to "animals/02_mouse.png",
            "Кролик" to "animals/03_rabbit.png",
            "Кот" to "animals/04_cat.png",
            "Лиса" to "animals/05_fox.png",
            "Собака" to "animals/06_dog.png",
            "Волк" to "animals/07_wolf.png",
            "Лев" to "animals/08_lion.png",
            "Медведь" to "animals/09_bear.png",
            "Слон" to "animals/10_elephant.png"
        )

        assertEquals(10, GameCatalog.animals.size)
        expectedOrder.forEachIndexed { index, (nameRu, assetPath) ->
            val animal = GameCatalog.animals[index]
            assertEquals(index + 1, animal.id)
            assertEquals(nameRu, animal.nameRu)
            assertEquals(assetPath, animal.assetPath)
            // Confirm asset opens offline cleanly
            val bytes = context.assets.open(assetPath).use { it.readBytes() }
            assertTrue("Asset $assetPath should not be empty", bytes.size > 1000)
            // Confirm PNG magic header
            assertEquals(0x89.toByte(), bytes[0])
            assertEquals(0x50.toByte(), bytes[1])
            assertEquals(0x4E.toByte(), bytes[2])
            assertEquals(0x47.toByte(), bytes[3])
        }

        // Confirm monotonic progression: each next animal is more expensive and yields more coins
        for (i in 1 until GameCatalog.animals.size) {
            val prev = GameCatalog.animals[i - 1]
            val curr = GameCatalog.animals[i]
            assertTrue(curr.unlockCost > prev.unlockCost)
            assertTrue(curr.baseCoinsPerTap > prev.baseCoinsPerTap)
            assertTrue(curr.baseCoinsPerSec > prev.baseCoinsPerSec)
        }
    }

    @Test
    fun offlineStoragePersistsAndResetsCompleteGameState() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val storage = GameStorage(context)

        val saved = GameState(
            coins = 12345.5,
            totalCoinsEarned = 54321.0,
            totalTaps = 777L,
            selectedAnimalId = 4,
            unlockedAnimalIds = setOf(1, 2, 3, 4),
            animalLevels = mapOf(1 to 5, 2 to 3, 3 to 2, 4 to 4),
            upgradeLevels = mapOf("tap_boost" to 3, "auto_income" to 2, "global_multiplier" to 1),
            claimedAchievementIds = setOf("taps_100", "unlock_new"),
            settings = GameSettings(
                soundEnabled = false,
                musicEnabled = true,
                vibrationEnabled = false,
                animationsEnabled = true
            )
        )

        storage.save(saved)
        val restored = storage.load()

        assertEquals(saved.coins, restored.coins, 0.001)
        assertEquals(saved.totalCoinsEarned, restored.totalCoinsEarned, 0.001)
        assertEquals(saved.totalTaps, restored.totalTaps)
        assertEquals(saved.selectedAnimalId, restored.selectedAnimalId)
        assertEquals(saved.unlockedAnimalIds, restored.unlockedAnimalIds)
        assertEquals(saved.animalLevels, restored.animalLevels)
        assertEquals(saved.upgradeLevels, restored.upgradeLevels)
        assertEquals(saved.claimedAchievementIds, restored.claimedAchievementIds)
        assertEquals(saved.settings, restored.settings)

        val afterReset = storage.reset()
        assertEquals(0.0, afterReset.coins, 0.001)
        assertEquals(1, afterReset.selectedAnimalId)
        assertEquals(setOf(1), afterReset.unlockedAnimalIds)
        assertEquals(0L, afterReset.totalTaps)
    }

    @Test
    fun progressionFormulasAndAchievementsWorkProperly() {
        val base = GameState()
        assertEquals(1.0, GameMath.coinsPerTap(base), 0.001)
        assertEquals(0.0, GameMath.coinsPerSecond(base), 0.001)

        val leveled = base.copy(
            totalTaps = 100L,
            totalCoinsEarned = 1_500.0,
            unlockedAnimalIds = setOf(1, 2),
            selectedAnimalId = 2,
            animalLevels = mapOf(1 to 2, 2 to 3),
            upgradeLevels = mapOf("tap_boost" to 2, "auto_income" to 1, "global_multiplier" to 1)
        )

        assertTrue(GameMath.coinsPerTap(leveled) > GameMath.coinsPerTap(base))
        assertTrue(GameMath.coinsPerSecond(leveled) > 0.0)

        val taps100 = GameCatalog.achievements.first { it.id == "taps_100" }
        val taps1000 = GameCatalog.achievements.first { it.id == "taps_1000" }
        assertTrue(GameMath.isAchievementReady(taps100, leveled))
        assertFalse(GameMath.isAchievementReady(taps1000, leveled))
    }
}
