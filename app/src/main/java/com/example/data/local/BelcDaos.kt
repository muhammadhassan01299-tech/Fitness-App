package com.example.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface ProfileDao {
    @Query("SELECT * FROM user_profile WHERE id = 'primary_user' LIMIT 1")
    fun observeProfile(): Flow<UserProfileEntity?>

    @Query("SELECT * FROM user_profile WHERE id = 'primary_user' LIMIT 1")
    suspend fun getProfileOnce(): UserProfileEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProfile(profile: UserProfileEntity)

    @Query("DELETE FROM user_profile")
    suspend fun clearProfile()
}

@Dao
interface BodyTrackingDao {
    @Query("SELECT * FROM weight_logs ORDER BY dateKey DESC, createdAt DESC")
    fun observeWeightLogs(): Flow<List<WeightLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWeightLog(log: WeightLogEntity)

    @Delete
    suspend fun deleteWeightLog(log: WeightLogEntity)

    @Query("DELETE FROM weight_logs")
    suspend fun clearWeightLogs()

    @Query("SELECT * FROM body_measurements ORDER BY dateKey DESC, createdAt DESC")
    fun observeMeasurements(): Flow<List<BodyMeasurementEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMeasurement(item: BodyMeasurementEntity)

    @Delete
    suspend fun deleteMeasurement(item: BodyMeasurementEntity)

    @Query("DELETE FROM body_measurements")
    suspend fun clearMeasurements()
}

@Dao
interface NutritionDao {
    @Query("SELECT * FROM water_logs ORDER BY dateKey DESC, createdAt DESC")
    fun observeWaterLogs(): Flow<List<WaterLogEntity>>

    @Query("SELECT * FROM water_logs WHERE dateKey = :dateKey ORDER BY createdAt DESC")
    fun observeWaterLogsForDate(dateKey: String): Flow<List<WaterLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWaterLog(log: WaterLogEntity)

    @Delete
    suspend fun deleteWaterLog(log: WaterLogEntity)

    @Query("DELETE FROM water_logs")
    suspend fun clearWaterLogs()

    @Query("SELECT * FROM food_items ORDER BY isFavorite DESC, name ASC")
    fun observeFoodItems(): Flow<List<FoodItemEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFoodItems(items: List<FoodItemEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFoodItem(item: FoodItemEntity)

    @Update
    suspend fun updateFoodItem(item: FoodItemEntity)

    @Query("SELECT * FROM meal_logs ORDER BY dateKey DESC, createdAt DESC")
    fun observeMealLogs(): Flow<List<MealLogEntity>>

    @Query("SELECT * FROM meal_logs WHERE dateKey = :dateKey ORDER BY createdAt DESC")
    fun observeMealLogsForDate(dateKey: String): Flow<List<MealLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMealLog(log: MealLogEntity)

    @Delete
    suspend fun deleteMealLog(log: MealLogEntity)

    @Query("DELETE FROM meal_logs")
    suspend fun clearMealLogs()
}

@Dao
interface FitnessDao {
    @Query("SELECT * FROM exercises ORDER BY isCustom DESC, name ASC")
    fun observeExercises(): Flow<List<ExerciseEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertExercises(items: List<ExerciseEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertExercise(item: ExerciseEntity)

    @Delete
    suspend fun deleteExercise(item: ExerciseEntity)

    @Query("SELECT * FROM workout_templates ORDER BY createdAt DESC")
    fun observeTemplates(): Flow<List<WorkoutTemplateEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTemplate(template: WorkoutTemplateEntity)

    @Delete
    suspend fun deleteTemplate(template: WorkoutTemplateEntity)

    @Query("DELETE FROM workout_templates")
    suspend fun clearTemplates()

    @Query("SELECT * FROM workout_sessions ORDER BY dateKey DESC, createdAt DESC")
    fun observeWorkoutSessions(): Flow<List<WorkoutSessionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWorkoutSession(session: WorkoutSessionEntity)

    @Delete
    suspend fun deleteWorkoutSession(session: WorkoutSessionEntity)

    @Query("DELETE FROM workout_sessions")
    suspend fun clearWorkoutSessions()

    @Query("SELECT * FROM sleep_logs ORDER BY dateKey DESC, createdAt DESC")
    fun observeSleepLogs(): Flow<List<SleepLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSleepLog(log: SleepLogEntity)

    @Delete
    suspend fun deleteSleepLog(log: SleepLogEntity)

    @Query("DELETE FROM sleep_logs")
    suspend fun clearSleepLogs()

    @Query("SELECT * FROM activity_logs ORDER BY dateKey DESC, createdAt DESC")
    fun observeActivityLogs(): Flow<List<ActivityLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertActivityLog(log: ActivityLogEntity)

    @Delete
    suspend fun deleteActivityLog(log: ActivityLogEntity)

    @Query("DELETE FROM activity_logs")
    suspend fun clearActivityLogs()
}

@Dao
interface WellnessDao {
    @Query("SELECT * FROM journal_entries ORDER BY dateKey DESC, createdAt DESC")
    fun observeJournalEntries(): Flow<List<JournalEntryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertJournalEntry(entry: JournalEntryEntity)

    @Update
    suspend fun updateJournalEntry(entry: JournalEntryEntity)

    @Delete
    suspend fun deleteJournalEntry(entry: JournalEntryEntity)

    @Query("DELETE FROM journal_entries")
    suspend fun clearJournalEntries()

    @Query("SELECT * FROM habits ORDER BY createdAt ASC")
    fun observeHabits(): Flow<List<HabitEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHabit(habit: HabitEntity)

    @Delete
    suspend fun deleteHabit(habit: HabitEntity)

    @Query("DELETE FROM habits")
    suspend fun clearHabits()

    @Query("SELECT * FROM habit_completions")
    fun observeHabitCompletions(): Flow<List<HabitCompletionEntity>>

    @Query("SELECT * FROM habit_completions WHERE habitId = :habitId AND dateKey = :dateKey LIMIT 1")
    suspend fun getHabitCompletion(habitId: String, dateKey: String): HabitCompletionEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHabitCompletion(completion: HabitCompletionEntity)

    @Delete
    suspend fun deleteHabitCompletion(completion: HabitCompletionEntity)

    @Query("DELETE FROM habit_completions")
    suspend fun clearHabitCompletions()

    @Query("SELECT * FROM planner_tasks ORDER BY isCompleted ASC, dateKey ASC, createdAt DESC")
    fun observeTasks(): Flow<List<TaskEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTask(task: TaskEntity)

    @Update
    suspend fun updateTask(task: TaskEntity)

    @Delete
    suspend fun deleteTask(task: TaskEntity)

    @Query("DELETE FROM planner_tasks")
    suspend fun clearTasks()

    @Query("SELECT * FROM fitness_goals ORDER BY isCompleted ASC, createdAt DESC")
    fun observeGoals(): Flow<List<GoalEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGoal(goal: GoalEntity)

    @Update
    suspend fun updateGoal(goal: GoalEntity)

    @Delete
    suspend fun deleteGoal(goal: GoalEntity)

    @Query("DELETE FROM fitness_goals")
    suspend fun clearGoals()
}
