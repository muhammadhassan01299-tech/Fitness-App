package com.example.data

import com.example.data.local.ActivityLogEntity
import com.example.data.local.BelcDatabase
import com.example.data.local.BodyMeasurementEntity
import com.example.data.local.ExerciseEntity
import com.example.data.local.FoodItemEntity
import com.example.data.local.GoalEntity
import com.example.data.local.HabitCompletionEntity
import com.example.data.local.HabitEntity
import com.example.data.local.JournalEntryEntity
import com.example.data.local.MealLogEntity
import com.example.data.local.SeedCatalog
import com.example.data.local.SleepLogEntity
import com.example.data.local.TaskEntity
import com.example.data.local.UserPreferencesStore
import com.example.data.local.UserProfileEntity
import com.example.data.local.UserSettingsState
import com.example.data.local.WaterLogEntity
import com.example.data.local.WeightLogEntity
import com.example.data.local.WorkoutSessionEntity
import com.example.data.local.WorkoutTemplateEntity
import androidx.room.withTransaction
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import org.json.JSONArray
import org.json.JSONObject

class BelcRepository(
    private val db: BelcDatabase,
    private val prefs: UserPreferencesStore
) {
    private val profileDao = db.profileDao()
    private val bodyDao = db.bodyTrackingDao()
    private val nutritionDao = db.nutritionDao()
    private val fitnessDao = db.fitnessDao()
    private val wellnessDao = db.wellnessDao()

    val settingsFlow: Flow<UserSettingsState> = prefs.settingsFlow
    val profileFlow: Flow<UserProfileEntity?> = profileDao.observeProfile()
    val weightLogsFlow: Flow<List<WeightLogEntity>> = bodyDao.observeWeightLogs()
    val measurementsFlow: Flow<List<BodyMeasurementEntity>> = bodyDao.observeMeasurements()
    val waterLogsFlow: Flow<List<WaterLogEntity>> = nutritionDao.observeWaterLogs()
    val foodItemsFlow: Flow<List<FoodItemEntity>> = nutritionDao.observeFoodItems()
    val mealLogsFlow: Flow<List<MealLogEntity>> = nutritionDao.observeMealLogs()
    val exercisesFlow: Flow<List<ExerciseEntity>> = fitnessDao.observeExercises()
    val templatesFlow: Flow<List<WorkoutTemplateEntity>> = fitnessDao.observeTemplates()
    val workoutSessionsFlow: Flow<List<WorkoutSessionEntity>> = fitnessDao.observeWorkoutSessions()
    val sleepLogsFlow: Flow<List<SleepLogEntity>> = fitnessDao.observeSleepLogs()
    val activityLogsFlow: Flow<List<ActivityLogEntity>> = fitnessDao.observeActivityLogs()
    val journalEntriesFlow: Flow<List<JournalEntryEntity>> = wellnessDao.observeJournalEntries()
    val habitsFlow: Flow<List<HabitEntity>> = wellnessDao.observeHabits()
    val habitCompletionsFlow: Flow<List<HabitCompletionEntity>> = wellnessDao.observeHabitCompletions()
    val tasksFlow: Flow<List<TaskEntity>> = wellnessDao.observeTasks()
    val goalsFlow: Flow<List<GoalEntity>> = wellnessDao.observeGoals()

    suspend fun ensureReferenceDataSeeded() {
        if (nutritionDao.observeFoodItems().first().isEmpty()) {
            nutritionDao.insertFoodItems(SeedCatalog.referenceFoods)
        }
        if (fitnessDao.observeExercises().first().isEmpty()) {
            fitnessDao.insertExercises(SeedCatalog.referenceExercises)
        }
        if (fitnessDao.observeTemplates().first().isEmpty()) {
            SeedCatalog.starterTemplates.forEach { fitnessDao.insertTemplate(it) }
        }
        if (profileDao.getProfileOnce() == null) {
            profileDao.upsertProfile(UserProfileEntity())
        }
    }

    suspend fun saveProfile(profile: UserProfileEntity) =
        profileDao.upsertProfile(profile.copy(updatedAt = System.currentTimeMillis()))

    suspend fun completeOnboarding(profile: UserProfileEntity) {
        saveProfile(profile)
        prefs.setOnboardingCompleted(true)
    }

    suspend fun addWeightLog(log: WeightLogEntity) = bodyDao.insertWeightLog(log)
    suspend fun deleteWeightLog(log: WeightLogEntity) = bodyDao.deleteWeightLog(log)

    suspend fun addMeasurement(item: BodyMeasurementEntity) = bodyDao.insertMeasurement(item)
    suspend fun deleteMeasurement(item: BodyMeasurementEntity) = bodyDao.deleteMeasurement(item)

    suspend fun addWaterLog(log: WaterLogEntity) = nutritionDao.insertWaterLog(log)
    suspend fun deleteWaterLog(log: WaterLogEntity) = nutritionDao.deleteWaterLog(log)

    suspend fun addFoodItem(item: FoodItemEntity) = nutritionDao.insertFoodItem(item)
    suspend fun toggleFavoriteFood(item: FoodItemEntity) =
        nutritionDao.updateFoodItem(item.copy(isFavorite = !item.isFavorite))

    suspend fun addMealLog(log: MealLogEntity) = nutritionDao.insertMealLog(log)
    suspend fun deleteMealLog(log: MealLogEntity) = nutritionDao.deleteMealLog(log)

    suspend fun addCustomExercise(item: ExerciseEntity) = fitnessDao.insertExercise(item)
    suspend fun deleteExercise(item: ExerciseEntity) = fitnessDao.deleteExercise(item)

    suspend fun saveTemplate(template: WorkoutTemplateEntity) = fitnessDao.insertTemplate(template)
    suspend fun deleteTemplate(template: WorkoutTemplateEntity) = fitnessDao.deleteTemplate(template)

    suspend fun addWorkoutSession(session: WorkoutSessionEntity) = fitnessDao.insertWorkoutSession(session)
    suspend fun deleteWorkoutSession(session: WorkoutSessionEntity) = fitnessDao.deleteWorkoutSession(session)

    suspend fun addSleepLog(log: SleepLogEntity) = fitnessDao.insertSleepLog(log)
    suspend fun deleteSleepLog(log: SleepLogEntity) = fitnessDao.deleteSleepLog(log)

    suspend fun addActivityLog(log: ActivityLogEntity) = fitnessDao.insertActivityLog(log)
    suspend fun deleteActivityLog(log: ActivityLogEntity) = fitnessDao.deleteActivityLog(log)

    suspend fun saveJournalEntry(entry: JournalEntryEntity) = wellnessDao.insertJournalEntry(entry)
    suspend fun toggleJournalFavorite(entry: JournalEntryEntity) =
        wellnessDao.updateJournalEntry(entry.copy(isFavorite = !entry.isFavorite))
    suspend fun deleteJournalEntry(entry: JournalEntryEntity) = wellnessDao.deleteJournalEntry(entry)

    suspend fun addHabit(habit: HabitEntity) = wellnessDao.insertHabit(habit)
    suspend fun deleteHabit(habit: HabitEntity) = wellnessDao.deleteHabit(habit)

    suspend fun toggleHabitCompletion(habitId: String, dateKey: String) {
        val existing = wellnessDao.getHabitCompletion(habitId, dateKey)
        if (existing != null) {
            wellnessDao.deleteHabitCompletion(existing)
        } else {
            wellnessDao.insertHabitCompletion(HabitCompletionEntity(habitId = habitId, dateKey = dateKey))
        }
    }

    suspend fun saveTask(task: TaskEntity) = wellnessDao.insertTask(task)
    suspend fun toggleTaskCompleted(task: TaskEntity) =
        wellnessDao.updateTask(task.copy(isCompleted = !task.isCompleted))
    suspend fun deleteTask(task: TaskEntity) = wellnessDao.deleteTask(task)

    suspend fun saveGoal(goal: GoalEntity) = wellnessDao.insertGoal(goal)
    suspend fun deleteGoal(goal: GoalEntity) = wellnessDao.deleteGoal(goal)

    suspend fun exportAllDataAsJson(): String {
        val root = JSONObject()
        val profile = profileDao.getProfileOnce()
        if (profile != null) {
            root.put("profile", JSONObject().apply {
                put("fullName", profile.fullName)
                put("birthYear", profile.birthYear)
                put("heightCm", profile.heightCm)
                put("currentWeightKg", profile.currentWeightKg)
                put("fitnessGoal", profile.fitnessGoal)
                put("activityLevel", profile.activityLevel)
                put("dailyWaterGoalMl", profile.dailyWaterGoalMl)
                put("dailyStepGoal", profile.dailyStepGoal)
            })
        }
        root.put("weightLogs", JSONArray().apply {
            weightLogsFlow.first().forEach { w ->
                put(JSONObject().apply {
                    put("dateKey", w.dateKey)
                    put("weightKg", w.weightKg)
                    put("note", w.note)
                })
            }
        })
        root.put("waterLogs", JSONArray().apply {
            waterLogsFlow.first().forEach {
                put(JSONObject().apply {
                    put("dateKey", it.dateKey)
                    put("amountMl", it.amountMl)
                    put("cupLabel", it.cupLabel)
                })
            }
        })
        root.put("mealLogs", JSONArray().apply {
            mealLogsFlow.first().forEach {
                put(JSONObject().apply {
                    put("dateKey", it.dateKey)
                    put("category", it.category)
                    put("foodName", it.foodName)
                    put("calories", it.calories)
                    put("proteinG", it.proteinG)
                    put("carbsG", it.carbsG)
                    put("fatG", it.fatG)
                })
            }
        })
        root.put("workoutSessions", JSONArray().apply {
            workoutSessionsFlow.first().forEach {
                put(JSONObject().apply {
                    put("dateKey", it.dateKey)
                    put("title", it.title)
                    put("activityType", it.activityType)
                    put("durationMinutes", it.durationMinutes)
                    put("rpe", it.rpe)
                })
            }
        })
        root.put("sleepLogs", JSONArray().apply {
            sleepLogsFlow.first().forEach {
                put(JSONObject().apply {
                    put("dateKey", it.dateKey)
                    put("bedtime", it.bedtimeLabel)
                    put("wakeTime", it.wakeTimeLabel)
                    put("durationMinutes", it.durationMinutes)
                    put("qualityScore", it.qualityScore)
                })
            }
        })
        root.put("journalEntries", JSONArray().apply {
            journalEntriesFlow.first().forEach {
                put(JSONObject().apply {
                    put("dateKey", it.dateKey)
                    put("title", it.title)
                    put("mood", it.mood)
                    put("energyLevel", it.energyLevel)
                    put("body", it.body)
                })
            }
        })
        root.put("bodyMeasurements", JSONArray().apply {
            measurementsFlow.first().forEach { m ->
                put(JSONObject().apply {
                    put("dateKey", m.dateKey)
                    m.waistCm?.let { v -> put("waistCm", v) }
                    m.hipsCm?.let { v -> put("hipsCm", v) }
                    m.chestCm?.let { v -> put("chestCm", v) }
                    m.armCm?.let { v -> put("armCm", v) }
                    m.thighCm?.let { v -> put("thighCm", v) }
                    m.neckCm?.let { v -> put("neckCm", v) }
                    put("customLabel", m.customLabel)
                    m.customCm?.let { v -> put("customCm", v) }
                })
            }
        })
        root.put("activityLogs", JSONArray().apply {
            activityLogsFlow.first().forEach {
                put(JSONObject().apply {
                    put("dateKey", it.dateKey)
                    put("steps", it.steps)
                    put("activeMinutes", it.activeMinutes)
                })
            }
        })
        root.put("habits", JSONArray().apply {
            habitsFlow.first().forEach {
                put(JSONObject().apply {
                    put("id", it.id)
                    put("name", it.name)
                    put("schedule", it.scheduleLabel)
                    put("category", it.category)
                })
            }
        })
        root.put("habitCompletions", JSONArray().apply {
            habitCompletionsFlow.first().forEach {
                put(JSONObject().apply {
                    put("habitId", it.habitId)
                    put("dateKey", it.dateKey)
                })
            }
        })
        root.put("tasks", JSONArray().apply {
            tasksFlow.first().forEach {
                put(JSONObject().apply {
                    put("dateKey", it.dateKey)
                    put("title", it.title)
                    put("description", it.description)
                    put("category", it.category)
                    put("priority", it.priority)
                    put("isRecurring", it.isRecurring)
                    put("isCompleted", it.isCompleted)
                })
            }
        })
        root.put("goals", JSONArray().apply {
            goalsFlow.first().forEach {
                put(JSONObject().apply {
                    put("title", it.title)
                    put("category", it.category)
                    put("currentValue", it.currentValue)
                    put("targetValue", it.targetValue)
                    put("unit", it.unitLabel)
                    put("deadlineDateKey", it.deadlineDateKey)
                    put("isCompleted", it.isCompleted)
                })
            }
        })
        return root.toString(2)
    }

    suspend fun exportSummaryCsv(): String {
        val sb = StringBuilder()
        sb.appendLine("type,date,title_or_label,value,unit_or_notes")
        weightLogsFlow.first().forEach {
            sb.appendLine("weight,${csvField(it.dateKey)},Weight,${it.weightKg},${csvField("kg ${it.note}".trim())}")
        }
        waterLogsFlow.first().forEach {
            sb.appendLine("water,${csvField(it.dateKey)},${csvField(it.cupLabel)},${it.amountMl},ml")
        }
        mealLogsFlow.first().forEach {
            sb.appendLine("meal,${csvField(it.dateKey)},${csvField(it.foodName)},${it.calories},${csvField("kcal (${it.category})")}")
        }
        workoutSessionsFlow.first().forEach {
            sb.appendLine("workout,${csvField(it.dateKey)},${csvField(it.title)},${it.durationMinutes},${csvField("min (${it.activityType})")}")
        }
        sleepLogsFlow.first().forEach {
            sb.appendLine("sleep,${csvField(it.dateKey)},Sleep,${it.durationMinutes},min quality=${it.qualityScore}/5")
        }
        return sb.toString()
    }

    suspend fun clearAllUserData() {
        db.withTransaction {
            bodyDao.clearWeightLogs()
            bodyDao.clearMeasurements()
            nutritionDao.clearWaterLogs()
            nutritionDao.clearMealLogs()
            fitnessDao.clearWorkoutSessions()
            fitnessDao.clearSleepLogs()
            fitnessDao.clearActivityLogs()
            wellnessDao.clearJournalEntries()
            wellnessDao.clearHabitCompletions()
            wellnessDao.clearHabits()
            wellnessDao.clearTasks()
            wellnessDao.clearGoals()
            profileDao.upsertProfile(UserProfileEntity())
        }
        prefs.resetAllPreferences()
    }
}
