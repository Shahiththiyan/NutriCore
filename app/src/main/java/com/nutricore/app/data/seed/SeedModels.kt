package com.nutricore.app.data.seed

import com.nutricore.app.data.local.entity.FoodEntity
import com.nutricore.app.data.local.entity.SuperfoodEntity
import com.nutricore.app.domain.model.DietaryMode
import com.nutricore.app.domain.model.GlycemicIndex
import com.nutricore.app.domain.model.GroceryCategory
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

val seedJson = Json {
    ignoreUnknownKeys = true
    isLenient = true
    coerceInputValues = true
    prettyPrint = true
}

@Serializable
data class FoodSeedDto(
    val id: String,
    val name: String,
    @SerialName("tamil_name") val tamilName: String,
    @SerialName("english_name") val englishName: String,
    val category: String,
    @SerialName("serving_label") val servingLabel: String,
    @SerialName("serving_grams") val servingGrams: Double,
    @SerialName("calories_per_serving") val caloriesPerServing: Double,
    @SerialName("protein_g") val proteinG: Double,
    @SerialName("carbs_g") val carbsG: Double,
    @SerialName("fiber_g") val fiberG: Double,
    @SerialName("fat_g") val fatG: Double,
    @SerialName("saturated_fat_g") val saturatedFatG: Double,
    @SerialName("cholesterol_mg") val cholesterolMg: Double,
    @SerialName("iron_mg") val ironMg: Double,
    @SerialName("calcium_mg") val calciumMg: Double,
    @SerialName("magnesium_mg") val magnesiumMg: Double = 0.0,
    @SerialName("zinc_mg") val zincMg: Double = 0.0,
    @SerialName("potassium_mg") val potassiumMg: Double = 0.0,
    @SerialName("vitamin_c_mg") val vitaminCMg: Double = 0.0,
    @SerialName("vitamin_b12_mcg") val vitaminB12Mcg: Double,
    @SerialName("vitamin_d_mcg") val vitaminDMcg: Double,
    @SerialName("glycemic_index") val glycemicIndex: String,
    @SerialName("diet_type") val dietType: String,
    val regions: List<String>,
    val tags: List<String>,
    @SerialName("meal_slots") val mealSlots: List<String>,
    @SerialName("search_aliases") val searchAliases: List<String>,
    @SerialName("image_asset") val imageAsset: String,
    @SerialName("is_superfood") val isSuperfood: Boolean = false,
    @SerialName("abroad_swap") val abroadSwap: String? = null,
    @SerialName("is_custom") val isCustom: Boolean = false
) {
    fun toEntity(): FoodEntity = FoodEntity(
        id = id,
        name = name,
        tamilName = tamilName,
        englishName = englishName,
        category = category,
        servingLabel = servingLabel,
        servingGrams = servingGrams,
        caloriesPerServing = caloriesPerServing,
        proteinG = proteinG,
        carbsG = carbsG,
        fiberG = fiberG,
        fatG = fatG,
        saturatedFatG = saturatedFatG,
        cholesterolMg = cholesterolMg,
        ironMg = ironMg,
        calciumMg = calciumMg,
        magnesiumMg = magnesiumMg,
        zincMg = zincMg,
        potassiumMg = potassiumMg,
        vitaminCMg = vitaminCMg,
        vitaminB12Mcg = vitaminB12Mcg,
        vitaminDMcg = vitaminDMcg,
        glycemicIndex = runCatching { GlycemicIndex.valueOf(glycemicIndex) }.getOrDefault(GlycemicIndex.LOW).name,
        dietType = runCatching { DietaryMode.valueOf(dietType) }.getOrDefault(DietaryMode.PURE_VEG).name,
        regionsCsv = regions.joinToString(","),
        tagsCsv = tags.joinToString(","),
        mealSlotsCsv = mealSlots.joinToString(","),
        searchAliasesJson = seedJson.encodeToString(searchAliases),
        imageAsset = imageAsset,
        isSuperfood = isSuperfood,
        abroadSwap = abroadSwap,
        isCustom = isCustom
    )
}

@Serializable
data class SuperfoodSeedDto(
    val id: String,
    @SerialName("food_id") val foodId: String,
    val name: String,
    @SerialName("tamil_name") val tamilName: String,
    @SerialName("english_name") val englishName: String,
    val tagline: String,
    @SerialName("serving_label") val servingLabel: String,
    @SerialName("key_nutrients") val keyNutrients: List<String>,
    @SerialName("goal_tags") val goalTags: List<String>,
    @SerialName("diet_type") val dietType: String,
    val regions: List<String>,
    @SerialName("how_to_use_tamil") val howToUseTamil: String,
    @SerialName("abroad_tip") val abroadTip: String,
    @SerialName("grocery_category") val groceryCategory: String,
    @SerialName("image_asset") val imageAsset: String,
    val calories: Double,
    @SerialName("protein_g") val proteinG: Double,
    @SerialName("fiber_g") val fiberG: Double,
    @SerialName("iron_mg") val ironMg: Double,
    @SerialName("calcium_mg") val calciumMg: Double,
    @SerialName("magnesium_mg") val magnesiumMg: Double = 0.0,
    @SerialName("zinc_mg") val zincMg: Double = 0.0,
    @SerialName("potassium_mg") val potassiumMg: Double = 0.0,
    @SerialName("vitamin_c_mg") val vitaminCMg: Double = 0.0,
    @SerialName("vitamin_b12_mcg") val vitaminB12Mcg: Double,
    @SerialName("vitamin_d_mcg") val vitaminDMcg: Double,
    @SerialName("saturated_fat_g") val saturatedFatG: Double
) {
    fun toEntity(): SuperfoodEntity = SuperfoodEntity(
        id = id,
        foodId = foodId,
        name = name,
        tamilName = tamilName,
        englishName = englishName,
        tagline = tagline,
        servingLabel = servingLabel,
        keyNutrientsJson = seedJson.encodeToString(keyNutrients),
        goalTagsCsv = goalTags.joinToString(","),
        dietType = runCatching { DietaryMode.valueOf(dietType) }.getOrDefault(DietaryMode.PURE_VEG).name,
        regionsCsv = regions.joinToString(","),
        howToUseTamil = howToUseTamil,
        abroadTip = abroadTip,
        groceryCategory = runCatching { GroceryCategory.valueOf(groceryCategory) }.getOrDefault(GroceryCategory.SPICES_SUPERFOODS).name,
        imageAsset = imageAsset,
        calories = calories,
        proteinG = proteinG,
        fiberG = fiberG,
        ironMg = ironMg,
        calciumMg = calciumMg,
        magnesiumMg = magnesiumMg,
        zincMg = zincMg,
        potassiumMg = potassiumMg,
        vitaminCMg = vitaminCMg,
        vitaminB12Mcg = vitaminB12Mcg,
        vitaminDMcg = vitaminDMcg,
        saturatedFatG = saturatedFatG
    )
}
