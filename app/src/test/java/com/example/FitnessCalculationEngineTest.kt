package com.example

import com.example.domain.ActivityLevel
import com.example.domain.BmiAssessment
import com.example.domain.FitnessCalculationEngine
import com.example.domain.FitnessGoalType
import com.example.domain.GenderOption
import com.example.domain.StreakCalculator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class FitnessCalculationEngineTest {

    @Test
    fun `under 18 hides adult BMI and blocks calorie deficit plan`() {
        val bmi = FitnessCalculationEngine.assessBmi(
            weightKg = 60.0,
            heightCm = 170.0,
            ageYears = 16,
            hideWeightAndBmi = false
        )
        assertTrue(bmi is BmiAssessment.YouthOrHidden)

        val plan = FitnessCalculationEngine.calculatePlan(
            weightKg = 60.0,
            heightCm = 170.0,
            ageYears = 16,
            gender = GenderOption.MALE,
            activityLevel = ActivityLevel.MODERATE,
            goal = FitnessGoalType.LOSE_WEIGHT,
            weeklyRateKg = 0.5,
            isPregnantOrBreastfeeding = false
        )
        assertFalse(plan.isSafeToCalculate)
        assertNull(plan.targetCaloriesKcal)
        assertNotNull(plan.safetyMessage)
    }

    @Test
    fun `pregnancy mode disables weight loss plan`() {
        val plan = FitnessCalculationEngine.calculatePlan(
            weightKg = 68.0,
            heightCm = 165.0,
            ageYears = 29,
            gender = GenderOption.FEMALE,
            activityLevel = ActivityLevel.LIGHT,
            goal = FitnessGoalType.LOSE_WEIGHT,
            weeklyRateKg = 0.5,
            isPregnantOrBreastfeeding = true
        )
        assertFalse(plan.isSafeToCalculate)
        assertNull(plan.targetCaloriesKcal)
    }

    @Test
    fun `aggressive rate is flagged and safety floor prevents extreme deficit`() {
        val plan = FitnessCalculationEngine.calculatePlan(
            weightKg = 54.0,
            heightCm = 160.0,
            ageYears = 28,
            gender = GenderOption.FEMALE,
            activityLevel = ActivityLevel.SEDENTARY,
            goal = FitnessGoalType.LOSE_WEIGHT,
            weeklyRateKg = 1.5,
            isPregnantOrBreastfeeding = false
        )
        assertTrue(plan.isSafeToCalculate)
        assertNotNull(plan.aggressiveRateWarning)
        assertTrue((plan.targetCaloriesKcal ?: 0) >= FitnessCalculationEngine.MIN_SAFE_CALORIES_FEMALE_OR_NEUTRAL)
    }

    @Test
    fun `mifflin st jeor neutral midpoint works without gender`() {
        val plan = FitnessCalculationEngine.calculatePlan(
            weightKg = 70.0,
            heightCm = 175.0,
            ageYears = 30,
            gender = GenderOption.PREFER_NOT_TO_SAY,
            activityLevel = ActivityLevel.MODERATE,
            goal = FitnessGoalType.GENERAL_FITNESS,
            weeklyRateKg = 0.0,
            isPregnantOrBreastfeeding = false
        )
        assertTrue(plan.isSafeToCalculate)
        assertEquals(1566, plan.estimatedBmrKcal)
        assertTrue(plan.formulaNote.contains("neutral midpoint"))
    }

    @Test
    fun `unit conversions round trip accurately`() {
        val lbs = FitnessCalculationEngine.kgToLbs(70.0)
        val kg = FitnessCalculationEngine.lbsToKg(lbs)
        assertEquals(70.0, kg, 0.01)

        val inches = FitnessCalculationEngine.cmToInches(180.0)
        val cm = FitnessCalculationEngine.inchesToCm(inches)
        assertEquals(180.0, cm, 0.01)
    }

    @Test
    fun `habit streak computes consecutive days fairly`() {
        val keys = setOf("2026-11-29", "2026-11-30", "2026-12-01")
        val (current, best) = StreakCalculator.computeStreak(keys, todayKey = "2026-12-02")
        assertEquals(3, current)
        assertEquals(3, best)
    }
}
