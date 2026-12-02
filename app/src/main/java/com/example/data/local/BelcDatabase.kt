package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        UserProfileEntity::class,
        WeightLogEntity::class,
        BodyMeasurementEntity::class,
        WaterLogEntity::class,
        FoodItemEntity::class,
        MealLogEntity::class,
        ExerciseEntity::class,
        WorkoutTemplateEntity::class,
        WorkoutSessionEntity::class,
        SleepLogEntity::class,
        ActivityLogEntity::class,
        JournalEntryEntity::class,
        HabitEntity::class,
        HabitCompletionEntity::class,
        TaskEntity::class,
        GoalEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class BelcDatabase : RoomDatabase() {
    abstract fun profileDao(): ProfileDao
    abstract fun bodyTrackingDao(): BodyTrackingDao
    abstract fun nutritionDao(): NutritionDao
    abstract fun fitnessDao(): FitnessDao
    abstract fun wellnessDao(): WellnessDao

    companion object {
        @Volatile
        private var INSTANCE: BelcDatabase? = null

        fun getInstance(context: Context): BelcDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    BelcDatabase::class.java,
                    "belc_fitness.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
