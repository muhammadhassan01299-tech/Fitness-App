package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.BelcRepository
import com.example.data.local.UserPreferencesStore
import com.example.data.local.UserProfileEntity
import com.example.data.local.UserSettingsState
import com.example.domain.ActivityLevel
import com.example.domain.DateKeyUtils
import com.example.domain.FitnessCalculationEngine
import com.example.domain.FitnessGoalType
import com.example.domain.GenderOption
import com.example.domain.UnitSystem
import com.example.domain.WellnessSnapshotSummary
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class AppUiState(
    val isLoading: Boolean = true,
    val settings: UserSettingsState = UserSettingsState(),
    val profile: UserProfileEntity = UserProfileEntity(),
    val selectedDateKey: String = DateKeyUtils.toDateKey(),
    val snapshot: WellnessSnapshotSummary? = null
)

class AppViewModel(
    private val repository: BelcRepository,
    private val prefs: UserPreferencesStore
) : ViewModel() {

    private val _selectedDateKey = MutableStateFlow(DateKeyUtils.toDateKey())
    val selectedDateKey: StateFlow<String> = _selectedDateKey.asStateFlow()

    val uiState: StateFlow<AppUiState> = combine(
        repository.settingsFlow,
        repository.profileFlow,
        _selectedDateKey
    ) { settings, profileEntity, dateKey ->
        val profile = profileEntity ?: UserProfileEntity()
        val gender = runCatching { GenderOption.valueOf(profile.gender) }.getOrDefault(GenderOption.PREFER_NOT_TO_SAY)
        val activity = runCatching { ActivityLevel.valueOf(profile.activityLevel) }.getOrDefault(ActivityLevel.MODERATE)
        val goal = runCatching { FitnessGoalType.valueOf(profile.fitnessGoal) }.getOrDefault(FitnessGoalType.GENERAL_FITNESS)
        val summary = FitnessCalculationEngine.summarize(
            weightKg = profile.currentWeightKg,
            heightCm = profile.heightCm,
            birthYear = profile.birthYear,
            gender = gender,
            activityLevel = activity,
            goal = goal,
            weeklyRateKg = profile.weeklyRateKg,
            isPregnantOrBreastfeeding = profile.isPregnantOrBreastfeeding,
            hideWeightAndBmi = settings.hideWeightAndBmi
        )
        AppUiState(
            isLoading = false,
            settings = settings,
            profile = profile,
            selectedDateKey = dateKey,
            snapshot = summary
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = AppUiState()
    )

    fun shiftSelectedDate(deltaDays: Int) {
        _selectedDateKey.value = DateKeyUtils.shiftDateKey(_selectedDateKey.value, deltaDays)
    }

    fun selectToday() {
        _selectedDateKey.value = DateKeyUtils.toDateKey()
    }

    fun completeOnboarding(profile: UserProfileEntity) {
        viewModelScope.launch {
            val hydrationEst = FitnessCalculationEngine.estimateHydration(profile.currentWeightKg).estimatedMl
            repository.completeOnboarding(profile.copy(dailyWaterGoalMl = hydrationEst))
        }
    }

    fun skipOnboardingWithDefaults() {
        viewModelScope.launch {
            prefs.setOnboardingCompleted(true)
        }
    }

    fun updateProfile(profile: UserProfileEntity) {
        viewModelScope.launch { repository.saveProfile(profile) }
    }

    fun setDarkTheme(enabled: Boolean) {
        viewModelScope.launch { prefs.setDarkThemeEnabled(enabled) }
    }

    fun setUnitSystem(unitSystem: UnitSystem) {
        viewModelScope.launch { prefs.setUnitSystem(unitSystem) }
    }

    fun setHideWeightAndBmi(hide: Boolean) {
        viewModelScope.launch { prefs.setHideWeightAndBmi(hide) }
    }

    fun updateReminder(water: Boolean? = null, workout: Boolean? = null, journal: Boolean? = null) {
        viewModelScope.launch { prefs.setReminderToggle(water, workout, journal) }
    }

    fun clearAllData() {
        viewModelScope.launch {
            repository.clearAllUserData()
        }
    }

    class Factory(
        private val repository: BelcRepository,
        private val prefs: UserPreferencesStore
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T =
            AppViewModel(repository, prefs) as T
    }
}
