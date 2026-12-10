package com.nutricore.app.domain.engine

import com.nutricore.app.domain.model.DietaryMode
import com.nutricore.app.domain.model.FoodItem
import com.nutricore.app.domain.model.GapRecommendation
import com.nutricore.app.domain.model.GapSeverity
import com.nutricore.app.domain.model.GlycemicIndex
import com.nutricore.app.domain.model.GroceryCategory
import com.nutricore.app.domain.model.HealthGoal
import com.nutricore.app.domain.model.NutrientGap
import com.nutricore.app.domain.model.NutrientSnapshot
import com.nutricore.app.domain.model.NutritionTargets
import com.nutricore.app.domain.model.RegionPreference
import com.nutricore.app.domain.model.Superfood
import com.nutricore.app.domain.model.UserProfile
import kotlin.math.roundToInt

/**
 * Inspects logged daily intake against personalized targets in real time, identifies top
 * nutrient deficits or limit alerts (Saturated Fat / Cholesterol / High GI), and recommends
 * whole foods & superfoods strictly obeying Dietary Mode and Health Goals.
 */
object NutrientGapEngine {

    fun isSingleIngredientFood(food: FoodItem): Boolean = food.isSuperfood

    fun isEverydayHomeMeal(food: FoodItem): Boolean = "EVERYDAY_MEAL" in food.tags

    private val cleanEnglishTitleById = mapOf(
        "sf_pumpkin_seeds" to "Pumpkin Seeds",
        "sf_murungai_keerai" to "Moringa Leaves",
        "sf_kurakkan_ragi" to "Finger Millet (Ragi)",
        "sf_karuppu_kavuni" to "Black Rice",
        "sf_mappillai_samba" to "Heirloom Red Rice",
        "sf_kollu" to "Horse Gram",
        "sf_karuppu_ellu" to "Black Sesame Seeds",
        "sf_vendhayam" to "Fenugreek Seeds",
        "sf_nellikai" to "Indian Gooseberry (Amla)",
        "sf_ulundhu" to "Whole Black Gram",
        "sf_vallarai" to "Gotukola Greens",
        "sf_karuveppilai" to "Fresh Curry Leaves",
        "sf_manjal_milagu" to "Turmeric & Black Pepper",
        "sf_sundakkai" to "Turkey Berry",
        "sf_kambu" to "Pearl Millet",
        "sf_thinai" to "Foxtail Millet",
        "sf_flaxseeds" to "Flaxseeds",
        "sf_chia_seeds" to "Chia Seeds",
        "sf_mathi_sardines" to "Sardines",
        "sf_pirandai" to "Veldt Grape Stem",
        "sf_karunjeeragam" to "Black Seed (Kalonji)",
        "sf_inji_ginger" to "Fresh Ginger",
        "sf_greek_yogurt" to "Greek Yogurt",
        "sf_atlantic_salmon" to "Salmon / Mackerel",
        "sf_chicken_liver" to "Chicken Liver",
        "sf_goat_liver" to "Goat Liver",
        "sf_beef_liver" to "Beef Liver",
        "sf_whole_eggs" to "Whole Egg",
        "sf_fortified_milk" to "Fortified Low-Fat Milk",
        "sf_avocado" to "Avocado",
        "sf_berries" to "Blueberries & Berries",
        "sf_strawberry" to "Strawberries",
        "sf_jackfruit" to "Jackfruit",
        "sf_wood_apple" to "Wood Apple",
        "sf_soya" to "Soya (Soybeans / Chunks)",
        "sf_walnuts_almonds" to "Walnuts",
        "sf_cashews" to "Cashew Nuts",
        "sf_pistachios" to "Pistachios",
        "sf_almonds" to "Almonds",
        "sf_peanuts" to "Peanuts (Groundnuts)",
        "sf_sunflower_seeds" to "Sunflower Seeds",
        "sf_hazelnuts" to "Hazelnuts",
        "sf_spinach_kale" to "Spinach & Kale",
        "sf_sweet_potato" to "Sweet Potato",
        "sf_cottage_cheese_tofu" to "Cottage Cheese / Tofu",
        "sf_paneer" to "Paneer",
        "sf_kefir" to "Probiotic Kefir",
        "sf_olive_oil" to "Extra-Virgin Olive Oil",
        "sf_dark_chocolate" to "Dark Chocolate (85%)",
        "sf_lentils_chickpeas" to "Whole Lentils & Chickpeas",
        "sf_mango" to "Mango",
        "sf_banana" to "Banana",
        "sf_pomegranate" to "Pomegranate",
        "sf_papaya" to "Papaya",
        "sf_guava" to "Guava",
        "sf_apple" to "Apple",
        "sf_orange" to "Orange",
        "sf_watermelon" to "Watermelon",
        "sf_grapes" to "Black & Red Grapes",
        "sf_pineapple" to "Pineapple",
        "sf_dates" to "Dates",
        "sf_coconut" to "Fresh Coconut",
        "sf_lemon" to "Lemon / Lime",
        "sf_carrot" to "Carrot",
        "sf_beetroot" to "Beetroot",
        "sf_broccoli" to "Broccoli",
        "sf_tomato" to "Tomato",
        "sf_drumstick" to "Drumstick",
        "sf_okra" to "Okra (Ladies Finger)",
        "sf_bitter_gourd" to "Bitter Gourd",
        "sf_garlic" to "Garlic",
        "sf_onion" to "Red Onion",
        "sf_cauliflower" to "Cauliflower",
        "sf_cucumber" to "Cucumber",
        "sf_green_peas" to "Green Peas",
        "sf_chicken" to "Chicken Breast",
        "sf_chicken_thigh" to "Chicken Thigh / Drumstick",
        "sf_goat" to "Goat Meat (Mutton)",
        "sf_beef" to "Lean Beef",
        "sf_pork" to "Lean Pork",
        "sf_lamb" to "Lean Lamb",
        "sf_oyster" to "Oysters",
        "sf_crab" to "Crab",
        "sf_prawn" to "Prawns / Shrimp",
        "sf_mackerel" to "Mackerel (Ayilai)",
        "sf_tuna" to "Tuna",
        "sf_anchovies" to "Anchovies (Nethili)",
        "meal_white_rice" to "White Rice",
        "meal_red_rice" to "Red Rice",
        "meal_pittu" to "Pittu",
        "meal_string_hoppers" to "String Hoppers",
        "meal_noodles" to "Noodles",
        "meal_kottu" to "Kottu Roti",
        "meal_pizza" to "Pizza (2 Slices)",
        "meal_idli" to "Idli (3 pcs)",
        "meal_dosai" to "Dosai (2 pcs)",
        "meal_chapati" to "Chapati / Roti",
        "meal_parotta" to "Parotta",
        "meal_fried_rice" to "Fried Rice",
        "meal_bread" to "Bread Toast",
        "meal_biryani" to "Biryani",
        "meal_hoppers" to "Hoppers (Appam)",
        "meal_pongal" to "Ven Pongal",
        "meal_dhal" to "Dhal (Lentil Curry)",
        "meal_sambar" to "Sambar (Lentil Stew)",
        "meal_rasam" to "Rasam",
        "meal_omelette" to "Egg Omelette (1 Egg)",
        "meal_tea_coffee" to "Milk Tea / Coffee",
        "sf_curd" to "Curd (Plain Yogurt)",
        "sf_potato" to "Potato (Boiled / Roasted)"
    )

    fun cleanSingleIngredientTitle(food: FoodItem, superfood: Superfood? = null): String {
        cleanEnglishTitleById[food.id]?.let { return it }
        val raw = superfood?.name ?: food.englishName.ifBlank { food.name }
        return raw.substringBefore("(").trim()
    }

    fun analyze(
        profile: UserProfile,
        targets: NutritionTargets,
        intake: NutrientSnapshot,
        allFoods: List<FoodItem>,
        allSuperfoods: List<Superfood>,
        highGiLoggedCount: Int = 0
    ): List<NutrientGap> {
        val dietAllowed = allFoods.filter { profile.dietaryMode.allows(it.dietType) }
        val activeSuperfoodFoodIds = allSuperfoods.map { it.foodId }.toSet()
        val singleIngredients = dietAllowed.filter {
            isSingleIngredientFood(it) && (activeSuperfoodFoodIds.isEmpty() || it.id in activeSuperfoodFoodIds)
        }
        val allowedFoods = singleIngredients.ifEmpty { dietAllowed }
        val allowedSuperfoods = allSuperfoods.filter { profile.dietaryMode.allows(it.dietType) }

        val gaps = mutableListOf<Pair<Double, NutrientGap>>() // priorityScore to gap

        // 1. Saturated Fat / Cholesterol Warning (High priority when approaching/exceeding limit)
        val satFatPct = pct(intake.saturatedFatG, targets.saturatedFatMaxG)
        val cholPct = pct(intake.cholesterolMg, targets.cholesterolMaxMg)
        if (satFatPct >= 75 || cholPct >= 75) {
            val isOver = satFatPct >= 100 || cholPct >= 100
            val headline = when {
                satFatPct >= cholPct -> if (isOver) {
                    "Saturated Fat over limit (${satFatPct}%)"
                } else {
                    "Saturated Fat approaching limit (${satFatPct}%)"
                }
                else -> if (isOver) {
                    "Dietary Cholesterol over limit (${cholPct}%)"
                } else {
                    "Cholesterol approaching limit (${cholPct}%)"
                }
            }
            val explanation = "Skip deep-fried snacks and ultra-processed foods for the rest of the day; add leafy greens, lentils, flaxseeds, and soluble-fiber whole foods for heart health."
            val recs = pickRecommendations(
                foods = allowedFoods,
                superfoods = allowedSuperfoods,
                profile = profile,
                selector = { f ->
                    f.saturatedFatG <= 1.2 && f.cholesterolMg <= 5.0 &&
                        (f.fiberG >= 3.0 || "CHOLESTEROL_FRIENDLY" in f.tags || "SOLUBLE_FIBER" in f.tags)
                },
                scorer = { f -> f.fiberG * 3.0 + (if ("CHOLESTEROL_FRIENDLY" in f.tags) 10.0 else 0.0) - f.saturatedFatG * 5.0 },
                reasonBuilder = { f ->
                    when {
                        f.id.contains("vendhayam") || f.id.contains("flax") ->
                            "Rich in soluble fiber that binds cholesterol in the gut with near-zero saturated fat."
                        else -> "Heart-friendly whole food with ${f.fiberG.round1()}g fiber and only ${f.saturatedFatG.round1()}g sat fat."
                    }
                },
                boostLabelBuilder = { f -> "${f.fiberG.round1()}g fiber • ${f.saturatedFatG.round1()}g sat fat" }
            )
            val priority = (if (profile.hasGoal(HealthGoal.HIGH_CHOLESTEROL)) 130.0 else 95.0) + maxOf(satFatPct, cholPct) * 0.2
            gaps.add(
                priority to NutrientGap(
                    id = "gap_sat_fat",
                    nutrientName = "Saturated Fat & Cholesterol",
                    isLimitAlert = true,
                    currentValue = intake.saturatedFatG,
                    targetValue = targets.saturatedFatMaxG,
                    unit = "g sat fat",
                    percentAchieved = satFatPct,
                    headline = headline,
                    explanation = explanation,
                    severity = if (isOver) GapSeverity.HIGH else GapSeverity.WARNING,
                    recommendations = recs
                )
            )
        }

        // 2. Diabetes / Blood Sugar High-GI Warning
        if (profile.hasGoal(HealthGoal.DIABETES_CONTROL) && highGiLoggedCount >= 1) {
            val recs = pickRecommendations(
                foods = allowedFoods,
                superfoods = allowedSuperfoods,
                profile = profile,
                selector = { f -> f.glycemicIndex == GlycemicIndex.LOW && (f.fiberG >= 3.0 || f.proteinG >= 5.0) },
                scorer = { f -> f.fiberG * 2.5 + f.proteinG * 1.5 + (if ("LOW_GI" in f.tags) 8.0 else 0.0) },
                reasonBuilder = { f ->
                    "Low-GI whole food (${f.fiberG.round1()}g fiber) slows glucose release smoothly after meals."
                },
                boostLabelBuilder = { f -> "Low GI • ${f.fiberG.round1()}g fiber" }
            )
            gaps.add(
                122.0 to NutrientGap(
                    id = "gap_gi_load",
                    nutrientName = "Glycemic Balance",
                    isLimitAlert = true,
                    currentValue = intake.carbsG,
                    targetValue = targets.carbsG,
                    unit = "g carbs",
                    percentAchieved = pct(intake.carbsG, targets.carbsG),
                    headline = "High-GI meal detected — balance next meal",
                    explanation = "Pair remaining meals with Low-GI whole foods (Finger Millet, Fenugreek, Lentils, Soya, or Leafy Greens) to flatten post-meal sugar spikes.",
                    severity = GapSeverity.WARNING,
                    recommendations = recs
                )
            )
        }

        // 3. Protein Deficit
        val proteinPct = pct(intake.proteinG, targets.proteinG)
        val proteinMissing = (targets.proteinG - intake.proteinG).coerceAtLeast(0.0)
        if (proteinPct < 80) {
            val recs = pickRecommendations(
                foods = allowedFoods,
                superfoods = allowedSuperfoods,
                profile = profile,
                selector = { f -> f.proteinG >= 6.0 && isGoalSafe(f, profile) },
                scorer = { f -> f.proteinG * 3.0 + (if ("HIGH_PROTEIN" in f.tags) 8.0 else 0.0) },
                reasonBuilder = { f ->
                    when (profile.dietaryMode) {
                        DietaryMode.PURE_VEG -> "Plant-protein powerhouse delivering ${f.proteinG.round1()}g protein per ${f.servingLabel}."
                        DietaryMode.EGGETARIAN -> "Clean egg/plant protein boost (+${f.proteinG.round1()}g) to close your daily protein gap."
                        else -> "High-bioavailability protein (+${f.proteinG.round1()}g) to support lean muscle and fullness."
                    }
                },
                boostLabelBuilder = { f -> "+${f.proteinG.round1()}g Protein" }
            )
            val priority = (100 - proteinPct) + (if (profile.hasGoal(HealthGoal.MUSCLE_GAIN)) 35.0 else 15.0)
            gaps.add(
                priority to NutrientGap(
                    id = "gap_protein",
                    nutrientName = "Protein",
                    isLimitAlert = false,
                    currentValue = intake.proteinG,
                    targetValue = targets.proteinG,
                    unit = "g",
                    percentAchieved = proteinPct,
                    headline = "Low Protein — need +${proteinMissing.roundToInt()}g",
                    explanation = "Grain-heavy plates often fall short on protein. Add soya, lentils, chickpeas, curd, Greek yogurt, eggs, chicken, or fish to protect lean muscle.",
                    severity = if (proteinPct < 45) GapSeverity.HIGH else GapSeverity.MODERATE,
                    recommendations = recs
                )
            )
        }

        // 4. Iron Deficit
        val ironPct = pct(intake.ironMg, targets.ironMg)
        if (ironPct < 75) {
            val recs = pickRecommendations(
                foods = allowedFoods,
                superfoods = allowedSuperfoods,
                profile = profile,
                selector = { f -> (f.ironMg >= 2.0 || "IRON_RICH" in f.tags || "VITAMIN_C" in f.tags) && isGoalSafe(f, profile) },
                scorer = { f -> f.ironMg * 4.5 + (if ("IRON_RICH" in f.tags) 10.0 else 0.0) + (if (f.id.contains("amla") || f.id.contains("nellikai")) 7.0 else 0.0) },
                reasonBuilder = { f ->
                    if (f.id.contains("amla") || f.id.contains("nellikai")) {
                        "Natural Vitamin C boosts absorption of plant iron from keerai and lentils by up to 3x."
                    } else {
                        "Delivers ${f.ironMg.round1()}mg iron — pair with a squeeze of lemon or Nellikai (Amla) for optimal absorption."
                    }
                },
                boostLabelBuilder = { f ->
                    if (f.id.contains("amla") || f.id.contains("nellikai")) "Vit C Iron Booster"
                    else "+${f.ironMg.round1()}mg Iron"
                }
            )
            val priority = (100 - ironPct) + 12.0
            gaps.add(
                priority to NutrientGap(
                    id = "gap_iron",
                    nutrientName = "Iron",
                    isLimitAlert = false,
                    currentValue = intake.ironMg,
                    targetValue = targets.ironMg,
                    unit = "mg",
                    percentAchieved = ironPct,
                    headline = "Low Iron — ${ironPct}% of daily target",
                    explanation = "Beef liver, chicken liver, goat liver, oysters, soya, lentils, moringa leaves, spinach, and black sesame are top dietary iron sources. Pair plant iron with Vitamin C (lemon/guava/strawberries) and keep tea/coffee 45 mins away.",
                    severity = if (ironPct < 40) GapSeverity.HIGH else GapSeverity.MODERATE,
                    recommendations = recs
                )
            )
        }

        // 4B. Magnesium Deficit (High Importance: 300+ enzymes, sleep, insulin sensitivity, nerve calm)
        val magPct = pct(intake.magnesiumMg, targets.magnesiumMg)
        if (magPct < 78) {
            val recs = pickRecommendations(
                foods = allowedFoods,
                superfoods = allowedSuperfoods,
                profile = profile,
                selector = { f -> (f.magnesiumMg >= 40.0 || "MAGNESIUM_RICH" in f.tags) && isGoalSafe(f, profile) },
                scorer = { f -> f.magnesiumMg * 1.4 + (if ("MAGNESIUM_RICH" in f.tags) 10.0 else 0.0) },
                reasonBuilder = { f ->
                    "Delivers ${f.magnesiumMg.roundToInt()}mg Magnesium for deep sleep, calm nerves, muscle recovery & glucose control."
                },
                boostLabelBuilder = { f -> "+${f.magnesiumMg.roundToInt()}mg Magnesium" }
            )
            val bonus = if (profile.hasGoal(HealthGoal.DIABETES_CONTROL) || profile.hasGoal(HealthGoal.MUSCLE_GAIN)) 24.0 else 18.0
            gaps.add(
                (100 - magPct) + bonus to NutrientGap(
                    id = "gap_magnesium",
                    nutrientName = "Magnesium",
                    isLimitAlert = false,
                    currentValue = intake.magnesiumMg,
                    targetValue = targets.magnesiumMg,
                    unit = "mg",
                    percentAchieved = magPct,
                    headline = "Low Magnesium — ${magPct}% of ${targets.magnesiumMg.roundToInt()}mg goal",
                    explanation = "Magnesium powers 300+ enzyme reactions including deep sleep, muscle relaxation, heart rhythm, and insulin sensitivity. Add Pumpkin Seeds, Spinach, Dark Chocolate 85%, Black Sesame, or Whole Lentils.",
                    severity = if (magPct < 45) GapSeverity.HIGH else GapSeverity.MODERATE,
                    recommendations = recs
                )
            )
        }

        // 4C. Zinc Deficit (High Importance: Immunity, hormone balance, skin & muscle repair)
        val zincPct = pct(intake.zincMg, targets.zincMg)
        if (zincPct < 78) {
            val recs = pickRecommendations(
                foods = allowedFoods,
                superfoods = allowedSuperfoods,
                profile = profile,
                selector = { f -> (f.zincMg >= 1.2 || "ZINC_RICH" in f.tags) && isGoalSafe(f, profile) },
                scorer = { f -> f.zincMg * 16.0 + (if ("ZINC_RICH" in f.tags) 10.0 else 0.0) },
                reasonBuilder = { f ->
                    "Provides ${f.zincMg.round1()}mg bioavailable Zinc to strengthen immunity, hormones, skin, and tissue repair."
                },
                boostLabelBuilder = { f -> "+${f.zincMg.round1()}mg Zinc" }
            )
            val bonus = if (profile.hasGoal(HealthGoal.MUSCLE_GAIN) || profile.dietaryMode == DietaryMode.PURE_VEG) 22.0 else 16.0
            gaps.add(
                (100 - zincPct) + bonus to NutrientGap(
                    id = "gap_zinc",
                    nutrientName = "Zinc",
                    isLimitAlert = false,
                    currentValue = intake.zincMg,
                    targetValue = targets.zincMg,
                    unit = "mg",
                    percentAchieved = zincPct,
                    headline = "Low Zinc — ${zincPct}% of ${targets.zincMg.round1()}mg goal",
                    explanation = "Zinc is essential for strong immunity, hormone health, wound healing, and metabolism. Boost it with Oysters, Pumpkin Seeds, Beef/Goat/Chicken Liver, Soya, Whole Lentils, Eggs, or Sardines.",
                    severity = if (zincPct < 45) GapSeverity.HIGH else GapSeverity.MODERATE,
                    recommendations = recs
                )
            )
        }

        // 5. Fiber Deficit
        val fiberPct = pct(intake.fiberG, targets.fiberG)
        if (fiberPct < 75) {
            val recs = pickRecommendations(
                foods = allowedFoods,
                superfoods = allowedSuperfoods,
                profile = profile,
                selector = { f -> f.fiberG >= 3.5 && isGoalSafe(f, profile) },
                scorer = { f -> f.fiberG * 3.5 + (if (f.glycemicIndex == GlycemicIndex.LOW) 6.0 else 0.0) },
                reasonBuilder = { f ->
                    "Adds ${f.fiberG.round1()}g gut-friendly fiber that supports steady blood sugar and healthy cholesterol."
                },
                boostLabelBuilder = { f -> "+${f.fiberG.round1()}g Fiber" }
            )
            val bonus = if (profile.hasGoal(HealthGoal.DIABETES_CONTROL) || profile.hasGoal(HealthGoal.HIGH_CHOLESTEROL)) 20.0 else 6.0
            gaps.add(
                (100 - fiberPct) + bonus to NutrientGap(
                    id = "gap_fiber",
                    nutrientName = "Dietary Fiber",
                    isLimitAlert = false,
                    currentValue = intake.fiberG,
                    targetValue = targets.fiberG,
                    unit = "g",
                    percentAchieved = fiberPct,
                    headline = "Low Fiber — ${fiberPct}% of ${targets.fiberG.roundToInt()}g goal",
                    explanation = "Boost daily fiber effortlessly with soya, whole lentils, chickpeas, finger millet, flaxseeds, chia seeds, guava, and dark leafy greens.",
                    severity = if (fiberPct < 40) GapSeverity.HIGH else GapSeverity.MODERATE,
                    recommendations = recs
                )
            )
        }

        // 6. Vitamin B12 Deficit
        val b12Pct = pct(intake.vitaminB12Mcg, targets.vitaminB12Mcg)
        if (b12Pct < 70) {
            val recs = pickRecommendations(
                foods = allowedFoods,
                superfoods = allowedSuperfoods,
                profile = profile,
                selector = { f -> f.vitaminB12Mcg >= 0.4 && isGoalSafe(f, profile) },
                scorer = { f -> f.vitaminB12Mcg * 12.0 + (if ("B12_RICH" in f.tags) 10.0 else 0.0) },
                reasonBuilder = { f ->
                    when {
                        f.dietType == DietaryMode.SEAFOOD ->
                            "Natural bioavailable B12 + Omega-3 fatty acids in one serving."
                        else -> "Provides ${f.vitaminB12Mcg.round1()}mcg Vitamin B12 for nerve health and steady energy."
                    }
                },
                boostLabelBuilder = { f -> "+${f.vitaminB12Mcg.round1()}mcg B12" }
            )
            val bonus = if (profile.dietaryMode == DietaryMode.PURE_VEG || profile.regionPreference == RegionPreference.DIASPORA) 10.0 else 4.0
            gaps.add(
                (100 - b12Pct) + bonus to NutrientGap(
                    id = "gap_b12",
                    nutrientName = "Vitamin B12",
                    isLimitAlert = false,
                    currentValue = intake.vitaminB12Mcg,
                    targetValue = targets.vitaminB12Mcg,
                    unit = "mcg",
                    percentAchieved = b12Pct,
                    headline = "Low Vitamin B12 — ${b12Pct}% of target",
                    explanation = if (profile.dietaryMode == DietaryMode.PURE_VEG) {
                        "Plant diets are commonly low in B12. Include fortified milk, Greek yogurt, or plain curd daily."
                    } else {
                        "Include sardines, liver, eggs, fortified milk, curd, or Greek yogurt to comfortably meet daily B12 needs."
                    },
                    severity = if (b12Pct < 35) GapSeverity.HIGH else GapSeverity.MODERATE,
                    recommendations = recs
                )
            )
        }

        // 7. Vitamin D Deficit
        val vitDPct = pct(intake.vitaminDMcg, targets.vitaminDMcg)
        if (vitDPct < 65) {
            val recs = pickRecommendations(
                foods = allowedFoods,
                superfoods = allowedSuperfoods,
                profile = profile,
                selector = { f -> (f.vitaminDMcg >= 0.8 || "VITAMIN_D" in f.tags) && isGoalSafe(f, profile) },
                scorer = { f -> f.vitaminDMcg * 6.0 + (if ("VITAMIN_D" in f.tags) 8.0 else 0.0) },
                reasonBuilder = { f ->
                    if (f.dietType == DietaryMode.SEAFOOD) {
                        "One of the richest natural food sources of Vitamin D (${f.vitaminDMcg.round1()}mcg) + heart-healthy Omega-3."
                    } else {
                        "Delivers ${f.vitaminDMcg.round1()}mcg Vitamin D — ideal alongside 15 mins of morning sunlight."
                    }
                },
                boostLabelBuilder = { f -> "+${f.vitaminDMcg.round1()}mcg Vit D" }
            )
            val bonus = if (profile.regionPreference == RegionPreference.DIASPORA) 14.0 else 2.0
            gaps.add(
                (100 - vitDPct) + bonus to NutrientGap(
                    id = "gap_vit_d",
                    nutrientName = "Vitamin D",
                    isLimitAlert = false,
                    currentValue = intake.vitaminDMcg,
                    targetValue = targets.vitaminDMcg,
                    unit = "mcg",
                    percentAchieved = vitDPct,
                    headline = "Low Vitamin D — ${vitDPct}% of target",
                    explanation = "Boost Vitamin D through daily morning sunlight plus mackerel, sardines, salmon, whole eggs, or fortified milk.",
                    severity = if (vitDPct < 30) GapSeverity.HIGH else GapSeverity.MODERATE,
                    recommendations = recs
                )
            )
        }

        // 8. Calcium Deficit
        val calciumPct = pct(intake.calciumMg, targets.calciumMg)
        if (calciumPct < 70) {
            val recs = pickRecommendations(
                foods = allowedFoods,
                superfoods = allowedSuperfoods,
                profile = profile,
                selector = { f -> f.calciumMg >= 80.0 && isGoalSafe(f, profile) },
                scorer = { f -> f.calciumMg * 0.2 + (if ("CALCIUM_RICH" in f.tags) 10.0 else 0.0) },
                reasonBuilder = { f ->
                    "Delivers ${f.calciumMg.roundToInt()}mg bioavailable calcium for bone and metabolic strength."
                },
                boostLabelBuilder = { f -> "+${f.calciumMg.roundToInt()}mg Calcium" }
            )
            gaps.add(
                (100 - calciumPct) + 5.0 to NutrientGap(
                    id = "gap_calcium",
                    nutrientName = "Calcium",
                    isLimitAlert = false,
                    currentValue = intake.calciumMg,
                    targetValue = targets.calciumMg,
                    unit = "mg",
                    percentAchieved = calciumPct,
                    headline = "Low Calcium — ${calciumPct}% of target",
                    explanation = "Finger millet (Ragi), black sesame, moringa leaves, sardines, milk, yogurt, and chia seeds are top daily calcium boosters.",
                    severity = if (calciumPct < 35) GapSeverity.HIGH else GapSeverity.MODERATE,
                    recommendations = recs
                )
            )
        }

        // 9. Potassium Deficit (Heart rhythm, blood pressure & muscle electrolyte balance)
        val potassiumPct = pct(intake.potassiumMg, targets.potassiumMg)
        if (potassiumPct < 72) {
            val recs = pickRecommendations(
                foods = allowedFoods,
                superfoods = allowedSuperfoods,
                profile = profile,
                selector = { f -> (f.potassiumMg >= 250.0 || "POTASSIUM" in f.tags) && isGoalSafe(f, profile) },
                scorer = { f -> f.potassiumMg * 0.14 + (if ("POTASSIUM" in f.tags) 8.0 else 0.0) },
                reasonBuilder = { f ->
                    "Supplies ${f.potassiumMg.roundToInt()}mg Potassium to balance sodium, support blood pressure, and prevent muscle cramps."
                },
                boostLabelBuilder = { f -> "+${f.potassiumMg.roundToInt()}mg Potassium" }
            )
            gaps.add(
                (100 - potassiumPct) + 11.0 to NutrientGap(
                    id = "gap_potassium",
                    nutrientName = "Potassium",
                    isLimitAlert = false,
                    currentValue = intake.potassiumMg,
                    targetValue = targets.potassiumMg,
                    unit = "mg",
                    percentAchieved = potassiumPct,
                    headline = "Low Potassium — ${potassiumPct}% of ${targets.potassiumMg.roundToInt()}mg goal",
                    explanation = "Lentils, boiled potato, sweet potato, spinach, banana, guava, tomato, and avocado pack rich natural Potassium for steady blood pressure and energy.",
                    severity = if (potassiumPct < 40) GapSeverity.HIGH else GapSeverity.MODERATE,
                    recommendations = recs
                )
            )
        }

        // 10. Vitamin C Deficit (Immunity, collagen & 3x plant-iron absorption)
        val vitCPct = pct(intake.vitaminCMg, targets.vitaminCMg)
        if (vitCPct < 75) {
            val recs = pickRecommendations(
                foods = allowedFoods,
                superfoods = allowedSuperfoods,
                profile = profile,
                selector = { f -> (f.vitaminCMg >= 18.0 || "VITAMIN_C" in f.tags) && isGoalSafe(f, profile) },
                scorer = { f -> f.vitaminCMg * 0.65 + (if ("VITAMIN_C" in f.tags) 8.0 else 0.0) },
                reasonBuilder = { f ->
                    "Packs ${f.vitaminCMg.roundToInt()}mg fresh Vitamin C to strengthen immunity, skin collagen, and plant-iron absorption."
                },
                boostLabelBuilder = { f -> "+${f.vitaminCMg.roundToInt()}mg Vit C" }
            )
            gaps.add(
                (100 - vitCPct) + 9.0 to NutrientGap(
                    id = "gap_vit_c",
                    nutrientName = "Vitamin C",
                    isLimitAlert = false,
                    currentValue = intake.vitaminCMg,
                    targetValue = targets.vitaminCMg,
                    unit = "mg",
                    percentAchieved = vitCPct,
                    headline = "Low Vitamin C — ${vitCPct}% of ${targets.vitaminCMg.roundToInt()}mg goal",
                    explanation = "Your body needs fresh Vitamin C daily. Enjoy Amla (Nellikai), Guava, Strawberries, Papaya, Broccoli, Orange, or fresh Lemon juice.",
                    severity = if (vitCPct < 40) GapSeverity.HIGH else GapSeverity.MODERATE,
                    recommendations = recs
                )
            )
        }

        return gaps
            .sortedByDescending { it.first }
            .map { it.second }
            .take(8)
    }

    private fun isGoalSafe(food: FoodItem, profile: UserProfile): Boolean {
        if (profile.hasGoal(HealthGoal.DIABETES_CONTROL) && food.glycemicIndex == GlycemicIndex.HIGH) {
            return false
        }
        if (profile.hasGoal(HealthGoal.HIGH_CHOLESTEROL) && (food.saturatedFatG > 5.0 || food.cholesterolMg > 120.0)) {
            return false
        }
        return true
    }

    private fun pickRecommendations(
        foods: List<FoodItem>,
        superfoods: List<Superfood>,
        profile: UserProfile,
        selector: (FoodItem) -> Boolean,
        scorer: (FoodItem) -> Double,
        reasonBuilder: (FoodItem) -> String,
        boostLabelBuilder: (FoodItem) -> String
    ): List<GapRecommendation> {
        val superfoodByFoodId = superfoods.associateBy { it.foodId }
        val candidates = foods.filter(selector).ifEmpty {
            foods.filter { isGoalSafe(it, profile) }
        }
        return candidates
            .sortedByDescending { food ->
                val regionBonus = if (profile.regionPreference in food.regions) 9.0 else 0.0
                val superfoodBonus = if (food.isSuperfood || food.id in superfoodByFoodId) 3.5 else 0.0
                scorer(food) + regionBonus + superfoodBonus
            }
            .distinctBy { it.id }
            .take(6)
            .map { food ->
                val sf = superfoodByFoodId[food.id]
                GapRecommendation(
                    id = "rec_${food.id}",
                    foodId = food.id,
                    title = cleanSingleIngredientTitle(food, sf),
                    servingLabel = food.servingLabel,
                    reason = reasonBuilder(food),
                    nutrientBoostLabel = boostLabelBuilder(food),
                    imageAsset = sf?.imageAsset ?: food.imageAsset,
                    isSuperfood = food.isSuperfood || sf != null,
                    groceryCategory = sf?.groceryCategory ?: inferGroceryCategory(food),
                    abroadSwap = sf?.abroadTip ?: food.abroadSwap
                )
            }
    }

    private fun inferGroceryCategory(food: FoodItem): GroceryCategory = when {
        food.isSuperfood -> GroceryCategory.SPICES_SUPERFOODS
        food.category.contains("Keerai", ignoreCase = true) || food.category.contains("Veg", ignoreCase = true) ->
            GroceryCategory.FRESH_PRODUCE
        food.category.contains("Millet", ignoreCase = true) || food.category.contains("Rice", ignoreCase = true) ->
            GroceryCategory.GRAINS_MILLETS
        food.category.contains("Lentil", ignoreCase = true) || food.category.contains("Sundal", ignoreCase = true) || food.category.contains("Dal", ignoreCase = true) ->
            GroceryCategory.PULSES_LENTILS
        food.dietType != DietaryMode.PURE_VEG || food.category.contains("Protein", ignoreCase = true) || food.category.contains("Dairy", ignoreCase = true) ->
            GroceryCategory.PROTEINS
        else -> GroceryCategory.PANTRY_OILS
    }

    private val singleGroceryMap: Map<String, List<Pair<String, String>>> = mapOf(
        "sf_whole_eggs" to listOf("Egg" to "12 pcs"),
        "sf_murungai_keerai" to listOf("Drumstick Leaves" to "1 bunch"),
        "sf_spinach_kale" to listOf("Spinach" to "1 bunch"),
        "sf_lentils_chickpeas" to listOf("Lentils" to "500g", "Chickpeas" to "500g"),
        "sf_walnuts_almonds" to listOf("Almonds" to "250g", "Walnuts" to "250g"),
        "sf_manjal_milagu" to listOf("Turmeric" to "100g", "Black Pepper" to "100g"),
        "sf_chicken_liver" to listOf("Chicken Liver" to "250g"),
        "sf_goat_liver" to listOf("Goat Liver" to "250g"),
        "sf_beef_liver" to listOf("Beef Liver" to "250g"),
        "sf_soya" to listOf("Soybeans / Soya Chunks" to "500g"),
        "sf_strawberry" to listOf("Strawberries" to "250g"),
        "sf_jackfruit" to listOf("Jackfruit" to "500g"),
        "sf_wood_apple" to listOf("Wood Apple" to "2 pcs"),
        "sf_mathi_sardines" to listOf("Sardines" to "500g"),
        "sf_atlantic_salmon" to listOf("Salmon" to "300g"),
        "sf_pumpkin_seeds" to listOf("Pumpkin Seeds" to "250g"),
        "sf_fortified_milk" to listOf("Milk" to "1 L"),
        "sf_greek_yogurt" to listOf("Yogurt" to "500g"),
        "sf_cottage_cheese_tofu" to listOf("Paneer" to "200g"),
        "sf_paneer" to listOf("Paneer" to "200g"),
        "sf_avocado" to listOf("Avocado" to "2 pcs"),
        "sf_sweet_potato" to listOf("Sweet Potato" to "500g"),
        "sf_inji_ginger" to listOf("Ginger" to "100g"),
        "sf_karuveppilai" to listOf("Curry Leaves" to "1 bunch"),
        "sf_berries" to listOf("Blueberries" to "1 pack"),
        "sf_chia_seeds" to listOf("Chia Seeds" to "250g"),
        "sf_flaxseeds" to listOf("Flaxseeds" to "250g"),
        "sf_karuppu_ellu" to listOf("Black Sesame" to "200g"),
        "sf_nellikai" to listOf("Amla" to "250g"),
        "sf_kurakkan_ragi" to listOf("Ragi" to "500g"),
        "sf_kambu" to listOf("Pearl Millet" to "500g"),
        "sf_thinai" to listOf("Foxtail Millet" to "500g"),
        "sf_ulundhu" to listOf("Black Gram" to "500g"),
        "sf_kollu" to listOf("Horse Gram" to "500g"),
        "sf_dark_chocolate" to listOf("Dark Chocolate" to "1 bar"),
        "sf_olive_oil" to listOf("Olive Oil" to "500 ml"),
        "sf_kefir" to listOf("Kefir" to "500 ml"),
        "sf_karuppu_kavuni" to listOf("Black Rice" to "500g"),
        "sf_mappillai_samba" to listOf("Red Rice" to "1 kg"),
        "sf_vendhayam" to listOf("Fenugreek Seeds" to "100g"),
        "sf_vallarai" to listOf("Gotukola" to "1 bunch"),
        "sf_sundakkai" to listOf("Turkey Berry" to "200g"),
        "sf_pirandai" to listOf("Pirandai" to "1 bunch"),
        "sf_karunjeeragam" to listOf("Black Seed" to "100g"),
        "sf_mango" to listOf("Mango" to "2 pcs"),
        "sf_banana" to listOf("Banana" to "6 pcs"),
        "sf_pomegranate" to listOf("Pomegranate" to "2 pcs"),
        "sf_papaya" to listOf("Papaya" to "1 pc"),
        "sf_guava" to listOf("Guava" to "4 pcs"),
        "sf_apple" to listOf("Apple" to "4 pcs"),
        "sf_orange" to listOf("Orange" to "4 pcs"),
        "sf_watermelon" to listOf("Watermelon" to "1 pc"),
        "sf_grapes" to listOf("Grapes" to "500g"),
        "sf_pineapple" to listOf("Pineapple" to "1 pc"),
        "sf_dates" to listOf("Dates" to "250g"),
        "sf_coconut" to listOf("Coconut" to "1 pc"),
        "sf_lemon" to listOf("Lemon" to "6 pcs"),
        "sf_carrot" to listOf("Carrot" to "500g"),
        "sf_beetroot" to listOf("Beetroot" to "500g"),
        "sf_broccoli" to listOf("Broccoli" to "1 head"),
        "sf_tomato" to listOf("Tomato" to "500g"),
        "sf_drumstick" to listOf("Drumstick" to "1 bunch"),
        "sf_okra" to listOf("Okra" to "500g"),
        "sf_bitter_gourd" to listOf("Bitter Gourd" to "250g"),
        "sf_garlic" to listOf("Garlic" to "200g"),
        "sf_onion" to listOf("Onion" to "1 kg"),
        "sf_cauliflower" to listOf("Cauliflower" to "1 head"),
        "sf_cucumber" to listOf("Cucumber" to "3 pcs"),
        "sf_green_peas" to listOf("Green Peas" to "500g"),
        "sf_chicken" to listOf("Chicken" to "500g"),
        "sf_chicken_thigh" to listOf("Chicken Thighs" to "500g"),
        "sf_goat" to listOf("Goat Meat" to "500g"),
        "sf_beef" to listOf("Beef" to "500g"),
        "sf_pork" to listOf("Pork" to "500g"),
        "sf_lamb" to listOf("Lamb" to "500g"),
        "sf_oyster" to listOf("Oysters" to "6 pcs"),
        "sf_crab" to listOf("Crab" to "500g"),
        "sf_prawn" to listOf("Prawns" to "500g"),
        "sf_mackerel" to listOf("Mackerel" to "500g"),
        "sf_tuna" to listOf("Tuna" to "300g"),
        "sf_anchovies" to listOf("Anchovies" to "250g")
    )

    fun singleGroceryIngredients(foodId: String, fallbackName: String): List<Pair<String, String>> {
        singleGroceryMap[foodId]?.let { return it }
        val clean = fallbackName
            .substringBefore("(")
            .substringBefore("/")
            .substringBefore("&")
            .trim()
            .ifBlank { fallbackName.trim() }
        return listOf(clean to "1 pack")
    }

    private val abroadSwapLookup: Map<String, String> = mapOf(
        "murungai keerai" to "Baby Spinach, Kale, or Frozen Moringa",
        "moringa" to "Baby Spinach, Kale, or Moringa Powder",
        "vallarai" to "Watercress, Baby Arugula, or Spinach",
        "keerai" to "Spinach, Swiss Chard, or Kale",
        "mappillai samba" to "Organic Red Cargo Rice or Brown Basmati",
        "karuppu kavuni" to "Forbidden Black Rice",
        "kurakkan" to "Finger Millet Flour (Ragi)",
        "ragi" to "Finger Millet Flour",
        "kambu" to "Pearl Millet or Quinoa",
        "thinai" to "Foxtail Millet or Quinoa",
        "kollu" to "Horse Gram (Indian/Asian grocer) or Brown Lentils",
        "ulundhu" to "Split Urad Dal or Black Beluga Lentils",
        "karuppu ellu" to "Black Sesame Seeds (Asian aisle)",
        "vendhayam" to "Fenugreek Seeds (Spice aisle)",
        "nellikai" to "Frozen Amla, Kiwi, or Fresh Lemon / Orange",
        "karuveppilai" to "Fresh/Frozen Curry Leaves or Bay Leaf + Lime Zest",
        "mathi" to "Canned or Fresh Sardines / Atlantic Mackerel",
        "sundakkai" to "Green Peas or Baby Aubergine",
        "drumstick" to "Green Beans, Okra, or Zucchini"
    )

    fun findAbroadSwap(ingredientName: String): String? {
        val lower = ingredientName.lowercase()
        return abroadSwapLookup.entries.firstOrNull { lower.contains(it.key) }?.value
    }

    private fun pct(current: Double, target: Double): Int {
        if (target <= 0.0) return 0
        return ((current / target) * 100.0).roundToInt().coerceAtLeast(0)
    }

    private fun Double.round1(): Double = (this * 10.0).roundToInt() / 10.0
}
