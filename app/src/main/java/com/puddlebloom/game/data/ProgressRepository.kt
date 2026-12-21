package com.puddlebloom.game.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.puddlebloom.game.engine.DailyChallenge
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.puddleDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "puddle_bloom_progress"
)

/**
 * Persistent player progression stored locally with Jetpack DataStore.
 */
data class PlayerProgress(
    val currentLevel: Int = 1,
    val highestUnlockedLevel: Int = 1,
    val starsPerLevel: Map<Int, Int> = emptyMap(),
    val dailyStreak: Int = 0,
    val dailyLastPlayedDate: String? = null,
    val dailyBestDate: String? = null,
    val dailyBestStars: Int = 0,
    val dailyBestDrops: Int = 0,
    val freeHintLastUsedDate: String? = null,
    val soundEnabled: Boolean = true,
    val hapticsEnabled: Boolean = true,
    val hasSeenOnboarding: Boolean = false
) {
    val totalStars: Int get() = starsPerLevel.values.sum()

    fun isFreeHintAvailable(todayIso: String): Boolean {
        return freeHintLastUsedDate != todayIso
    }

    fun isDailyCompletedToday(todayIso: String): Boolean {
        return dailyBestDate == todayIso && dailyBestStars > 0
    }
}

class ProgressRepository(private val context: Context) {

    private object Keys {
        val CURRENT_LEVEL = intPreferencesKey("current_level")
        val HIGHEST_UNLOCKED = intPreferencesKey("highest_unlocked_level")
        val STARS_MAP = stringPreferencesKey("stars_per_level")
        val DAILY_STREAK = intPreferencesKey("daily_streak")
        val DAILY_LAST_PLAYED = stringPreferencesKey("daily_last_played_date")
        val DAILY_BEST_DATE = stringPreferencesKey("daily_best_date")
        val DAILY_BEST_STARS = intPreferencesKey("daily_best_stars")
        val DAILY_BEST_DROPS = intPreferencesKey("daily_best_drops")
        val FREE_HINT_DATE = stringPreferencesKey("free_hint_last_used_date")
        val SOUND_ENABLED = booleanPreferencesKey("sound_enabled")
        val HAPTICS_ENABLED = booleanPreferencesKey("haptics_enabled")
        val HAS_SEEN_ONBOARDING = booleanPreferencesKey("has_seen_onboarding")
    }

    val progressFlow: Flow<PlayerProgress> = context.puddleDataStore.data.map { prefs ->
        PlayerProgress(
            currentLevel = (prefs[Keys.CURRENT_LEVEL] ?: 1).coerceAtLeast(1),
            highestUnlockedLevel = (prefs[Keys.HIGHEST_UNLOCKED] ?: 1).coerceAtLeast(1),
            starsPerLevel = decodeStarsMap(prefs[Keys.STARS_MAP]),
            dailyStreak = prefs[Keys.DAILY_STREAK] ?: 0,
            dailyLastPlayedDate = prefs[Keys.DAILY_LAST_PLAYED],
            dailyBestDate = prefs[Keys.DAILY_BEST_DATE],
            dailyBestStars = prefs[Keys.DAILY_BEST_STARS] ?: 0,
            dailyBestDrops = prefs[Keys.DAILY_BEST_DROPS] ?: 0,
            freeHintLastUsedDate = prefs[Keys.FREE_HINT_DATE],
            soundEnabled = prefs[Keys.SOUND_ENABLED] ?: true,
            hapticsEnabled = prefs[Keys.HAPTICS_ENABLED] ?: true,
            hasSeenOnboarding = prefs[Keys.HAS_SEEN_ONBOARDING] ?: false
        )
    }

    suspend fun snapshot(): PlayerProgress = progressFlow.first()

    suspend fun setCurrentLevel(level: Int) {
        context.puddleDataStore.edit { prefs ->
            prefs[Keys.CURRENT_LEVEL] = level.coerceAtLeast(1)
        }
    }

    suspend fun recordLevelWin(levelNumber: Int, starsEarned: Int) {
        context.puddleDataStore.edit { prefs ->
            val currentMap = decodeStarsMap(prefs[Keys.STARS_MAP]).toMutableMap()
            val prevStars = currentMap[levelNumber] ?: 0
            if (starsEarned > prevStars) {
                currentMap[levelNumber] = starsEarned
            }
            prefs[Keys.STARS_MAP] = encodeStarsMap(currentMap)

            val prevUnlocked = prefs[Keys.HIGHEST_UNLOCKED] ?: 1
            if (levelNumber + 1 > prevUnlocked) {
                prefs[Keys.HIGHEST_UNLOCKED] = levelNumber + 1
            }
        }
    }

    /**
     * Records that the player played today's Daily Challenge (updates streak based on played, not won).
     */
    suspend fun recordDailyPlay(todayIso: String) {
        context.puddleDataStore.edit { prefs ->
            val currentStreak = prefs[Keys.DAILY_STREAK] ?: 0
            val lastPlayed = prefs[Keys.DAILY_LAST_PLAYED]
            val (newStreak, newDate) = DailyChallenge.recordDailyPlay(
                currentStreak = currentStreak,
                lastPlayedDateIso = lastPlayed,
                todayIso = todayIso
            )
            prefs[Keys.DAILY_STREAK] = newStreak
            prefs[Keys.DAILY_LAST_PLAYED] = newDate
        }
    }

    suspend fun recordDailyWin(todayIso: String, starsEarned: Int, dropsUsed: Int) {
        context.puddleDataStore.edit { prefs ->
            val existingDate = prefs[Keys.DAILY_BEST_DATE]
            val existingStars = if (existingDate == todayIso) (prefs[Keys.DAILY_BEST_STARS] ?: 0) else 0
            val existingDrops = if (existingDate == todayIso) (prefs[Keys.DAILY_BEST_DROPS] ?: Int.MAX_VALUE) else Int.MAX_VALUE

            if (existingDate != todayIso || starsEarned > existingStars || (starsEarned == existingStars && dropsUsed < existingDrops)) {
                prefs[Keys.DAILY_BEST_DATE] = todayIso
                prefs[Keys.DAILY_BEST_STARS] = starsEarned
                prefs[Keys.DAILY_BEST_DROPS] = dropsUsed
            }
        }
    }

    suspend fun consumeDailyFreeHint(todayIso: String) {
        context.puddleDataStore.edit { prefs ->
            prefs[Keys.FREE_HINT_DATE] = todayIso
        }
    }

    suspend fun setSoundEnabled(enabled: Boolean) {
        context.puddleDataStore.edit { prefs ->
            prefs[Keys.SOUND_ENABLED] = enabled
        }
    }

    suspend fun setHapticsEnabled(enabled: Boolean) {
        context.puddleDataStore.edit { prefs ->
            prefs[Keys.HAPTICS_ENABLED] = enabled
        }
    }

    suspend fun markOnboardingSeen() {
        context.puddleDataStore.edit { prefs ->
            prefs[Keys.HAS_SEEN_ONBOARDING] = true
        }
    }

    companion object {
        private fun encodeStarsMap(map: Map<Int, Int>): String {
            return map.entries
                .sortedBy { it.key }
                .joinToString(",") { "${it.key}:${it.value}" }
        }

        private fun decodeStarsMap(raw: String?): Map<Int, Int> {
            if (raw.isNullOrBlank()) return emptyMap()
            val out = LinkedHashMap<Int, Int>()
            for (part in raw.split(",")) {
                val kv = part.split(":")
                if (kv.size == 2) {
                    val lvl = kv[0].toIntOrNull()
                    val stars = kv[1].toIntOrNull()
                    if (lvl != null && stars != null && stars in 1..3) {
                        out[lvl] = stars
                    }
                }
            }
            return out
        }
    }
}
