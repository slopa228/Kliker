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

    @Test
    fun secretCodeKvaUnlocksFrogWith100kPerTapAndPersists() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val frog = GameCatalog.secretByCode("  KVA ")
        assertTrue("Secret code kva should resolve", frog != null)
        assertEquals(100_000.0, frog!!.baseCoinsPerTap, 0.001)
        assertEquals(10_000.0, frog.baseCoinsPerSec, 0.001)
        assertEquals("kva", frog.customSoundKey)

        // Confirm frog image asset is bundled offline
        val bytes = context.assets.open(frog.assetPath).use { it.readBytes() }
        assertTrue("Frog asset should not be empty", bytes.size > 10_000)

        // Confirm sound raw resource exists
        val rawId = context.resources.getIdentifier("one_kva", "raw", context.packageName)
        assertTrue("R.raw.one_kva should exist", rawId != 0)

        val storage = GameStorage(context)
        val stateWithKva = GameState(
            selectedAnimalId = frog.id,
            unlockedAnimalIds = setOf(1, frog.id),
            animalLevels = mapOf(1 to 1, frog.id to 1),
            activatedCodes = setOf("kva")
        )
        assertEquals(100_000.0, GameMath.coinsPerTap(stateWithKva), 0.001)
        assertEquals(10_000.0, GameMath.coinsPerSecond(stateWithKva), 0.001)

        storage.save(stateWithKva)
        val loaded = storage.load()
        assertTrue("kva" in loaded.activatedCodes)
        assertTrue(frog.id in loaded.unlockedAnimalIds)
        assertEquals(frog.id, loaded.selectedAnimalId)
        storage.reset()
    }

    @Test
    fun secretCodeArtemUnlocksWith50kPerTapAndPersists() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val artem = GameCatalog.secretByCode("Artem")
        assertTrue("Secret code Artem should resolve case-insensitively", artem != null)
        assertEquals(50_000.0, artem!!.baseCoinsPerTap, 0.001)
        assertEquals(5_000.0, artem.baseCoinsPerSec, 0.001)
        assertEquals("animals/secret_artem.jpg", artem.assetPath)

        val bytes = context.assets.open(artem.assetPath).use { it.readBytes() }
        assertTrue("Artem asset should not be empty", bytes.size > 5_000)

        val stateWithArtem = GameState(
            selectedAnimalId = artem.id,
            unlockedAnimalIds = setOf(1, artem.id),
            animalLevels = mapOf(1 to 1, artem.id to 1),
            activatedCodes = setOf("artem")
        )
        assertEquals(50_000.0, GameMath.coinsPerTap(stateWithArtem), 0.001)
        assertEquals(5_000.0, GameMath.coinsPerSecond(stateWithArtem), 0.001)

        val storage = GameStorage(context)
        storage.save(stateWithArtem)
        val loaded = storage.load()
        assertTrue("artem" in loaded.activatedCodes)
        assertTrue(artem.id in loaded.unlockedAnimalIds)
        assertEquals(artem.id, loaded.selectedAnimalId)
        storage.reset()
    }

    @Test
    fun newMechanicsMathAndPersistenceWorkCorrectly() {
        // Combo tiers
        assertEquals(1, GameMath.comboMultiplier(0f))
        assertEquals(2, GameMath.comboMultiplier(0.30f))
        assertEquals(3, GameMath.comboMultiplier(0.55f))
        assertEquals(4, GameMath.comboMultiplier(0.80f))
        assertEquals(5, GameMath.comboMultiplier(0.95f))

        // Offline earnings capped at 8 hours with 50% efficiency
        val now = 1_700_000_000_000L
        val passiveState = GameState(
            unlockedAnimalIds = setOf(1, 2),
            animalLevels = mapOf(1 to 1, 2 to 1), // Mouse = 1 coin/sec
            lastActiveTimestampMs = now - (10L * 3600L * 1000L) // 10 hours ago -> cap to 8h
        )
        val offline = GameMath.computeOfflineEarnings(passiveState, now)
        assertTrue("Offline reward should be computed", offline != null)
        assertEquals(8L * 3600L, offline!!.secondsAway)
        assertEquals(8L * 3600L * 0.50, offline.coinsEarned, 0.01)

        // Prestige check
        val prestigeState = GameState(
            unlockedAnimalIds = (1..10).toSet(),
            runCoinsEarned = 1_000_000.0
        )
        assertTrue(GameMath.canPrestige(prestigeState))
        assertTrue(GameMath.pendingPrestigeStars(prestigeState) >= 2L)

        // Daily reward streak
        val today = 2026365L
        val yesterdayState = GameState(dailyStreak = 3, lastDailyClaimDay = 2026364L)
        assertTrue(GameMath.isDailyRewardAvailable(yesterdayState, today))
        assertEquals(4, GameMath.nextDailyRewardDay(yesterdayState, today))

        // Year rollover Dec 31 -> Jan 1
        val jan1 = 2027001L
        val dec31State = GameState(dailyStreak = 4, lastDailyClaimDay = 2026365L)
        assertTrue(GameMath.isConsecutiveDay(dec31State.lastDailyClaimDay, jan1))
        assertEquals(5, GameMath.nextDailyRewardDay(dec31State, jan1))

        // Persistence of new fields
        val context = ApplicationProvider.getApplicationContext<Context>()
        val storage = GameStorage(context)
        val full = GameState(
            coins = 999.0,
            runCoinsEarned = 1_500_000.0,
            prestigeStars = 4L,
            prestigeCount = 2,
            dailyStreak = 5,
            lastDailyClaimDay = today,
            selectedBackgroundId = "cosmos",
            unlockedBackgroundIds = setOf("obsidian", "forest", "cosmos"),
            lastActiveTimestampMs = now
        )
        storage.save(full)
        val restored = storage.load()
        assertEquals(4L, restored.prestigeStars)
        assertEquals(2, restored.prestigeCount)
        assertEquals(5, restored.dailyStreak)
        assertEquals(today, restored.lastDailyClaimDay)
        assertEquals("cosmos", restored.selectedBackgroundId)
        assertTrue("cosmos" in restored.unlockedBackgroundIds)
        assertEquals(now, restored.lastActiveTimestampMs)
        assertEquals(1_500_000.0, restored.runCoinsEarned, 0.01)
        storage.reset()
    }

    @Test
    fun customClickSoundAndBackgroundMusicAreBundled() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val clickResId = context.resources.getIdentifier("meme_click", "raw", context.packageName)
        val musicResId = context.resources.getIdentifier("bg_music", "raw", context.packageName)
        assertTrue("R.raw.meme_click should exist", clickResId != 0)
        assertTrue("R.raw.bg_music should exist", musicResId != 0)

        val clickBytes = context.resources.openRawResource(clickResId).use { it.readBytes() }
        val musicBytes = context.resources.openRawResource(musicResId).use { it.readBytes() }
        assertTrue("meme_click should not be empty", clickBytes.size > 10_000)
        assertTrue("bg_music should not be empty", musicBytes.size > 100_000)
    }

    @Test
    fun critChanceIsLoweredAndNumberFormatterMatchesExpectedOutput() {
        assertEquals(0.03, GameMath.CRIT_CHANCE, 0.0001)
        assertEquals("0", com.example.data.NumberFormatter.format(0.0))
        assertEquals("1,5", com.example.data.NumberFormatter.format(1.5))
        assertEquals("1 234", com.example.data.NumberFormatter.format(1234.0))
        assertEquals("12,5K", com.example.data.NumberFormatter.format(12_500.0))
        assertEquals("1,05M", com.example.data.NumberFormatter.format(1_050_000.0))
        assertEquals("2,40B", com.example.data.NumberFormatter.format(2_400_000_000.0))
    }
}

