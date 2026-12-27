package com.northfield.cantorpitch.data.prefs

import android.content.Context
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.northfield.cantorpitch.domain.model.ScaleTemperament
import com.northfield.cantorpitch.domain.model.ThemePreference
import java.time.LocalDate
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

private val Context.conservatoryDataStore by preferencesDataStore(name = "cantor_conservatory_prefs")

class ConservatoryPreferencesStore(
    private val context: Context,
) {
    private object Keys {
        val a4ReferenceHz = doublePreferencesKey("a4_reference_hz")
        val toleranceCents = intPreferencesKey("tolerance_cents")
        val temperament = stringPreferencesKey("temperament")
        val themePreference = stringPreferencesKey("theme_preference")
        val dynamicColorEnabled = booleanPreferencesKey("dynamic_color_enabled")
        val streakDays = intPreferencesKey("streak_days")
        val lastPracticeEpochDay = longPreferencesKey("last_practice_epoch_day")
        val lastAccuracyPercent = intPreferencesKey("last_accuracy_percent")
        val lastVibratoHz = doublePreferencesKey("last_vibrato_hz")
        val debugProPreview = booleanPreferencesKey("debug_pro_preview")
        val lastSyncedAtMs = longPreferencesKey("last_synced_at_ms")
        val transpositionSemitones = intPreferencesKey("transposition_semitones")
    }

    val preferencesFlow: Flow<ConservatoryPreferences> =
        context.conservatoryDataStore.data.map { mapPrefs(it) }

    suspend fun getSnapshot(): ConservatoryPreferences =
        withContext(Dispatchers.IO) {
            mapPrefs(context.conservatoryDataStore.data.first())
        }

    suspend fun setA4Reference(hz: Double) {
        withContext(Dispatchers.IO) {
            context.conservatoryDataStore.edit { it[Keys.a4ReferenceHz] = hz.coerceIn(430.0, 446.0) }
        }
    }

    suspend fun setToleranceCents(cents: Int) {
        withContext(Dispatchers.IO) {
            context.conservatoryDataStore.edit { it[Keys.toleranceCents] = cents.coerceIn(10, 25) }
        }
    }

    suspend fun setTemperament(temperament: ScaleTemperament) {
        withContext(Dispatchers.IO) {
            context.conservatoryDataStore.edit { it[Keys.temperament] = temperament.name }
        }
    }

    suspend fun setThemePreference(theme: ThemePreference) {
        withContext(Dispatchers.IO) {
            context.conservatoryDataStore.edit { it[Keys.themePreference] = theme.name }
        }
    }

    suspend fun setDynamicColorEnabled(enabled: Boolean) {
        withContext(Dispatchers.IO) {
            context.conservatoryDataStore.edit { it[Keys.dynamicColorEnabled] = enabled }
        }
    }

    suspend fun setDebugProPreview(enabled: Boolean) {
        withContext(Dispatchers.IO) {
            context.conservatoryDataStore.edit { it[Keys.debugProPreview] = enabled }
        }
    }

    suspend fun setTranspositionSemitones(semis: Int) {
        withContext(Dispatchers.IO) {
            context.conservatoryDataStore.edit { it[Keys.transpositionSemitones] = semis.coerceIn(-12, 12) }
        }
    }

    suspend fun recordSessionPractice(
        accuracyPercent: Int,
        vibratoHz: Double,
        syncedAtMs: Long? = null,
    ) {
        withContext(Dispatchers.IO) {
            val today = LocalDate.now().toEpochDay()
            context.conservatoryDataStore.edit { prefs ->
                val prevDay = prefs[Keys.lastPracticeEpochDay] ?: 0L
                val prevStreak = prefs[Keys.streakDays] ?: 0
                val nextStreak = when {
                    prevDay == today -> maxOf(1, prevStreak)
                    prevDay == today - 1L -> prevStreak + 1
                    else -> 1
                }
                prefs[Keys.streakDays] = nextStreak
                prefs[Keys.lastPracticeEpochDay] = today
                prefs[Keys.lastAccuracyPercent] = accuracyPercent.coerceIn(0, 100)
                prefs[Keys.lastVibratoHz] = vibratoHz
                if (syncedAtMs != null) {
                    prefs[Keys.lastSyncedAtMs] = syncedAtMs
                }
            }
        }
    }

    suspend fun markSynced(timestampMs: Long) {
        withContext(Dispatchers.IO) {
            context.conservatoryDataStore.edit { it[Keys.lastSyncedAtMs] = timestampMs }
        }
    }

    private fun mapPrefs(prefs: Preferences): ConservatoryPreferences {
        val tempName = prefs[Keys.temperament] ?: ScaleTemperament.EQUAL.name
        val themeName = prefs[Keys.themePreference] ?: ThemePreference.SYSTEM.name
        return ConservatoryPreferences(
            a4ReferenceHz = prefs[Keys.a4ReferenceHz] ?: 440.0,
            toleranceCents = prefs[Keys.toleranceCents] ?: 15,
            temperament = runCatching { ScaleTemperament.valueOf(tempName) }.getOrDefault(ScaleTemperament.EQUAL),
            themePreference = runCatching { ThemePreference.valueOf(themeName) }.getOrDefault(ThemePreference.SYSTEM),
            dynamicColorEnabled = prefs[Keys.dynamicColorEnabled] ?: false,
            streakDays = prefs[Keys.streakDays] ?: 1,
            lastPracticeEpochDay = prefs[Keys.lastPracticeEpochDay] ?: 0L,
            lastAccuracyPercent = prefs[Keys.lastAccuracyPercent] ?: 88,
            lastVibratoHz = prefs[Keys.lastVibratoHz] ?: 5.5,
            debugProPreview = prefs[Keys.debugProPreview] ?: false,
            lastSyncedAtMs = prefs[Keys.lastSyncedAtMs] ?: 0L,
            transpositionSemitones = prefs[Keys.transpositionSemitones] ?: 0,
        )
    }
}

data class ConservatoryPreferences(
    val a4ReferenceHz: Double = 440.0,
    val toleranceCents: Int = 15,
    val temperament: ScaleTemperament = ScaleTemperament.EQUAL,
    val themePreference: ThemePreference = ThemePreference.SYSTEM,
    val dynamicColorEnabled: Boolean = false,
    val streakDays: Int = 1,
    val lastPracticeEpochDay: Long = 0L,
    val lastAccuracyPercent: Int = 88,
    val lastVibratoHz: Double = 5.5,
    val debugProPreview: Boolean = false,
    val lastSyncedAtMs: Long = 0L,
    val transpositionSemitones: Int = 0,
)
