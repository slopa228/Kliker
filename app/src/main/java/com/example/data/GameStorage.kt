package com.example.data

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

class GameStorage(context: Context) {
    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun load(): GameState {
        val raw = prefs.getString(KEY_STATE, null) ?: return GameState()
        return runCatching {
            val json = JSONObject(raw)
            val unlocked = mutableSetOf<Int>()
            val unlockedArr = json.optJSONArray("unlockedAnimalIds")
            if (unlockedArr != null) {
                for (i in 0 until unlockedArr.length()) {
                    unlocked.add(unlockedArr.getInt(i))
                }
            }
            if (unlocked.isEmpty()) unlocked.add(1)

            val animalLevels = mutableMapOf<Int, Int>()
            val levelsObj = json.optJSONObject("animalLevels")
            if (levelsObj != null) {
                val keys = levelsObj.keys()
                while (keys.hasNext()) {
                    val key = keys.next()
                    val id = key.toIntOrNull()
                    if (id != null) {
                        animalLevels[id] = levelsObj.optInt(key, 1).coerceAtLeast(1)
                    }
                }
            }
            if (!animalLevels.containsKey(1)) animalLevels[1] = 1

            val upgradeLevels = mutableMapOf<String, Int>()
            val upgradesObj = json.optJSONObject("upgradeLevels")
            if (upgradesObj != null) {
                val keys = upgradesObj.keys()
                while (keys.hasNext()) {
                    val key = keys.next()
                    upgradeLevels[key] = upgradesObj.optInt(key, 0).coerceAtLeast(0)
                }
            }

            val claimed = mutableSetOf<String>()
            val claimedArr = json.optJSONArray("claimedAchievementIds")
            if (claimedArr != null) {
                for (i in 0 until claimedArr.length()) {
                    claimed.add(claimedArr.getString(i))
                }
            }

            val activatedCodes = mutableSetOf<String>()
            val codesArr = json.optJSONArray("activatedCodes")
            if (codesArr != null) {
                for (i in 0 until codesArr.length()) {
                    activatedCodes.add(codesArr.getString(i))
                }
            }

            val unlockedBgs = mutableSetOf("obsidian")
            val bgArr = json.optJSONArray("unlockedBackgroundIds")
            if (bgArr != null) {
                for (i in 0 until bgArr.length()) {
                    unlockedBgs.add(bgArr.getString(i))
                }
            }

            val selectedBg = json.optString("selectedBackgroundId", "obsidian").let {
                if (it in unlockedBgs) it else "obsidian"
            }

            val settingsObj = json.optJSONObject("settings")
            val settings = if (settingsObj != null) {
                GameSettings(
                    soundEnabled = settingsObj.optBoolean("soundEnabled", true),
                    musicEnabled = settingsObj.optBoolean("musicEnabled", false),
                    vibrationEnabled = settingsObj.optBoolean("vibrationEnabled", true),
                    animationsEnabled = settingsObj.optBoolean("animationsEnabled", true)
                )
            } else {
                GameSettings()
            }

            val selectedId = json.optInt("selectedAnimalId", 1).let {
                if (it in unlocked) it else unlocked.minOrNull() ?: 1
            }

            val totalEarned = json.optDouble("totalCoinsEarned", 0.0).coerceAtLeast(0.0)
            val runEarned = json.optDouble("runCoinsEarned", totalEarned).coerceAtLeast(0.0)

            GameState(
                coins = json.optDouble("coins", 0.0).coerceAtLeast(0.0),
                totalCoinsEarned = totalEarned,
                runCoinsEarned = runEarned,
                totalTaps = json.optLong("totalTaps", 0L).coerceAtLeast(0L),
                selectedAnimalId = selectedId,
                unlockedAnimalIds = unlocked,
                animalLevels = animalLevels,
                upgradeLevels = upgradeLevels,
                claimedAchievementIds = claimed,
                activatedCodes = activatedCodes,
                prestigeStars = json.optLong("prestigeStars", 0L).coerceAtLeast(0L),
                prestigeCount = json.optInt("prestigeCount", 0).coerceAtLeast(0),
                dailyStreak = json.optInt("dailyStreak", 0).coerceAtLeast(0),
                lastDailyClaimDay = json.optLong("lastDailyClaimDay", 0L).coerceAtLeast(0L),
                selectedBackgroundId = selectedBg,
                unlockedBackgroundIds = unlockedBgs,
                lastActiveTimestampMs = json.optLong("lastActiveTimestampMs", 0L).coerceAtLeast(0L),
                settings = settings
            )
        }.getOrElse { GameState() }
    }

    fun save(state: GameState) {
        val json = JSONObject().apply {
            put("coins", state.coins)
            put("totalCoinsEarned", state.totalCoinsEarned)
            put("runCoinsEarned", state.runCoinsEarned)
            put("totalTaps", state.totalTaps)
            put("selectedAnimalId", state.selectedAnimalId)

            put("unlockedAnimalIds", JSONArray().apply {
                state.unlockedAnimalIds.sorted().forEach { put(it) }
            })

            put("animalLevels", JSONObject().apply {
                state.animalLevels.forEach { (id, level) -> put(id.toString(), level) }
            })

            put("upgradeLevels", JSONObject().apply {
                state.upgradeLevels.forEach { (id, level) -> put(id, level) }
            })

            put("claimedAchievementIds", JSONArray().apply {
                state.claimedAchievementIds.sorted().forEach { put(it) }
            })

            put("activatedCodes", JSONArray().apply {
                state.activatedCodes.sorted().forEach { put(it) }
            })

            put("prestigeStars", state.prestigeStars)
            put("prestigeCount", state.prestigeCount)
            put("dailyStreak", state.dailyStreak)
            put("lastDailyClaimDay", state.lastDailyClaimDay)
            put("selectedBackgroundId", state.selectedBackgroundId)
            put("unlockedBackgroundIds", JSONArray().apply {
                state.unlockedBackgroundIds.sorted().forEach { put(it) }
            })
            put("lastActiveTimestampMs", state.lastActiveTimestampMs)

            put("settings", JSONObject().apply {
                put("soundEnabled", state.settings.soundEnabled)
                put("musicEnabled", state.settings.musicEnabled)
                put("vibrationEnabled", state.settings.vibrationEnabled)
                put("animationsEnabled", state.settings.animationsEnabled)
            })
        }
        prefs.edit().putString(KEY_STATE, json.toString()).apply()
    }

    fun reset(): GameState {
        prefs.edit().remove(KEY_STATE).apply()
        return GameState()
    }

    companion object {
        private const val PREFS_NAME = "animal_clicker_save_v1"
        private const val KEY_STATE = "game_state_json"
    }
}
