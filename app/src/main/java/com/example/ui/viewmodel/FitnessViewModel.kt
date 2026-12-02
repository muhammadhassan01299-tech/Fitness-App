package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.BelcRepository
import com.example.data.local.ActivityLogEntity
import com.example.data.local.BodyMeasurementEntity
import com.example.data.local.ExerciseEntity
import com.example.data.local.SleepLogEntity
import com.example.data.local.WeightLogEntity
import com.example.data.local.WorkoutSessionEntity
import com.example.data.local.WorkoutTemplateEntity
import com.example.domain.DateKeyUtils
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

data class BuilderExerciseItem(
    val exercise: ExerciseEntity,
    val sets: Int,
    val reps: String,
    val loadLabel: String,
    val restSeconds: Int
)

data class LiveWorkoutState(
    val isActive: Boolean = false,
    val isPaused: Boolean = false,
    val title: String = "Custom Session",
    val activityType: String = "Gym",
    val elapsedSeconds: Int = 0,
    val restRemainingSeconds: Int = 0,
    val completedSets: Int = 0
)

data class FitnessUiState(
    val exercises: List<ExerciseEntity> = emptyList(),
    val templates: List<WorkoutTemplateEntity> = emptyList(),
    val sessions: List<WorkoutSessionEntity> = emptyList(),
    val sleepLogs: List<SleepLogEntity> = emptyList(),
    val activityLogs: List<ActivityLogEntity> = emptyList(),
    val weightLogs: List<WeightLogEntity> = emptyList(),
    val measurements: List<BodyMeasurementEntity> = emptyList(),
    val builderItems: List<BuilderExerciseItem> = emptyList(),
    val liveWorkout: LiveWorkoutState = LiveWorkoutState()
)

class FitnessViewModel(private val repository: BelcRepository) : ViewModel() {

    private val _builderItems = MutableStateFlow<List<BuilderExerciseItem>>(emptyList())
    private val _liveWorkout = MutableStateFlow(LiveWorkoutState())
    val liveWorkoutState: StateFlow<LiveWorkoutState> = _liveWorkout.asStateFlow()

    private var timerJob: Job? = null

    private val baseDataFlow = combine(
        repository.exercisesFlow,
        repository.templatesFlow,
        repository.workoutSessionsFlow,
        repository.sleepLogsFlow,
        repository.activityLogsFlow
    ) { exercises, templates, sessions, sleep, activity ->
        BaseFitnessData(exercises, templates, sessions, sleep, activity)
    }

    val uiState: StateFlow<FitnessUiState> = combine(
        baseDataFlow,
        repository.weightLogsFlow,
        repository.measurementsFlow,
        _builderItems,
        _liveWorkout
    ) { base, weights, measurements, builder, live ->
        FitnessUiState(
            exercises = base.exercises,
            templates = base.templates,
            sessions = base.sessions,
            sleepLogs = base.sleep,
            activityLogs = base.activity,
            weightLogs = weights,
            measurements = measurements,
            builderItems = builder,
            liveWorkout = live
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = FitnessUiState()
    )

    fun startWorkout(title: String, activityType: String) {
        timerJob?.cancel()
        _liveWorkout.value = LiveWorkoutState(
            isActive = true,
            isPaused = false,
            title = title,
            activityType = activityType,
            elapsedSeconds = 0,
            restRemainingSeconds = 0,
            completedSets = 0
        )
        startTicker()
    }

    fun togglePauseWorkout() {
        _liveWorkout.update { it.copy(isPaused = !it.isPaused) }
    }

    fun triggerRestTimer(seconds: Int = 60) {
        _liveWorkout.update {
            it.copy(
                restRemainingSeconds = seconds.coerceIn(10, 300),
                completedSets = it.completedSets + 1
            )
        }
    }

    fun skipRestTimer() {
        _liveWorkout.update { it.copy(restRemainingSeconds = 0) }
    }

    fun finishAndSaveWorkout(rpe: Int, notes: String, userWeightKg: Double) {
        val current = _liveWorkout.value
        timerJob?.cancel()
        val mins = (current.elapsedSeconds / 60).coerceAtLeast(1)
        val estKcal = ((mins * 5.2 * (userWeightKg / 70.0)) * (0.7 + rpe * 0.06)).roundToInt()
        viewModelScope.launch {
            repository.addWorkoutSession(
                WorkoutSessionEntity(
                    dateKey = DateKeyUtils.toDateKey(),
                    title = current.title,
                    activityType = current.activityType,
                    durationMinutes = mins,
                    intensity = when {
                        rpe >= 8 -> "Vigorous"
                        rpe >= 5 -> "Moderate"
                        else -> "Light"
                    },
                    rpe = rpe,
                    estimatedCalories = estKcal,
                    exercisesCompletedSummary = "${current.completedSets} logged sets",
                    notes = notes
                )
            )
        }
        _liveWorkout.value = LiveWorkoutState()
    }

    fun cancelWorkout() {
        timerJob?.cancel()
        _liveWorkout.value = LiveWorkoutState()
    }

    private fun startTicker() {
        timerJob = viewModelScope.launch {
            while (true) {
                delay(1000L)
                _liveWorkout.update { state ->
                    if (!state.isActive || state.isPaused) state
                    else state.copy(
                        elapsedSeconds = state.elapsedSeconds + 1,
                        restRemainingSeconds = (state.restRemainingSeconds - 1).coerceAtLeast(0)
                    )
                }
            }
        }
    }

    fun logManualWorkout(
        dateKey: String,
        title: String,
        activityType: String,
        durationMinutes: Int,
        distanceKm: Double?,
        intensity: String,
        rpe: Int,
        notes: String,
        userWeightKg: Double
    ) {
        val estKcal = ((durationMinutes * 4.8 * (userWeightKg / 70.0)) * (0.75 + rpe * 0.05)).roundToInt()
        viewModelScope.launch {
            repository.addWorkoutSession(
                WorkoutSessionEntity(
                    dateKey = dateKey,
                    title = title.ifBlank { activityType },
                    activityType = activityType,
                    durationMinutes = durationMinutes.coerceIn(1, 600),
                    distanceKm = distanceKm,
                    intensity = intensity,
                    rpe = rpe.coerceIn(1, 10),
                    estimatedCalories = estKcal,
                    notes = notes
                )
            )
        }
    }

    fun deleteWorkoutSession(session: WorkoutSessionEntity) {
        viewModelScope.launch { repository.deleteWorkoutSession(session) }
    }

    fun addExerciseToBuilder(exercise: ExerciseEntity) {
        _builderItems.update { list ->
            list + BuilderExerciseItem(
                exercise = exercise,
                sets = exercise.defaultSets,
                reps = exercise.defaultReps,
                loadLabel = "Bodyweight / Moderate",
                restSeconds = exercise.defaultRestSec
            )
        }
    }

    fun moveBuilderItem(index: Int, delta: Int) {
        _builderItems.update { list ->
            val target = index + delta
            if (index !in list.indices || target !in list.indices) return@update list
            val mutable = list.toMutableList()
            val item = mutable.removeAt(index)
            mutable.add(target, item)
            mutable
        }
    }

    fun removeBuilderItem(index: Int) {
        _builderItems.update { list ->
            list.filterIndexed { i, _ -> i != index }
        }
    }

    fun saveBuilderAsTemplate(name: String, focusArea: String) {
        val items = _builderItems.value
        if (items.isEmpty() || name.isBlank()) return
        val summary = items.joinToString(" • ") { "${it.exercise.name} (${it.sets}×${it.reps})" }
        val estMinutes = (items.sumOf { it.sets * 2 } + 5).coerceIn(10, 120)
        viewModelScope.launch {
            repository.saveTemplate(
                WorkoutTemplateEntity(
                    name = name.trim(),
                    focusArea = focusArea.ifBlank { "Custom Routine" },
                    exercisesSummary = summary,
                    estimatedMinutes = estMinutes
                )
            )
        }
        _builderItems.value = emptyList()
    }

    fun addCustomExercise(
        name: String,
        muscleGroup: String,
        equipment: String,
        difficulty: String,
        instructions: String
    ) {
        if (name.isBlank()) return
        viewModelScope.launch {
            repository.addCustomExercise(
                ExerciseEntity(
                    name = name.trim(),
                    muscleGroup = muscleGroup.ifBlank { "Full Body" },
                    movementType = "Custom",
                    difficulty = difficulty.ifBlank { "Beginner" },
                    equipment = equipment.ifBlank { "Bodyweight" },
                    location = "Home & Gym",
                    instructions = instructions.ifBlank { "Move slowly with controlled breathing and stable posture." },
                    commonMistakes = "Rushing reps or using momentum.",
                    safetyNotes = "Stop immediately if sharp joint discomfort occurs.",
                    beginnerAlternative = "Reduce range of motion or perform without external weight.",
                    isCustom = true
                )
            )
        }
    }

    fun deleteTemplate(template: WorkoutTemplateEntity) {
        viewModelScope.launch { repository.deleteTemplate(template) }
    }

    fun logSleep(dateKey: String, bedtime: String, wakeTime: String, durationMinutes: Int, qualityScore: Int, notes: String) {
        viewModelScope.launch {
            repository.addSleepLog(
                SleepLogEntity(
                    dateKey = dateKey,
                    bedtimeLabel = bedtime,
                    wakeTimeLabel = wakeTime,
                    durationMinutes = durationMinutes.coerceIn(30, 960),
                    qualityScore = qualityScore.coerceIn(1, 5),
                    sourceLabel = "Manual Entry",
                    notes = notes
                )
            )
        }
    }

    fun deleteSleepLog(log: SleepLogEntity) {
        viewModelScope.launch { repository.deleteSleepLog(log) }
    }

    fun logActivitySteps(dateKey: String, steps: Int, activeMinutes: Int) {
        viewModelScope.launch {
            repository.addActivityLog(
                ActivityLogEntity(
                    dateKey = dateKey,
                    steps = steps.coerceIn(0, 150_000),
                    activeMinutes = activeMinutes.coerceIn(0, 720),
                    sourceLabel = "Manual Entry"
                )
            )
        }
    }

    fun deleteActivityLog(log: ActivityLogEntity) {
        viewModelScope.launch { repository.deleteActivityLog(log) }
    }

    fun logWeight(dateKey: String, weightKg: Double, note: String) {
        viewModelScope.launch {
            repository.addWeightLog(
                WeightLogEntity(
                    dateKey = dateKey,
                    weightKg = weightKg.coerceIn(25.0, 350.0),
                    note = note
                )
            )
            repository.profileFlow.collect { /* handled separately below */ }
        }
    }

    fun logWeightAndSyncProfile(dateKey: String, weightKg: Double, note: String, currentProfile: com.example.data.local.UserProfileEntity) {
        val safeWeight = weightKg.coerceIn(25.0, 350.0)
        viewModelScope.launch {
            repository.addWeightLog(WeightLogEntity(dateKey = dateKey, weightKg = safeWeight, note = note))
            repository.saveProfile(currentProfile.copy(currentWeightKg = safeWeight))
        }
    }

    fun deleteWeightLog(log: WeightLogEntity) {
        viewModelScope.launch { repository.deleteWeightLog(log) }
    }

    fun logBodyMeasurement(
        dateKey: String,
        waistCm: Double?,
        hipsCm: Double?,
        chestCm: Double?,
        armCm: Double?,
        thighCm: Double?,
        neckCm: Double?,
        customLabel: String,
        customCm: Double?
    ) {
        viewModelScope.launch {
            repository.addMeasurement(
                BodyMeasurementEntity(
                    dateKey = dateKey,
                    waistCm = waistCm,
                    hipsCm = hipsCm,
                    chestCm = chestCm,
                    armCm = armCm,
                    thighCm = thighCm,
                    neckCm = neckCm,
                    customLabel = customLabel,
                    customCm = customCm
                )
            )
        }
    }

    fun deleteBodyMeasurement(item: BodyMeasurementEntity) {
        viewModelScope.launch { repository.deleteMeasurement(item) }
    }

    override fun onCleared() {
        timerJob?.cancel()
        super.onCleared()
    }

    private data class BaseFitnessData(
        val exercises: List<ExerciseEntity>,
        val templates: List<com.example.data.local.WorkoutTemplateEntity>,
        val sessions: List<WorkoutSessionEntity>,
        val sleep: List<SleepLogEntity>,
        val activity: List<ActivityLogEntity>
    )

    class Factory(private val repository: BelcRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T =
            FitnessViewModel(repository) as T
    }
}
