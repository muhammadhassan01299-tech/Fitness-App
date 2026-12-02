package com.example.domain

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

enum class UnitSystem { METRIC, IMPERIAL }

enum class GenderOption(val label: String) {
    PREFER_NOT_TO_SAY("Prefer not to say"),
    FEMALE("Female"),
    MALE("Male"),
    NON_BINARY("Non-binary / Other")
}

enum class ActivityLevel(
    val label: String,
    val factor: Double,
    val description: String
) {
    SEDENTARY("Sedentary", 1.2, "Desk work, minimal daily walking"),
    LIGHT("Lightly Active", 1.375, "Light walks or 1–3 gentle sessions/week"),
    MODERATE("Moderately Active", 1.55, "Active job or 3–5 workouts/week"),
    ACTIVE("Very Active", 1.725, "Hard training 6–7 days/week"),
    ATHLETE("Extra Active", 1.9, "Physical labor + daily intense training")
}

enum class FitnessGoalType(val label: String, val isWeightFocused: Boolean) {
    GENERAL_FITNESS("General Wellness & Consistency", false),
    BUILD_STRENGTH("Build Strength & Muscle", false),
    IMPROVE_ENDURANCE("Improve Endurance & Stamina", false),
    MOBILITY("Mobility & Recovery", false),
    MAINTAIN("Maintain Current Balance", false),
    LOSE_WEIGHT("Gradual Fat Loss", true),
    GAIN_WEIGHT("Healthy Weight Gain", true)
}

enum class WorkoutExperience(val label: String) {
    BEGINNER("Beginner"),
    INTERMEDIATE("Intermediate"),
    ADVANCED("Advanced")
}

enum class MealCategory(val label: String) {
    BREAKFAST("Breakfast"),
    LUNCH("Lunch"),
    DINNER("Dinner"),
    SNACK("Snack"),
    CUSTOM("Custom")
}

enum class TaskPriority(val label: String) {
    LOW("Low"),
    MEDIUM("Medium"),
    HIGH("High")
}

object DateKeyUtils {
    private val dayFormat = SimpleDateFormat("yyyy-MM-dd", Locale.US)
    private val displayDayFormat = SimpleDateFormat("EEE, MMM d", Locale.US)
    private val shortDayFormat = SimpleDateFormat("EEE", Locale.US)
    private val timeFormat = SimpleDateFormat("h:mm a", Locale.US)

    fun toDateKey(epochMillis: Long = System.currentTimeMillis()): String =
        dayFormat.format(epochMillis)

    fun shiftDateKey(dateKey: String, deltaDays: Int): String {
        val cal = calendarFromDateKey(dateKey)
        cal.add(Calendar.DAY_OF_YEAR, deltaDays)
        return dayFormat.format(cal.timeInMillis)
    }

    fun formatDisplayDate(dateKey: String): String {
        val todayKey = toDateKey()
        val yesterdayKey = shiftDateKey(todayKey, -1)
        return when (dateKey) {
            todayKey -> "Today"
            yesterdayKey -> "Yesterday"
            else -> displayDayFormat.format(calendarFromDateKey(dateKey).time)
        }
    }

    fun formatShortDay(dateKey: String): String =
        shortDayFormat.format(calendarFromDateKey(dateKey).time)

    fun formatTime(epochMillis: Long): String = timeFormat.format(epochMillis)

    fun recentDateKeys(anchorDateKey: String, days: Int = 7): List<String> =
        ((1 - days)..0).map { shiftDateKey(anchorDateKey, it) }

    fun calendarFromDateKey(dateKey: String): Calendar {
        val parts = dateKey.split("-")
        val cal = Calendar.getInstance()
        if (parts.size == 3) {
            val y = parts[0].toIntOrNull() ?: cal.get(Calendar.YEAR)
            val m = (parts[1].toIntOrNull() ?: 1) - 1
            val d = parts[2].toIntOrNull() ?: cal.get(Calendar.DAY_OF_MONTH)
            cal.set(y, m, d, 12, 0, 0)
            cal.set(Calendar.MILLISECOND, 0)
        }
        return cal
    }
}

object StreakCalculator {
    /**
     * Computes current and best consecutive-day streak cleanly from local YYYY-MM-DD keys.
     * Fair & non-punitive: if today isn't logged yet, streak continues from yesterday.
     */
    fun computeStreak(completedDateKeys: Set<String>, todayKey: String): Pair<Int, Int> {
        if (completedDateKeys.isEmpty()) return 0 to 0
        val sortedDays = completedDateKeys.map { key ->
            val cal = DateKeyUtils.calendarFromDateKey(key)
            (cal.timeInMillis / 86_400_000L)
        }.distinct().sorted()

        var best = 1
        var run = 1
        for (i in 1 until sortedDays.size) {
            if (sortedDays[i] - sortedDays[i - 1] == 1L) {
                run++
                if (run > best) best = run
            } else {
                run = 1
            }
        }

        var current = 0
        var cursorKey = if (completedDateKeys.contains(todayKey)) {
            todayKey
        } else {
            DateKeyUtils.shiftDateKey(todayKey, -1)
        }
        while (completedDateKeys.contains(cursorKey)) {
            current++
            cursorKey = DateKeyUtils.shiftDateKey(cursorKey, -1)
        }
        return current to best
    }
}
