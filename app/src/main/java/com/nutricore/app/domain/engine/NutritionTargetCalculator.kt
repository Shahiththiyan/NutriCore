package com.nutricore.app.domain.engine

import com.nutricore.app.domain.model.HealthGoal
import com.nutricore.app.domain.model.NutritionTargets
import com.nutricore.app.domain.model.Sex
import com.nutricore.app.domain.model.UserProfile
import kotlin.math.max
import kotlin.math.roundToInt

/**
 * Computes personalized BMR, TDEE, and daily macro/micro targets 100% offline.
 * Adapts targets for Diabetes Control, Weight Loss, Muscle Gain, High Cholesterol, and Balanced Nutrition.
 */
object NutritionTargetCalculator {

    fun calculate(profile: UserProfile): NutritionTargets {
        val safeAge = profile.age.coerceIn(14, 95)
        val safeHeight = profile.heightCm.toDouble().coerceIn(120.0, 225.0)
        val safeWeight = profile.weightKg.toDouble().coerceIn(32.0, 200.0)

        // Mifflin-St Jeor Equation
        val sexOffset = if (profile.sex == Sex.MALE) 5.0 else -161.0
        val bmr = (10.0 * safeWeight) + (6.25 * safeHeight) - (5.0 * safeAge) + sexOffset
        val tdee = bmr * profile.activityLevel.multiplier

        // Goal-adjusted daily calories
        val calorieAdjustment = when (profile.primaryGoal) {
            HealthGoal.WEIGHT_LOSS -> -420.0
            HealthGoal.MUSCLE_GAIN -> +260.0
            HealthGoal.DIABETES_CONTROL -> if (profile.hasGoal(HealthGoal.WEIGHT_LOSS)) -320.0 else -100.0
            HealthGoal.HIGH_CHOLESTEROL -> if (profile.hasGoal(HealthGoal.WEIGHT_LOSS)) -300.0 else 0.0
            HealthGoal.DAILY_BALANCED -> 0.0
        }
        val minCalories = if (profile.sex == Sex.MALE) 1500.0 else 1250.0
        val targetCalories = max(minCalories, tdee + calorieAdjustment).roundToInt()

        // Protein target (g/day) — elevated for Muscle Gain (1.6-2.0 g/kg) and Weight Loss preservation
        val proteinPerKg = when {
            profile.primaryGoal == HealthGoal.MUSCLE_GAIN -> 1.8
            profile.hasGoal(HealthGoal.MUSCLE_GAIN) -> 1.65
            profile.primaryGoal == HealthGoal.WEIGHT_LOSS -> 1.3
            profile.primaryGoal == HealthGoal.DIABETES_CONTROL -> 1.2
            else -> 1.05
        }
        val proteinG = (safeWeight * proteinPerKg).coerceIn(52.0, 185.0)

        // Fat share & strict saturated fat / cholesterol limits
        val isCholesterolFocus = profile.hasGoal(HealthGoal.HIGH_CHOLESTEROL)
        val isDiabetesFocus = profile.hasGoal(HealthGoal.DIABETES_CONTROL)

        val fatCalorieShare = when {
            isCholesterolFocus -> 0.24
            profile.primaryGoal == HealthGoal.WEIGHT_LOSS -> 0.25
            isDiabetesFocus -> 0.28
            else -> 0.27
        }
        val fatG = ((targetCalories * fatCalorieShare) / 9.0).coerceIn(38.0, 95.0)

        // Saturated fat: AHA/heart guideline <= 6-7% kcal for High Cholesterol, <= 10% kcal otherwise
        val satFatShare = if (isCholesterolFocus) 0.065 else 0.095
        val saturatedFatMaxG = ((targetCalories * satFatShare) / 9.0).coerceIn(11.0, 24.0)
        val cholesterolMaxMg = if (isCholesterolFocus) 180.0 else 300.0

        // Carbs fill remaining calories, capped lower for Diabetes & Weight Loss
        val proteinKcal = proteinG * 4.0
        val fatKcal = fatG * 9.0
        val rawCarbG = ((targetCalories - proteinKcal - fatKcal) / 4.0).coerceAtLeast(100.0)
        val carbsG = when {
            profile.primaryGoal == HealthGoal.DIABETES_CONTROL -> rawCarbG.coerceAtMost(targetCalories * 0.44 / 4.0)
            isDiabetesFocus -> rawCarbG.coerceAtMost(targetCalories * 0.47 / 4.0)
            else -> rawCarbG
        }

        // Fiber: higher for Diabetes & Cholesterol (soluble fiber lowers LDL & blunts glucose spikes)
        val fiberG = when {
            isDiabetesFocus || isCholesterolFocus -> 36.0
            profile.sex == Sex.MALE -> 34.0
            else -> 30.0
        }

        // Micronutrient RDAs calibrated for South Asian / Tamil adult nutrition
        val ironMg = when {
            profile.sex == Sex.FEMALE && safeAge <= 50 -> 18.0
            else -> 11.0
        }
        val calciumMg = if (safeAge >= 50) 1100.0 else 1000.0
        // Magnesium RDA: 400-420mg men, 310-320mg women; elevated for muscle recovery & glucose insulin sensitivity
        val baseMag = when {
            profile.sex == Sex.MALE && safeAge >= 31 -> 420.0
            profile.sex == Sex.MALE -> 400.0
            safeAge >= 31 -> 320.0
            else -> 310.0
        }
        val magnesiumMg = baseMag + if (profile.hasGoal(HealthGoal.MUSCLE_GAIN) || profile.hasGoal(HealthGoal.DIABETES_CONTROL)) 30.0 else 0.0

        // Zinc RDA: 11mg men, 8mg women; +1.5mg for muscle gain or pure veg phytate adjustment
        val baseZinc = if (profile.sex == Sex.MALE) 11.0 else 8.0
        val zincMg = baseZinc + if (profile.hasGoal(HealthGoal.MUSCLE_GAIN) || profile.dietaryMode == com.nutricore.app.domain.model.DietaryMode.PURE_VEG) 1.5 else 0.0

        val vitaminB12Mcg = 2.4
        val vitaminDMcg = 15.0 // 600 IU daily target (critical for indoor & diaspora users)
        val basePotassium = if (profile.sex == Sex.MALE) 3400.0 else 2600.0
        val potassiumMg = basePotassium + if (isCholesterolFocus || profile.hasGoal(HealthGoal.MUSCLE_GAIN)) 200.0 else 0.0
        val baseVitC = if (profile.sex == Sex.MALE) 90.0 else 75.0
        val vitaminCMg = baseVitC + if (profile.hasGoal(HealthGoal.MUSCLE_GAIN)) 15.0 else 0.0

        val carbToFiberMaxRatio = if (isDiabetesFocus) 6.5 else 8.5

        return NutritionTargets(
            caloriesKcal = targetCalories,
            proteinG = proteinG.round1(),
            carbsG = carbsG.round1(),
            fiberG = fiberG.round1(),
            fatG = fatG.round1(),
            saturatedFatMaxG = saturatedFatMaxG.round1(),
            cholesterolMaxMg = cholesterolMaxMg.round1(),
            ironMg = ironMg.round1(),
            calciumMg = calciumMg.round1(),
            magnesiumMg = magnesiumMg.round1(),
            zincMg = zincMg.round1(),
            potassiumMg = potassiumMg.round1(),
            vitaminCMg = vitaminCMg.round1(),
            vitaminB12Mcg = vitaminB12Mcg,
            vitaminDMcg = vitaminDMcg,
            carbToFiberMaxRatio = carbToFiberMaxRatio,
            dailyBmrKcal = bmr.roundToInt(),
            dailyTdeeKcal = tdee.roundToInt()
        )
    }

    data class BmiSummary(
        val bmi: Double,
        val category: String,
        val healthyMinKg: Double,
        val healthyMaxKg: Double
    )

    fun calculateBmi(heightCm: Float, weightKg: Float): BmiSummary {
        val hMeters = (heightCm.toDouble().coerceIn(120.0, 225.0)) / 100.0
        val safeWeight = weightKg.toDouble().coerceIn(32.0, 200.0)
        val bmi = (safeWeight / (hMeters * hMeters)).round1()
        val category = when {
            bmi < 18.5 -> "Underweight"
            bmi < 23.0 -> "Healthy (Optimal)"
            bmi < 25.0 -> "Healthy"
            bmi < 30.0 -> "Overweight"
            else -> "Obese"
        }
        val minKg = (18.5 * hMeters * hMeters).round1()
        val maxKg = (24.9 * hMeters * hMeters).round1()
        return BmiSummary(bmi = bmi, category = category, healthyMinKg = minKg, healthyMaxKg = maxKg)
    }

    private fun Double.round1(): Double = (this * 10.0).roundToInt() / 10.0
}
