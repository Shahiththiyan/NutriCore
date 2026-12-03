package com.nutricore.app.domain.model

data class NutritionTargets(
    val caloriesKcal: Int,
    val proteinG: Double,
    val carbsG: Double,
    val fiberG: Double,
    val fatG: Double,
    val saturatedFatMaxG: Double,
    val cholesterolMaxMg: Double,
    val ironMg: Double,
    val calciumMg: Double,
    val magnesiumMg: Double = 360.0,
    val zincMg: Double = 10.0,
    val potassiumMg: Double = 3000.0,
    val vitaminCMg: Double = 90.0,
    val vitaminB12Mcg: Double,
    val vitaminDMcg: Double,
    val carbToFiberMaxRatio: Double = 8.0,
    val dailyBmrKcal: Int = 0,
    val dailyTdeeKcal: Int = 0
)

enum class GlycemicIndex(val label: String) {
    LOW("Low GI"),
    MEDIUM("Medium GI"),
    HIGH("High GI")
}

enum class MealSlot(val label: String, val iconKey: String) {
    BREAKFAST("Breakfast", "breakfast"),
    LUNCH("Lunch", "lunch"),
    DINNER("Dinner", "dinner"),
    SNACK("Snacks", "snack")
}

data class FoodItem(
    val id: String,
    val name: String,
    val tamilName: String,
    val englishName: String,
    val category: String,
    val servingLabel: String,
    val servingGrams: Double,
    val caloriesPerServing: Double,
    val proteinG: Double,
    val carbsG: Double,
    val fiberG: Double,
    val fatG: Double,
    val saturatedFatG: Double,
    val cholesterolMg: Double,
    val ironMg: Double,
    val calciumMg: Double,
    val magnesiumMg: Double = 0.0,
    val zincMg: Double = 0.0,
    val potassiumMg: Double = 0.0,
    val vitaminCMg: Double = 0.0,
    val vitaminB12Mcg: Double,
    val vitaminDMcg: Double,
    val glycemicIndex: GlycemicIndex,
    val dietType: DietaryMode,
    val regions: Set<RegionPreference>,
    val tags: Set<String>,
    val mealSlots: Set<MealSlot>,
    val searchAliases: List<String>,
    val imageAsset: String,
    val isSuperfood: Boolean = false,
    val abroadSwap: String? = null,
    val isCustom: Boolean = false
) {
    val caloriesPer100g: Double
        get() = if (servingGrams > 0) (caloriesPerServing / servingGrams) * 100.0 else caloriesPerServing

    fun scaledNutrients(multiplier: Double): NutrientSnapshot = NutrientSnapshot(
        calories = caloriesPerServing * multiplier,
        proteinG = proteinG * multiplier,
        carbsG = carbsG * multiplier,
        fiberG = fiberG * multiplier,
        fatG = fatG * multiplier,
        saturatedFatG = saturatedFatG * multiplier,
        cholesterolMg = cholesterolMg * multiplier,
        ironMg = ironMg * multiplier,
        calciumMg = calciumMg * multiplier,
        magnesiumMg = magnesiumMg * multiplier,
        zincMg = zincMg * multiplier,
        potassiumMg = potassiumMg * multiplier,
        vitaminCMg = vitaminCMg * multiplier,
        vitaminB12Mcg = vitaminB12Mcg * multiplier,
        vitaminDMcg = vitaminDMcg * multiplier
    )
}

data class NutrientSnapshot(
    val calories: Double = 0.0,
    val proteinG: Double = 0.0,
    val carbsG: Double = 0.0,
    val fiberG: Double = 0.0,
    val fatG: Double = 0.0,
    val saturatedFatG: Double = 0.0,
    val cholesterolMg: Double = 0.0,
    val ironMg: Double = 0.0,
    val calciumMg: Double = 0.0,
    val magnesiumMg: Double = 0.0,
    val zincMg: Double = 0.0,
    val potassiumMg: Double = 0.0,
    val vitaminCMg: Double = 0.0,
    val vitaminB12Mcg: Double = 0.0,
    val vitaminDMcg: Double = 0.0
) {
    operator fun plus(other: NutrientSnapshot): NutrientSnapshot = NutrientSnapshot(
        calories = calories + other.calories,
        proteinG = proteinG + other.proteinG,
        carbsG = carbsG + other.carbsG,
        fiberG = fiberG + other.fiberG,
        fatG = fatG + other.fatG,
        saturatedFatG = saturatedFatG + other.saturatedFatG,
        cholesterolMg = cholesterolMg + other.cholesterolMg,
        ironMg = ironMg + other.ironMg,
        calciumMg = calciumMg + other.calciumMg,
        magnesiumMg = magnesiumMg + other.magnesiumMg,
        zincMg = zincMg + other.zincMg,
        potassiumMg = potassiumMg + other.potassiumMg,
        vitaminCMg = vitaminCMg + other.vitaminCMg,
        vitaminB12Mcg = vitaminB12Mcg + other.vitaminB12Mcg,
        vitaminDMcg = vitaminDMcg + other.vitaminDMcg
    )

    fun divideBy(divisor: Double): NutrientSnapshot {
        if (divisor <= 0.0) return NutrientSnapshot()
        return NutrientSnapshot(
            calories = calories / divisor,
            proteinG = proteinG / divisor,
            carbsG = carbsG / divisor,
            fiberG = fiberG / divisor,
            fatG = fatG / divisor,
            saturatedFatG = saturatedFatG / divisor,
            cholesterolMg = cholesterolMg / divisor,
            ironMg = ironMg / divisor,
            calciumMg = calciumMg / divisor,
            magnesiumMg = magnesiumMg / divisor,
            zincMg = zincMg / divisor,
            potassiumMg = potassiumMg / divisor,
            vitaminCMg = vitaminCMg / divisor,
            vitaminB12Mcg = vitaminB12Mcg / divisor,
            vitaminDMcg = vitaminDMcg / divisor
        )
    }
}
