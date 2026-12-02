package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.UUID

@Entity(tableName = "user_profile")
data class UserProfileEntity(
    @PrimaryKey val id: String = "primary_user",
    val fullName: String = "Athlete",
    val avatarUri: String? = null,
    val birthYear: Int = 1998,
    val gender: String = "PREFER_NOT_TO_SAY",
    val heightCm: Double = 172.0,
    val currentWeightKg: Double = 70.0,
    val targetWeightKg: Double? = null,
    val activityLevel: String = "MODERATE",
    val fitnessGoal: String = "GENERAL_FITNESS",
    val experience: String = "BEGINNER",
    val weeklyRateKg: Double = 0.4,
    val dietaryPreference: String = "Balanced",
    val allergies: String = "",
    val availableEquipment: String = "Bodyweight, Dumbbells",
    val workoutLocation: String = "Home & Gym",
    val daysPerWeek: Int = 4,
    val dailyStepGoal: Int = 8000,
    val dailyWaterGoalMl: Int = 2200,
    val dailyFocus: String = "Move consistently and hydrate well.",
    val isPregnantOrBreastfeeding: Boolean = false,
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "weight_logs")
data class WeightLogEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val dateKey: String,
    val weightKg: Double,
    val note: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "body_measurements")
data class BodyMeasurementEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val dateKey: String,
    val waistCm: Double? = null,
    val hipsCm: Double? = null,
    val chestCm: Double? = null,
    val armCm: Double? = null,
    val thighCm: Double? = null,
    val neckCm: Double? = null,
    val customLabel: String = "",
    val customCm: Double? = null,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "water_logs")
data class WaterLogEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val dateKey: String,
    val amountMl: Int,
    val cupLabel: String = "Glass",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "food_items")
data class FoodItemEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val name: String,
    val servingLabel: String,
    val calories: Int,
    val proteinG: Double,
    val carbsG: Double,
    val fatG: Double,
    val fiberG: Double = 0.0,
    val allergens: String = "",
    val dietaryTags: String = "",
    val sourceLabel: String = "Local Reference Catalog (Estimated)",
    val isFavorite: Boolean = false,
    val isCustom: Boolean = false
)

@Entity(tableName = "meal_logs")
data class MealLogEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val dateKey: String,
    val category: String,
    val customCategoryName: String = "",
    val foodName: String,
    val portionLabel: String,
    val quantity: Double = 1.0,
    val calories: Int,
    val proteinG: Double,
    val carbsG: Double,
    val fatG: Double,
    val fiberG: Double = 0.0,
    val notes: String = "",
    val isEstimated: Boolean = true,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "exercises")
data class ExerciseEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val name: String,
    val muscleGroup: String,
    val movementType: String,
    val difficulty: String,
    val equipment: String,
    val location: String,
    val instructions: String,
    val commonMistakes: String,
    val safetyNotes: String,
    val beginnerAlternative: String,
    val defaultSets: Int = 3,
    val defaultReps: String = "10-12",
    val defaultRestSec: Int = 60,
    val isCustom: Boolean = false
)

@Entity(tableName = "workout_templates")
data class WorkoutTemplateEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val name: String,
    val focusArea: String,
    val exercisesSummary: String,
    val estimatedMinutes: Int,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "workout_sessions")
data class WorkoutSessionEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val dateKey: String,
    val title: String,
    val activityType: String,
    val durationMinutes: Int,
    val distanceKm: Double? = null,
    val intensity: String = "Moderate",
    val rpe: Int = 6,
    val estimatedCalories: Int? = null,
    val exercisesCompletedSummary: String = "",
    val notes: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "sleep_logs")
data class SleepLogEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val dateKey: String,
    val bedtimeLabel: String,
    val wakeTimeLabel: String,
    val durationMinutes: Int,
    val qualityScore: Int,
    val sourceLabel: String = "Manual Entry",
    val notes: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "activity_logs")
data class ActivityLogEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val dateKey: String,
    val steps: Int,
    val activeMinutes: Int,
    val sourceLabel: String = "Manual Entry",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "journal_entries")
data class JournalEntryEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val dateKey: String,
    val title: String,
    val body: String,
    val mood: String,
    val energyLevel: Int,
    val highlights: String = "",
    val challenges: String = "",
    val gratitude: String = "",
    val tags: String = "",
    val isFavorite: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "habits")
data class HabitEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val name: String,
    val scheduleLabel: String = "Daily",
    val reminderTimeLabel: String = "",
    val category: String = "Wellness",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "habit_completions")
data class HabitCompletionEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val habitId: String,
    val dateKey: String,
    val completedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "planner_tasks")
data class TaskEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val dateKey: String,
    val title: String,
    val description: String = "",
    val category: String = "Fitness",
    val priority: String = "MEDIUM",
    val isRecurring: Boolean = false,
    val isCompleted: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "fitness_goals")
data class GoalEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val title: String,
    val category: String,
    val currentValue: Double,
    val targetValue: Double,
    val unitLabel: String,
    val deadlineDateKey: String = "",
    val isCompleted: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)
