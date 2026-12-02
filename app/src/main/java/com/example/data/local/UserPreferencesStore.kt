package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.domain.UnitSystem
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.belcDataStore: DataStore<Preferences> by preferencesDataStore(name = "belc_preferences")

data class UserSettingsState(
    val onboardingCompleted: Boolean = false,
    val darkThemeEnabled: Boolean = true,
    val unitSystem: UnitSystem = UnitSystem.METRIC,
    val hideWeightAndBmi: Boolean = false,
    val waterRemindersEnabled: Boolean = false,
    val workoutRemindersEnabled: Boolean = false,
    val journalRemindersEnabled: Boolean = false,
    val customCupSizesMl: List<Int> = listOf(250, 350, 500, 750)
)

class UserPreferencesStore(private val context: Context) {

    private object Keys {
        val ONBOARDING_COMPLETED = booleanPreferencesKey("onboarding_completed")
        val DARK_THEME = booleanPreferencesKey("dark_theme_enabled")
        val UNIT_SYSTEM = stringPreferencesKey("unit_system")
        val HIDE_WEIGHT_BMI = booleanPreferencesKey("hide_weight_and_bmi")
        val WATER_REMINDERS = booleanPreferencesKey("water_reminders")
        val WORKOUT_REMINDERS = booleanPreferencesKey("workout_reminders")
        val JOURNAL_REMINDERS = booleanPreferencesKey("journal_reminders")
        val CUP_SIZES = stringPreferencesKey("cup_sizes_ml")
    }

    val settingsFlow: Flow<UserSettingsState> = context.belcDataStore.data.map { prefs ->
        val unitStr = prefs[Keys.UNIT_SYSTEM] ?: UnitSystem.METRIC.name
        val unit = runCatching { UnitSystem.valueOf(unitStr) }.getOrDefault(UnitSystem.METRIC)
        val cupsRaw = prefs[Keys.CUP_SIZES] ?: "250,350,500,750"
        val cups = cupsRaw.split(",").mapNotNull { it.trim().toIntOrNull() }.ifEmpty { listOf(250, 350, 500, 750) }
        UserSettingsState(
            onboardingCompleted = prefs[Keys.ONBOARDING_COMPLETED] ?: false,
            darkThemeEnabled = prefs[Keys.DARK_THEME] ?: true,
            unitSystem = unit,
            hideWeightAndBmi = prefs[Keys.HIDE_WEIGHT_BMI] ?: false,
            waterRemindersEnabled = prefs[Keys.WATER_REMINDERS] ?: false,
            workoutRemindersEnabled = prefs[Keys.WORKOUT_REMINDERS] ?: false,
            journalRemindersEnabled = prefs[Keys.JOURNAL_REMINDERS] ?: false,
            customCupSizesMl = cups
        )
    }

    suspend fun setOnboardingCompleted(completed: Boolean) {
        context.belcDataStore.edit { it[Keys.ONBOARDING_COMPLETED] = completed }
    }

    suspend fun setDarkThemeEnabled(enabled: Boolean) {
        context.belcDataStore.edit { it[Keys.DARK_THEME] = enabled }
    }

    suspend fun setUnitSystem(system: UnitSystem) {
        context.belcDataStore.edit { it[Keys.UNIT_SYSTEM] = system.name }
    }

    suspend fun setHideWeightAndBmi(hide: Boolean) {
        context.belcDataStore.edit { it[Keys.HIDE_WEIGHT_BMI] = hide }
    }

    suspend fun setReminderToggle(water: Boolean? = null, workout: Boolean? = null, journal: Boolean? = null) {
        context.belcDataStore.edit { prefs ->
            water?.let { prefs[Keys.WATER_REMINDERS] = it }
            workout?.let { prefs[Keys.WORKOUT_REMINDERS] = it }
            journal?.let { prefs[Keys.JOURNAL_REMINDERS] = it }
        }
    }

    suspend fun addCustomCupSize(ml: Int) {
        context.belcDataStore.edit { prefs ->
            val current = (prefs[Keys.CUP_SIZES] ?: "250,350,500,750")
                .split(",")
                .mapNotNull { it.trim().toIntOrNull() }
                .toMutableList()
            if (!current.contains(ml)) {
                current.add(ml)
                current.sort()
                prefs[Keys.CUP_SIZES] = current.take(6).joinToString(",")
            }
        }
    }

    suspend fun resetAllPreferences() {
        context.belcDataStore.edit { it.clear() }
    }
}
