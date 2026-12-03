package com.nutricore.app.domain.model

data class Superfood(
    val id: String,
    val foodId: String,
    val name: String,
    val tamilName: String,
    val englishName: String,
    val tagline: String,
    val servingLabel: String,
    val keyNutrients: List<String>,
    val goalTags: Set<HealthGoal>,
    val dietType: DietaryMode,
    val regions: Set<RegionPreference>,
    val howToUseTamil: String,
    val abroadTip: String,
    val groceryCategory: GroceryCategory,
    val imageAsset: String,
    val calories: Double,
    val proteinG: Double,
    val fiberG: Double,
    val ironMg: Double,
    val calciumMg: Double,
    val magnesiumMg: Double = 0.0,
    val zincMg: Double = 0.0,
    val potassiumMg: Double = 0.0,
    val vitaminCMg: Double = 0.0,
    val vitaminB12Mcg: Double,
    val vitaminDMcg: Double,
    val saturatedFatG: Double
)

data class MealLogEntry(
    val id: Long = 0,
    val dateIso: String,
    val mealSlot: MealSlot,
    val foodId: String,
    val displayName: String,
    val servingLabel: String,
    val quantityMultiplier: Double,
    val nutrients: NutrientSnapshot,
    val glycemicIndex: GlycemicIndex,
    val imageAsset: String,
    val loggedAtEpochMs: Long = System.currentTimeMillis()
)

data class DayHistorySummary(
    val dateIso: String,
    val nutrients: NutrientSnapshot,
    val mealCount: Int,
    val waterGlasses: Int
)

data class WeeklyAverageSummary(
    val daysLogged: Int,
    val dailyAverage: NutrientSnapshot,
    val avgWaterGlasses: Double,
    val days: List<DayHistorySummary>
)

enum class GapSeverity { HIGH, MODERATE, WARNING }

data class NutrientGap(
    val id: String,
    val nutrientName: String,
    val isLimitAlert: Boolean,
    val currentValue: Double,
    val targetValue: Double,
    val unit: String,
    val percentAchieved: Int,
    val headline: String,
    val explanation: String,
    val severity: GapSeverity,
    val recommendations: List<GapRecommendation>
)

data class GapRecommendation(
    val id: String,
    val foodId: String,
    val title: String,
    val servingLabel: String,
    val reason: String,
    val nutrientBoostLabel: String,
    val imageAsset: String,
    val isSuperfood: Boolean,
    val groceryCategory: GroceryCategory,
    val abroadSwap: String? = null
)

enum class GroceryCategory(val label: String, val sortOrder: Int) {
    FRESH_PRODUCE("Fresh Produce & Greens (Keerai)", 0),
    GRAINS_MILLETS("Grains & Millets", 1),
    PULSES_LENTILS("Pulses & Lentils", 2),
    PROTEINS("Proteins (Veg/Egg/Fish/Meat)", 3),
    SPICES_SUPERFOODS("Spices & Superfoods", 4),
    PANTRY_OILS("Pantry & Oils", 5)
}

data class GroceryItem(
    val id: Long = 0,
    val name: String,
    val quantityLabel: String,
    val category: GroceryCategory,
    val abroadSwap: String? = null,
    val isChecked: Boolean = false,
    val sourceTag: String = "Gap Finder"
)
