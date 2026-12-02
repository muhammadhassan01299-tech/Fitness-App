package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.BelcRepository
import com.example.data.local.GoalEntity
import com.example.data.local.HabitCompletionEntity
import com.example.data.local.HabitEntity
import com.example.data.local.JournalEntryEntity
import com.example.data.local.TaskEntity
import com.example.domain.DateKeyUtils
import com.example.domain.StreakCalculator
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class HabitWithStreak(
    val habit: HabitEntity,
    val currentStreak: Int,
    val bestStreak: Int,
    val completedDateKeys: Set<String>
)

data class AchievementItem(
    val id: String,
    val title: String,
    val description: String,
    val progressLabel: String,
    val unlocked: Boolean
)

data class WellnessUiState(
    val journalEntries: List<JournalEntryEntity> = emptyList(),
    val habits: List<HabitWithStreak> = emptyList(),
    val tasks: List<TaskEntity> = emptyList(),
    val goals: List<GoalEntity> = emptyList(),
    val achievements: List<AchievementItem> = emptyList()
)

class WellnessViewModel(private val repository: BelcRepository) : ViewModel() {

    private val todayKey = DateKeyUtils.toDateKey()

    private val coreWellnessFlow = combine(
        repository.journalEntriesFlow,
        repository.habitsFlow,
        repository.habitCompletionsFlow,
        repository.tasksFlow,
        repository.goalsFlow
    ) { entries, habits, completions, tasks, goals ->
        CoreWellnessBundle(entries, habits, completions, tasks, goals)
    }

    private val trackingCountsFlow = combine(
        repository.workoutSessionsFlow,
        repository.waterLogsFlow,
        repository.mealLogsFlow,
        repository.sleepLogsFlow
    ) { workouts, water, meals, sleep ->
        TrackingCounts(workouts.size, water.size, meals.size, sleep.size)
    }

    val uiState: StateFlow<WellnessUiState> = combine(
        coreWellnessFlow,
        trackingCountsFlow
    ) { bundle, counts ->
        val completionsByHabit = bundle.completions.groupBy { it.habitId }
        val habitsWithStreaks = bundle.habits.map { habit ->
            val keys = completionsByHabit[habit.id].orEmpty().map { it.dateKey }.toSet()
            val (cur, best) = StreakCalculator.computeStreak(keys, todayKey)
            HabitWithStreak(habit, cur, best, keys)
        }
        val maxStreak = habitsWithStreaks.maxOfOrNull { it.bestStreak } ?: 0
        val achievements = listOf(
            AchievementItem(
                id = "ach_first_workout",
                title = "First Movement",
                description = "Complete or log your first workout session.",
                progressLabel = "${counts.workouts.coerceAtMost(1)} / 1 session",
                unlocked = counts.workouts >= 1
            ),
            AchievementItem(
                id = "ach_5_workouts",
                title = "Steady Momentum",
                description = "Record 5 workouts at your own pace.",
                progressLabel = "${counts.workouts.coerceAtMost(5)} / 5 sessions",
                unlocked = counts.workouts >= 5
            ),
            AchievementItem(
                id = "ach_hydration",
                title = "Hydration Check-In",
                description = "Log 5 hydration entries.",
                progressLabel = "${counts.water.coerceAtMost(5)} / 5 logs",
                unlocked = counts.water >= 5
            ),
            AchievementItem(
                id = "ach_mindful",
                title = "Reflective Mind",
                description = "Write 3 personal journal reflections.",
                progressLabel = "${bundle.entries.size.coerceAtMost(3)} / 3 entries",
                unlocked = bundle.entries.size >= 3
            ),
            AchievementItem(
                id = "ach_habit_streak",
                title = "3-Day Rhythm",
                description = "Build a 3-day habit streak without pressure.",
                progressLabel = "${maxStreak.coerceAtMost(3)} / 3 days",
                unlocked = maxStreak >= 3
            ),
            AchievementItem(
                id = "ach_sleep",
                title = "Recovery Tracker",
                description = "Log 3 nights of sleep.",
                progressLabel = "${counts.sleep.coerceAtMost(3)} / 3 nights",
                unlocked = counts.sleep >= 3
            )
        )
        WellnessUiState(
            journalEntries = bundle.entries,
            habits = habitsWithStreaks,
            tasks = bundle.tasks,
            goals = bundle.goals,
            achievements = achievements
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = WellnessUiState()
    )

    fun saveJournalEntry(
        dateKey: String,
        title: String,
        body: String,
        mood: String,
        energy: Int,
        highlights: String,
        challenges: String,
        gratitude: String,
        tags: String
    ) {
        if (title.isBlank() && body.isBlank()) return
        viewModelScope.launch {
            repository.saveJournalEntry(
                JournalEntryEntity(
                    dateKey = dateKey,
                    title = title.ifBlank { "Daily Reflection" },
                    body = body,
                    mood = mood,
                    energyLevel = energy.coerceIn(1, 5),
                    highlights = highlights,
                    challenges = challenges,
                    gratitude = gratitude,
                    tags = tags
                )
            )
        }
    }

    fun toggleJournalFavorite(entry: JournalEntryEntity) {
        viewModelScope.launch { repository.toggleJournalFavorite(entry) }
    }

    fun deleteJournalEntry(entry: JournalEntryEntity) {
        viewModelScope.launch { repository.deleteJournalEntry(entry) }
    }

    fun addHabit(name: String, scheduleLabel: String, category: String) {
        if (name.isBlank()) return
        viewModelScope.launch {
            repository.addHabit(
                HabitEntity(
                    name = name.trim(),
                    scheduleLabel = scheduleLabel.ifBlank { "Daily" },
                    category = category.ifBlank { "Wellness" }
                )
            )
        }
    }

    fun toggleHabitForDate(habitId: String, dateKey: String) {
        viewModelScope.launch { repository.toggleHabitCompletion(habitId, dateKey) }
    }

    fun deleteHabit(habit: HabitEntity) {
        viewModelScope.launch { repository.deleteHabit(habit) }
    }

    fun addTask(dateKey: String, title: String, description: String, category: String, priority: String, isRecurring: Boolean) {
        if (title.isBlank()) return
        viewModelScope.launch {
            repository.saveTask(
                TaskEntity(
                    dateKey = dateKey,
                    title = title.trim(),
                    description = description,
                    category = category.ifBlank { "Fitness" },
                    priority = priority,
                    isRecurring = isRecurring
                )
            )
        }
    }

    fun toggleTaskCompleted(task: TaskEntity) {
        viewModelScope.launch { repository.toggleTaskCompleted(task) }
    }

    fun deleteTask(task: TaskEntity) {
        viewModelScope.launch { repository.deleteTask(task) }
    }

    fun saveGoal(title: String, category: String, current: Double, target: Double, unit: String, deadlineDateKey: String) {
        if (title.isBlank() || target <= 0.0) return
        viewModelScope.launch {
            repository.saveGoal(
                GoalEntity(
                    title = title.trim(),
                    category = category,
                    currentValue = current,
                    targetValue = target,
                    unitLabel = unit,
                    deadlineDateKey = deadlineDateKey,
                    isCompleted = current >= target
                )
            )
        }
    }

    fun updateGoalProgress(goal: GoalEntity, newCurrent: Double) {
        viewModelScope.launch {
            repository.saveGoal(
                goal.copy(
                    currentValue = newCurrent,
                    isCompleted = newCurrent >= goal.targetValue
                )
            )
        }
    }

    fun deleteGoal(goal: GoalEntity) {
        viewModelScope.launch { repository.deleteGoal(goal) }
    }

    suspend fun exportJson(): String = repository.exportAllDataAsJson()
    suspend fun exportCsv(): String = repository.exportSummaryCsv()

    private data class CoreWellnessBundle(
        val entries: List<JournalEntryEntity>,
        val habits: List<HabitEntity>,
        val completions: List<HabitCompletionEntity>,
        val tasks: List<TaskEntity>,
        val goals: List<GoalEntity>
    )

    private data class TrackingCounts(
        val workouts: Int,
        val water: Int,
        val meals: Int,
        val sleep: Int
    )

    class Factory(private val repository: BelcRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T =
            WellnessViewModel(repository) as T
    }
}
