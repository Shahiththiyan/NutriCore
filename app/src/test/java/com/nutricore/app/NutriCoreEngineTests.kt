package com.nutricore.app

import com.nutricore.app.domain.engine.NutrientGapEngine
import com.nutricore.app.domain.engine.NutritionTargetCalculator
import com.nutricore.app.domain.engine.SmartSearchMatcher
import com.nutricore.app.domain.model.ActivityLevel
import com.nutricore.app.domain.model.DietaryMode
import com.nutricore.app.domain.model.FoodItem
import com.nutricore.app.domain.model.GlycemicIndex
import com.nutricore.app.domain.model.GroceryCategory
import com.nutricore.app.domain.model.HealthGoal
import com.nutricore.app.domain.model.MealSlot
import com.nutricore.app.domain.model.NutrientSnapshot
import com.nutricore.app.domain.model.RegionPreference
import com.nutricore.app.domain.model.Sex
import com.nutricore.app.domain.model.Superfood
import com.nutricore.app.domain.model.UserProfile
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class NutriCoreEngineTests {

    private val sampleFoods = listOf(
        FoodItem(
            id = "kurakkan_pittu",
            name = "Kurakkan Pittu (Finger Millet Steamed Cake)",
            tamilName = "Kurakkan Pittu",
            englishName = "Finger Millet Steamed Cake",
            category = "Breakfast & Tiffin",
            servingLabel = "1 cup",
            servingGrams = 165.0,
            caloriesPerServing = 252.0,
            proteinG = 6.8,
            carbsG = 43.0,
            fiberG = 6.8,
            fatG = 5.2,
            saturatedFatG = 1.1,
            cholesterolMg = 0.0,
            ironMg = 3.2,
            calciumMg = 215.0,
            potassiumMg = 280.0,
            vitaminCMg = 2.0,
            vitaminB12Mcg = 0.0,
            vitaminDMcg = 0.0,
            glycemicIndex = GlycemicIndex.LOW,
            dietType = DietaryMode.PURE_VEG,
            regions = setOf(RegionPreference.SRILANKAN_TAMIL, RegionPreference.INDIAN_TAMIL, RegionPreference.DIASPORA),
            tags = setOf("LOW_GI", "CHOLESTEROL_FRIENDLY", "CALCIUM_RICH"),
            mealSlots = setOf(MealSlot.BREAKFAST, MealSlot.DINNER),
            searchAliases = listOf("ragi puttu", "pittu", "puttu"),
            imageAsset = "dish_kurakkan_pittu.webp"
        ),
        FoodItem(
            id = "red_rice_idiyappam",
            name = "Sigappu Arisi Idiyappam (Red Rice String Hoppers)",
            tamilName = "Sigappu Arisi Idiyappam",
            englishName = "Red Rice String Hoppers",
            category = "Breakfast & Tiffin",
            servingLabel = "5 string hoppers",
            servingGrams = 150.0,
            caloriesPerServing = 215.0,
            proteinG = 5.2,
            carbsG = 43.0,
            fiberG = 4.4,
            fatG = 1.4,
            saturatedFatG = 0.3,
            cholesterolMg = 0.0,
            ironMg = 1.9,
            calciumMg = 32.0,
            potassiumMg = 140.0,
            vitaminCMg = 0.0,
            vitaminB12Mcg = 0.0,
            vitaminDMcg = 0.0,
            glycemicIndex = GlycemicIndex.LOW,
            dietType = DietaryMode.PURE_VEG,
            regions = setOf(RegionPreference.SRILANKAN_TAMIL, RegionPreference.DIASPORA),
            tags = setOf("LOW_GI", "CHOLESTEROL_FRIENDLY"),
            mealSlots = setOf(MealSlot.BREAKFAST, MealSlot.DINNER),
            searchAliases = listOf("string hoppers", "idiappam"),
            imageAsset = "dish_idiyappam.webp"
        ),
        FoodItem(
            id = "sf_guava",
            name = "Guava (Koyyapazham)",
            tamilName = "Koyyapazham",
            englishName = "Guava",
            category = "Fruits",
            servingLabel = "1 medium (100g)",
            servingGrams = 100.0,
            caloriesPerServing = 68.0,
            proteinG = 2.6,
            carbsG = 14.3,
            fiberG = 5.4,
            fatG = 1.0,
            saturatedFatG = 0.3,
            cholesterolMg = 0.0,
            ironMg = 0.3,
            calciumMg = 18.0,
            magnesiumMg = 22.0,
            zincMg = 0.2,
            potassiumMg = 417.0,
            vitaminCMg = 228.0,
            vitaminB12Mcg = 0.0,
            vitaminDMcg = 0.0,
            glycemicIndex = GlycemicIndex.LOW,
            dietType = DietaryMode.PURE_VEG,
            regions = setOf(RegionPreference.INDIAN_TAMIL, RegionPreference.SRILANKAN_TAMIL, RegionPreference.DIASPORA),
            tags = setOf("FRUIT", "POTASSIUM", "VITAMIN_C", "LOW_GI"),
            mealSlots = setOf(MealSlot.SNACK, MealSlot.BREAKFAST),
            searchAliases = listOf("guava", "koyya"),
            imageAsset = "sf_guava.webp",
            isSuperfood = true
        ),
        FoodItem(
            id = "mathi_curry",
            name = "Mathi Meen Kuzhambu (Sardine Curry)",
            tamilName = "Mathi Meen Kuzhambu",
            englishName = "Sardine Curry",
            category = "Seafood & Fish",
            servingLabel = "1 bowl",
            servingGrams = 180.0,
            caloriesPerServing = 244.0,
            proteinG = 23.4,
            carbsG = 6.2,
            fiberG = 1.8,
            fatG = 13.8,
            saturatedFatG = 3.1,
            cholesterolMg = 68.0,
            ironMg = 3.2,
            calciumMg = 315.0,
            potassiumMg = 380.0,
            vitaminCMg = 4.0,
            vitaminB12Mcg = 7.6,
            vitaminDMcg = 8.8,
            glycemicIndex = GlycemicIndex.LOW,
            dietType = DietaryMode.SEAFOOD,
            regions = setOf(RegionPreference.INDIAN_TAMIL, RegionPreference.SRILANKAN_TAMIL, RegionPreference.DIASPORA),
            tags = setOf("HIGH_PROTEIN", "B12_RICH", "VITAMIN_D", "CHOLESTEROL_FRIENDLY"),
            mealSlots = setOf(MealSlot.LUNCH, MealSlot.DINNER),
            searchAliases = listOf("sardine curry", "fish curry"),
            imageAsset = "dish_fish_curry.webp"
        ),
        FoodItem(
            id = "kozhi_varuval",
            name = "Kozhi Milagu Varuval (Pepper Chicken)",
            tamilName = "Kozhi Milagu Varuval",
            englishName = "Pepper Chicken",
            category = "Poultry & Meat",
            servingLabel = "1 katori",
            servingGrams = 150.0,
            caloriesPerServing = 232.0,
            proteinG = 31.2,
            carbsG = 4.6,
            fiberG = 1.2,
            fatG = 9.4,
            saturatedFatG = 2.1,
            cholesterolMg = 82.0,
            ironMg = 2.0,
            calciumMg = 32.0,
            potassiumMg = 310.0,
            vitaminCMg = 1.0,
            vitaminB12Mcg = 0.8,
            vitaminDMcg = 0.3,
            glycemicIndex = GlycemicIndex.LOW,
            dietType = DietaryMode.NON_VEG,
            regions = setOf(RegionPreference.INDIAN_TAMIL, RegionPreference.DIASPORA),
            tags = setOf("HIGH_PROTEIN", "LOW_GI"),
            mealSlots = setOf(MealSlot.LUNCH, MealSlot.DINNER),
            searchAliases = listOf("chicken", "pepper chicken"),
            imageAsset = "dish_egg_chicken.webp"
        ),
        FoodItem(
            id = "sf_vendhayam",
            name = "Vendhayam (Fenugreek Seeds)",
            tamilName = "Vendhayam",
            englishName = "Fenugreek Seeds",
            category = "Superfoods",
            servingLabel = "1 tsp",
            servingGrams = 5.0,
            caloriesPerServing = 16.0,
            proteinG = 1.2,
            carbsG = 2.9,
            fiberG = 1.3,
            fatG = 0.3,
            saturatedFatG = 0.1,
            cholesterolMg = 0.0,
            ironMg = 1.7,
            calciumMg = 9.0,
            magnesiumMg = 65.0,
            zincMg = 2.2,
            potassiumMg = 39.0,
            vitaminCMg = 0.2,
            vitaminB12Mcg = 0.0,
            vitaminDMcg = 0.0,
            glycemicIndex = GlycemicIndex.LOW,
            dietType = DietaryMode.PURE_VEG,
            regions = setOf(RegionPreference.INDIAN_TAMIL, RegionPreference.SRILANKAN_TAMIL, RegionPreference.DIASPORA),
            tags = setOf("SOLUBLE_FIBER", "CHOLESTEROL_FRIENDLY", "LOW_GI", "MAGNESIUM_RICH", "ZINC_RICH"),
            mealSlots = setOf(MealSlot.BREAKFAST, MealSlot.LUNCH),
            searchAliases = listOf("fenugreek", "methi"),
            imageAsset = "superfood_seeds_spices.webp",
            isSuperfood = true
        )
    )

    private val sampleSuperfoods = listOf(
        Superfood(
            id = "sf_1",
            foodId = "sf_vendhayam",
            name = "Vendhayam (Fenugreek Seeds)",
            tamilName = "Vendhayam",
            englishName = "Fenugreek Seeds",
            tagline = "Soluble fiber for cholesterol & glucose",
            servingLabel = "1 tsp",
            keyNutrients = listOf("Soluble Fiber", "Iron"),
            goalTags = setOf(HealthGoal.HIGH_CHOLESTEROL, HealthGoal.DIABETES_CONTROL),
            dietType = DietaryMode.PURE_VEG,
            regions = setOf(RegionPreference.INDIAN_TAMIL, RegionPreference.SRILANKAN_TAMIL, RegionPreference.DIASPORA),
            howToUseTamil = "Soak overnight",
            abroadTip = "Spice aisle fenugreek",
            groceryCategory = GroceryCategory.SPICES_SUPERFOODS,
            imageAsset = "superfood_seeds_spices.webp",
            calories = 16.0, proteinG = 1.2, fiberG = 1.3, ironMg = 1.7, calciumMg = 9.0,
            magnesiumMg = 65.0, zincMg = 2.2, potassiumMg = 39.0, vitaminCMg = 0.2,
            vitaminB12Mcg = 0.0, vitaminDMcg = 0.0, saturatedFatG = 0.1
        ),
        Superfood(
            id = "super_guava",
            foodId = "sf_guava",
            name = "Guava",
            tamilName = "Koyyapazham",
            englishName = "Guava",
            tagline = "Vitamin C & Potassium powerhouse",
            servingLabel = "1 medium (100g)",
            keyNutrients = listOf("228mg Vit C", "417mg Potassium"),
            goalTags = setOf(HealthGoal.DAILY_BALANCED),
            dietType = DietaryMode.PURE_VEG,
            regions = setOf(RegionPreference.INDIAN_TAMIL, RegionPreference.SRILANKAN_TAMIL, RegionPreference.DIASPORA),
            howToUseTamil = "Eat fresh with skin",
            abroadTip = "Fresh tropical fruit aisle",
            groceryCategory = GroceryCategory.FRESH_PRODUCE,
            imageAsset = "sf_guava.webp",
            calories = 68.0, proteinG = 2.6, fiberG = 5.4, ironMg = 0.3, calciumMg = 18.0,
            magnesiumMg = 22.0, zincMg = 0.2, potassiumMg = 417.0, vitaminCMg = 228.0,
            vitaminB12Mcg = 0.0, vitaminDMcg = 0.0, saturatedFatG = 0.3
        )
    )

    @Test
    fun nutritionTargets_adaptForMuscleGainHighCholesterolAndPotassiumVitC() {
        val base = UserProfile(
            age = 30, sex = Sex.MALE, heightCm = 175f, weightKg = 75f,
            activityLevel = ActivityLevel.MODERATELY_ACTIVE,
            primaryGoal = HealthGoal.DAILY_BALANCED
        )
        val balanced = NutritionTargetCalculator.calculate(base)
        val muscle = NutritionTargetCalculator.calculate(base.copy(primaryGoal = HealthGoal.MUSCLE_GAIN))
        val cholesterol = NutritionTargetCalculator.calculate(base.copy(primaryGoal = HealthGoal.HIGH_CHOLESTEROL))
        val weightLoss = NutritionTargetCalculator.calculate(base.copy(primaryGoal = HealthGoal.WEIGHT_LOSS))

        assertTrue(muscle.proteinG >= 120.0)
        assertTrue(muscle.caloriesKcal > balanced.caloriesKcal)
        assertTrue(cholesterol.saturatedFatMaxG < balanced.saturatedFatMaxG)
        assertEquals(180.0, cholesterol.cholesterolMaxMg, 0.1)
        assertTrue(cholesterol.fiberG >= 36.0)
        assertTrue(weightLoss.caloriesKcal < balanced.caloriesKcal)

        // Potassium & Vitamin C targets
        assertTrue(balanced.potassiumMg >= 3400.0)
        assertTrue(balanced.vitaminCMg >= 90.0)
        assertTrue(cholesterol.potassiumMg > balanced.potassiumMg)

        // BMI calculation
        val bmi = NutritionTargetCalculator.calculateBmi(175f, 70f)
        assertEquals(22.9, bmi.bmi, 0.2)
        assertTrue(bmi.healthyMinKg < 70.0 && bmi.healthyMaxKg > 70.0)
    }

    @Test
    fun smartSearch_matchesTamilSriLankanAndTanglishVariations() {
        val puttuMatches = SmartSearchMatcher.filterFoods(sampleFoods, "puttu")
        assertTrue(puttuMatches.any { it.id == "kurakkan_pittu" })

        val ragiMatches = SmartSearchMatcher.filterFoods(sampleFoods, "ragi")
        assertTrue(ragiMatches.any { it.id == "kurakkan_pittu" })

        val stringHopperMatches = SmartSearchMatcher.filterFoods(sampleFoods, "string hoppers")
        assertTrue(stringHopperMatches.any { it.id == "red_rice_idiyappam" })
    }

    @Test
    fun gapFinder_strictlyEnforcesPureVegAndFlagsHighSaturatedFat() {
        val profile = UserProfile(
            primaryGoal = HealthGoal.HIGH_CHOLESTEROL,
            selectedGoals = setOf(HealthGoal.HIGH_CHOLESTEROL, HealthGoal.DIABETES_CONTROL),
            dietaryMode = DietaryMode.PURE_VEG,
            regionPreference = RegionPreference.SRILANKAN_TAMIL
        )
        val targets = NutritionTargetCalculator.calculate(profile)
        val intake = NutrientSnapshot(
            calories = 950.0,
            proteinG = 18.0,
            carbsG = 120.0,
            fiberG = 8.0,
            saturatedFatG = targets.saturatedFatMaxG * 0.9,
            cholesterolMg = 20.0,
            ironMg = 4.0,
            vitaminB12Mcg = 0.1,
            vitaminDMcg = 0.0
        )

        val gaps = NutrientGapEngine.analyze(
            profile = profile,
            targets = targets,
            intake = intake,
            allFoods = sampleFoods,
            allSuperfoods = sampleSuperfoods,
            highGiLoggedCount = 1
        )

        assertTrue("Should detect Saturated Fat warning", gaps.any { it.id == "gap_sat_fat" && it.isLimitAlert })
        assertTrue("Should detect High-GI warning for Diabetes goal", gaps.any { it.id == "gap_gi_load" })

        val recommendedIds = gaps.flatMap { it.recommendations }.map { it.foodId }
        assertFalse(recommendedIds.contains("mathi_curry"))
        assertFalse(recommendedIds.contains("kozhi_varuval"))
    }

    @Test
    fun gapFinder_surfacesPotassiumVitaminCMagnesiumAndZincWithWholeFoods() {
        val profile = UserProfile(
            age = 33, sex = Sex.MALE, heightCm = 175f, weightKg = 72f,
            primaryGoal = HealthGoal.DAILY_BALANCED,
            dietaryMode = DietaryMode.NON_VEG
        )
        val targets = NutritionTargetCalculator.calculate(profile)
        val intake = NutrientSnapshot(
            calories = 1600.0,
            proteinG = targets.proteinG,
            ironMg = targets.ironMg,
            fiberG = targets.fiberG,
            calciumMg = targets.calciumMg,
            vitaminB12Mcg = targets.vitaminB12Mcg,
            vitaminDMcg = targets.vitaminDMcg,
            magnesiumMg = 80.0,
            zincMg = 2.0,
            potassiumMg = 400.0,
            vitaminCMg = 5.0
        )

        val gaps = NutrientGapEngine.analyze(profile, targets, intake, sampleFoods, sampleSuperfoods)
        assertTrue("Magnesium gap should be surfaced", gaps.any { it.id == "gap_magnesium" })
        assertTrue("Zinc gap should be surfaced", gaps.any { it.id == "gap_zinc" })
        assertTrue("Potassium gap should be surfaced", gaps.any { it.id == "gap_potassium" })
        assertTrue("Vitamin C gap should be surfaced", gaps.any { it.id == "gap_vit_c" })

        val vitCRecs = gaps.first { it.id == "gap_vit_c" }.recommendations.map { it.foodId }
        assertTrue("Guava should be recommended for Vitamin C", vitCRecs.contains("sf_guava"))

        assertNotNull(NutrientGapEngine.findAbroadSwap("Murungai Keerai"))
        assertNotNull(NutrientGapEngine.findAbroadSwap("Mappillai Samba"))
    }

    @Test
    fun nutrientSnapshot_divideByComputesWeeklyAverageCleanly() {
        val day1 = NutrientSnapshot(calories = 1800.0, proteinG = 90.0, potassiumMg = 3000.0, vitaminCMg = 100.0)
        val day2 = NutrientSnapshot(calories = 2200.0, proteinG = 110.0, potassiumMg = 3600.0, vitaminCMg = 80.0)
        val avg = (day1 + day2).divideBy(2.0)

        assertEquals(2000.0, avg.calories, 0.01)
        assertEquals(100.0, avg.proteinG, 0.01)
        assertEquals(3300.0, avg.potassiumMg, 0.01)
        assertEquals(90.0, avg.vitaminCMg, 0.01)
    }
}
