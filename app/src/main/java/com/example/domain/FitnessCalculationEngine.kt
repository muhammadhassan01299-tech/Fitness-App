package com.example.domain

import java.util.Calendar
import kotlin.math.roundToInt

sealed class BmiAssessment {
    data class AdultScreening(
        val value: Double,
        val category: String,
        val note: String
    ) : BmiAssessment()

    data class YouthOrHidden(val reason: String) : BmiAssessment()
}

data class CaloriePlanResult(
    val isSafeToCalculate: Boolean,
    val estimatedBmrKcal: Int?,
    val estimatedTdeeKcal: Int?,
    val targetCaloriesKcal: Int?,
    val proteinMinGrams: Int?,
    val proteinMaxGrams: Int?,
    val safetyMessage: String?,
    val aggressiveRateWarning: String?,
    val formulaNote: String
)

data class HydrationEstimate(
    val estimatedMl: Int,
    val formulaNote: String
)

data class WellnessSnapshotSummary(
    val bmi: BmiAssessment,
    val caloriePlan: CaloriePlanResult,
    val hydrationEstimate: HydrationEstimate
)

object FitnessCalculationEngine {

    const val MIN_SAFE_CALORIES_FEMALE_OR_NEUTRAL = 1200
    const val MIN_SAFE_CALORIES_MALE = 1500
    const val MAX_SAFE_WEEKLY_LOSS_KG = 0.75

    fun kgToLbs(kg: Double): Double = kg * 2.20462262
    fun lbsToKg(lbs: Double): Double = lbs / 2.20462262
    fun cmToInches(cm: Double): Double = cm / 2.54
    fun inchesToCm(inches: Double): Double = inches * 2.54
    fun mlToOz(ml: Int): Double = ml / 29.5735
    fun ozToMl(oz: Double): Int = (oz * 29.5735).roundToInt()
    fun kmToMiles(km: Double): Double = km * 0.621371
    fun milesToKm(miles: Double): Double = miles / 0.621371

    fun formatWeight(kg: Double, unitSystem: UnitSystem): String =
        if (unitSystem == UnitSystem.METRIC) {
            String.format("%.1f kg", kg)
        } else {
            String.format("%.1f lb", kgToLbs(kg))
        }

    fun formatLength(cm: Double, unitSystem: UnitSystem): String =
        if (unitSystem == UnitSystem.METRIC) {
            String.format("%.1f cm", cm)
        } else {
            String.format("%.1f in", cmToInches(cm))
        }

    fun formatVolume(ml: Int, unitSystem: UnitSystem): String =
        if (unitSystem == UnitSystem.METRIC) {
            "$ml ml"
        } else {
            String.format("%.1f fl oz", mlToOz(ml))
        }

    fun calculateAgeYears(birthYear: Int, currentYear: Int = Calendar.getInstance().get(Calendar.YEAR)): Int =
        (currentYear - birthYear).coerceIn(0, 120)

    fun assessBmi(
        weightKg: Double,
        heightCm: Double,
        ageYears: Int,
        hideWeightAndBmi: Boolean
    ): BmiAssessment {
        if (hideWeightAndBmi) {
            return BmiAssessment.YouthOrHidden("Weight and BMI metrics are hidden per your wellness preferences.")
        }
        if (ageYears < 18) {
            return BmiAssessment.YouthOrHidden(
                "Under 18: adult BMI categories do not apply. Focus on balanced nutrition, sleep, and age-appropriate movement with guidance from a parent or clinician."
            )
        }
        if (weightKg <= 0.0 || heightCm <= 50.0) {
            return BmiAssessment.YouthOrHidden("Enter valid height and weight to view an estimated BMI screening indicator.")
        }
        val heightM = heightCm / 100.0
        val bmi = weightKg / (heightM * heightM)
        val rounded = (bmi * 10.0).roundToInt() / 10.0
        val category = when {
            rounded < 18.5 -> "Below typical range"
            rounded < 25.0 -> "Typical reference range"
            rounded < 30.0 -> "Above typical range"
            else -> "Higher reference range"
        }
        return BmiAssessment.AdultScreening(
            value = rounded,
            category = category,
            note = "Estimated screening indicator only (weight / height²). Does not account for muscle mass, bone density, or medical context."
        )
    }

    /**
     * Computes Mifflin-St Jeor BMR, TDEE, and safety-bounded energy/protein ranges.
     */
    fun calculatePlan(
        weightKg: Double,
        heightCm: Double,
        ageYears: Int,
        gender: GenderOption,
        activityLevel: ActivityLevel,
        goal: FitnessGoalType,
        weeklyRateKg: Double,
        isPregnantOrBreastfeeding: Boolean
    ): CaloriePlanResult {
        if (isPregnantOrBreastfeeding) {
            return CaloriePlanResult(
                isSafeToCalculate = false,
                estimatedBmrKcal = null,
                estimatedTdeeKcal = null,
                targetCaloriesKcal = null,
                proteinMinGrams = null,
                proteinMaxGrams = null,
                safetyMessage = "Pregnancy / breastfeeding mode active: BELC Fitness does not generate calorie-deficit or weight-loss plans. Please consult your qualified healthcare provider for personalized nutrition guidance.",
                aggressiveRateWarning = null,
                formulaNote = "Safety block applied for pregnancy/breastfeeding."
            )
        }

        if (ageYears < 18) {
            return CaloriePlanResult(
                isSafeToCalculate = false,
                estimatedBmrKcal = null,
                estimatedTdeeKcal = null,
                targetCaloriesKcal = null,
                proteinMinGrams = null,
                proteinMaxGrams = null,
                safetyMessage = "Under 18 safety protection: calorie targets and weight-loss plans are disabled. Prioritize steady energy, hydration, sleep, and joyful movement with a parent or clinician.",
                aggressiveRateWarning = null,
                formulaNote = "Youth safety protection active (under 18)."
            )
        }

        if (weightKg < 25.0 || heightCm < 100.0) {
            return CaloriePlanResult(
                isSafeToCalculate = false,
                estimatedBmrKcal = null,
                estimatedTdeeKcal = null,
                targetCaloriesKcal = null,
                proteinMinGrams = null,
                proteinMaxGrams = null,
                safetyMessage = "Insufficient or out-of-range measurements to calculate a safe estimate.",
                aggressiveRateWarning = null,
                formulaNote = "Waiting for valid height and weight inputs."
            )
        }

        val sexConstant = when (gender) {
            GenderOption.MALE -> 5.0
            GenderOption.FEMALE -> -161.0
            GenderOption.PREFER_NOT_TO_SAY, GenderOption.NON_BINARY -> -78.0
        }
        val bmrRaw = (10.0 * weightKg) + (6.25 * heightCm) - (5.0 * ageYears) + sexConstant
        val bmr = bmrRaw.roundToInt()
        val tdee = (bmrRaw * activityLevel.factor).roundToInt()

        val floor = if (gender == GenderOption.MALE) MIN_SAFE_CALORIES_MALE else MIN_SAFE_CALORIES_FEMALE_OR_NEUTRAL

        var aggressiveWarning: String? = null
        val requestedDeltaKcal = when (goal) {
            FitnessGoalType.LOSE_WEIGHT -> {
                val safeRate = if (weeklyRateKg > MAX_SAFE_WEEKLY_LOSS_KG || weeklyRateKg > weightKg * 0.01) {
                    aggressiveWarning = "Requested rate (${String.format("%.2f", weeklyRateKg)} kg/wk) is aggressive. Adjusted to a safer pace of 0.5 kg/wk (~500 kcal/day deficit)."
                    0.5
                } else {
                    weeklyRateKg.coerceIn(0.15, MAX_SAFE_WEEKLY_LOSS_KG)
                }
                -((safeRate * 7700.0) / 7.0).roundToInt()
            }
            FitnessGoalType.GAIN_WEIGHT -> {
                val safeGain = weeklyRateKg.coerceIn(0.15, 0.5)
                if (weeklyRateKg > 0.5) {
                    aggressiveWarning = "Rapid weight gain rates add excess fatigue; capped at a steady 0.5 kg/wk surplus."
                }
                ((safeGain * 7700.0) / 7.0).roundToInt()
            }
            FitnessGoalType.BUILD_STRENGTH -> 200
            else -> 0
        }

        val rawTarget = tdee + requestedDeltaKcal
        val clampedTarget = if (rawTarget < floor) {
            aggressiveWarning = (aggressiveWarning?.let { "$it " } ?: "") +
                "Target raised to the conservative minimum safety floor ($floor kcal/day) to avoid extreme restriction."
            floor
        } else {
            rawTarget
        }

        val referenceWeight = weightKg.coerceAtMost(110.0)
        val (pMinFactor, pMaxFactor) = if (goal == FitnessGoalType.BUILD_STRENGTH) {
            1.5 to 2.0
        } else {
            1.2 to 1.6
        }
        val proteinMin = (referenceWeight * pMinFactor).roundToInt()
        val proteinMax = (referenceWeight * pMaxFactor).roundToInt()

        val sexLimitation = if (gender == GenderOption.PREFER_NOT_TO_SAY || gender == GenderOption.NON_BINARY) {
            " Uses neutral midpoint between standard Mifflin-St Jeor coefficients; actual resting energy varies with lean body mass."
        } else {
            ""
        }

        return CaloriePlanResult(
            isSafeToCalculate = true,
            estimatedBmrKcal = bmr,
            estimatedTdeeKcal = tdee,
            targetCaloriesKcal = clampedTarget,
            proteinMinGrams = proteinMin,
            proteinMaxGrams = proteinMax,
            safetyMessage = null,
            aggressiveRateWarning = aggressiveWarning,
            formulaNote = "Estimated via Mifflin-St Jeor BMR × ${activityLevel.factor} (${activityLevel.label}).$sexLimitation"
        )
    }

    fun estimateHydration(weightKg: Double): HydrationEstimate {
        val safeWeight = weightKg.coerceIn(35.0, 150.0)
        val ml = ((safeWeight * 32.0) / 50.0).roundToInt() * 50
        return HydrationEstimate(
            estimatedMl = ml.coerceIn(1500, 4000),
            formulaNote = "Estimated baseline (~32 ml/kg) adjusted cleanly to your daily comfort. Not a medical prescription."
        )
    }

    fun summarize(
        weightKg: Double,
        heightCm: Double,
        birthYear: Int,
        gender: GenderOption,
        activityLevel: ActivityLevel,
        goal: FitnessGoalType,
        weeklyRateKg: Double,
        isPregnantOrBreastfeeding: Boolean,
        hideWeightAndBmi: Boolean
    ): WellnessSnapshotSummary {
        val age = calculateAgeYears(birthYear)
        return WellnessSnapshotSummary(
            bmi = assessBmi(weightKg, heightCm, age, hideWeightAndBmi),
            caloriePlan = calculatePlan(
                weightKg = weightKg,
                heightCm = heightCm,
                ageYears = age,
                gender = gender,
                activityLevel = activityLevel,
                goal = goal,
                weeklyRateKg = weeklyRateKg,
                isPregnantOrBreastfeeding = isPregnantOrBreastfeeding
            ),
            hydrationEstimate = estimateHydration(weightKg)
        )
    }
}
