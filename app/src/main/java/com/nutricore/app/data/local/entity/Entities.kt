package com.nutricore.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.nutricore.app.data.seed.seedJson
import com.nutricore.app.domain.model.DietaryMode
import com.nutricore.app.domain.model.FoodItem
import com.nutricore.app.domain.model.GlycemicIndex
import com.nutricore.app.domain.model.GroceryCategory
import com.nutricore.app.domain.model.GroceryItem
import com.nutricore.app.domain.model.HealthGoal
import com.nutricore.app.domain.model.MealLogEntry
import com.nutricore.app.domain.model.MealSlot
import com.nutricore.app.domain.model.NutrientSnapshot
import com.nutricore.app.domain.model.RegionPreference
import com.nutricore.app.domain.model.Superfood
import kotlinx.serialization.encodeToString

@Entity(tableName = "foods")
data class FoodEntity(
    @PrimaryKey val id: String,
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
    val glycemicIndex: String,
    val dietType: String,
    val regionsCsv: String,
    val tagsCsv: String,
    val mealSlotsCsv: String,
    val searchAliasesJson: String,
    val imageAsset: String,
    val isSuperfood: Boolean,
    val abroadSwap: String?,
    val isCustom: Boolean = false
) {
    fun toDomain(): FoodItem = FoodItem(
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
        glycemicIndex = runCatching { GlycemicIndex.valueOf(glycemicIndex) }.getOrDefault(GlycemicIndex.LOW),
        dietType = runCatching { DietaryMode.valueOf(dietType) }.getOrDefault(DietaryMode.PURE_VEG),
        regions = regionsCsv.split(",").mapNotNull { runCatching { RegionPreference.valueOf(it.trim()) }.getOrNull() }.toSet(),
        tags = tagsCsv.split(",").map { it.trim() }.filter { it.isNotEmpty() }.toSet(),
        mealSlots = mealSlotsCsv.split(",").mapNotNull { runCatching { MealSlot.valueOf(it.trim()) }.getOrNull() }.toSet(),
        searchAliases = runCatching { seedJson.decodeFromString<List<String>>(searchAliasesJson) }.getOrDefault(emptyList()),
        imageAsset = imageAsset,
        isSuperfood = isSuperfood,
        abroadSwap = abroadSwap,
        isCustom = isCustom
    )

    companion object {
        fun fromDomain(food: FoodItem): FoodEntity = FoodEntity(
            id = food.id,
            name = food.name,
            tamilName = food.tamilName,
            englishName = food.englishName,
            category = food.category,
            servingLabel = food.servingLabel,
            servingGrams = food.servingGrams,
            caloriesPerServing = food.caloriesPerServing,
            proteinG = food.proteinG,
            carbsG = food.carbsG,
            fiberG = food.fiberG,
            fatG = food.fatG,
            saturatedFatG = food.saturatedFatG,
            cholesterolMg = food.cholesterolMg,
            ironMg = food.ironMg,
            calciumMg = food.calciumMg,
            magnesiumMg = food.magnesiumMg,
            zincMg = food.zincMg,
            potassiumMg = food.potassiumMg,
            vitaminCMg = food.vitaminCMg,
            vitaminB12Mcg = food.vitaminB12Mcg,
            vitaminDMcg = food.vitaminDMcg,
            glycemicIndex = food.glycemicIndex.name,
            dietType = food.dietType.name,
            regionsCsv = food.regions.joinToString(",") { it.name },
            tagsCsv = food.tags.joinToString(","),
            mealSlotsCsv = food.mealSlots.joinToString(",") { it.name },
            searchAliasesJson = seedJson.encodeToString(food.searchAliases),
            imageAsset = food.imageAsset,
            isSuperfood = food.isSuperfood,
            abroadSwap = food.abroadSwap,
            isCustom = food.isCustom
        )
    }
}

@Entity(tableName = "superfoods")
data class SuperfoodEntity(
    @PrimaryKey val id: String,
    val foodId: String,
    val name: String,
    val tamilName: String,
    val englishName: String,
    val tagline: String,
    val servingLabel: String,
    val keyNutrientsJson: String,
    val goalTagsCsv: String,
    val dietType: String,
    val regionsCsv: String,
    val howToUseTamil: String,
    val abroadTip: String,
    val groceryCategory: String,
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
) {
    fun toDomain(): Superfood = Superfood(
        id = id,
        foodId = foodId,
        name = name,
        tamilName = tamilName,
        englishName = englishName,
        tagline = tagline,
        servingLabel = servingLabel,
        keyNutrients = runCatching { seedJson.decodeFromString<List<String>>(keyNutrientsJson) }.getOrDefault(emptyList()),
        goalTags = goalTagsCsv.split(",").mapNotNull { runCatching { HealthGoal.valueOf(it.trim()) }.getOrNull() }.toSet(),
        dietType = runCatching { DietaryMode.valueOf(dietType) }.getOrDefault(DietaryMode.PURE_VEG),
        regions = regionsCsv.split(",").mapNotNull { runCatching { RegionPreference.valueOf(it.trim()) }.getOrNull() }.toSet(),
        howToUseTamil = howToUseTamil,
        abroadTip = abroadTip,
        groceryCategory = runCatching { GroceryCategory.valueOf(groceryCategory) }.getOrDefault(GroceryCategory.SPICES_SUPERFOODS),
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

@Entity(tableName = "meal_logs")
data class MealLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val dateIso: String,
    val mealSlot: String,
    val foodId: String,
    val displayName: String,
    val servingLabel: String,
    val quantityMultiplier: Double,
    val calories: Double,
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
    val glycemicIndex: String,
    val imageAsset: String,
    val loggedAtEpochMs: Long
) {
    fun toDomain(): MealLogEntry = MealLogEntry(
        id = id,
        dateIso = dateIso,
        mealSlot = runCatching { MealSlot.valueOf(mealSlot) }.getOrDefault(MealSlot.LUNCH),
        foodId = foodId,
        displayName = displayName,
        servingLabel = servingLabel,
        quantityMultiplier = quantityMultiplier,
        nutrients = NutrientSnapshot(
            calories = calories,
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
            vitaminDMcg = vitaminDMcg
        ),
        glycemicIndex = runCatching { GlycemicIndex.valueOf(glycemicIndex) }.getOrDefault(GlycemicIndex.LOW),
        imageAsset = imageAsset,
        loggedAtEpochMs = loggedAtEpochMs
    )

    companion object {
        fun fromDomain(entry: MealLogEntry): MealLogEntity = MealLogEntity(
            id = entry.id,
            dateIso = entry.dateIso,
            mealSlot = entry.mealSlot.name,
            foodId = entry.foodId,
            displayName = entry.displayName,
            servingLabel = entry.servingLabel,
            quantityMultiplier = entry.quantityMultiplier,
            calories = entry.nutrients.calories,
            proteinG = entry.nutrients.proteinG,
            carbsG = entry.nutrients.carbsG,
            fiberG = entry.nutrients.fiberG,
            fatG = entry.nutrients.fatG,
            saturatedFatG = entry.nutrients.saturatedFatG,
            cholesterolMg = entry.nutrients.cholesterolMg,
            ironMg = entry.nutrients.ironMg,
            calciumMg = entry.nutrients.calciumMg,
            magnesiumMg = entry.nutrients.magnesiumMg,
            zincMg = entry.nutrients.zincMg,
            potassiumMg = entry.nutrients.potassiumMg,
            vitaminCMg = entry.nutrients.vitaminCMg,
            vitaminB12Mcg = entry.nutrients.vitaminB12Mcg,
            vitaminDMcg = entry.nutrients.vitaminDMcg,
            glycemicIndex = entry.glycemicIndex.name,
            imageAsset = entry.imageAsset,
            loggedAtEpochMs = entry.loggedAtEpochMs
        )
    }
}

@Entity(tableName = "water_logs")
data class WaterLogEntity(
    @PrimaryKey val dateIso: String,
    val glasses: Int
)

@Entity(tableName = "grocery_items")
data class GroceryItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val quantityLabel: String,
    val category: String,
    val abroadSwap: String?,
    val isChecked: Boolean,
    val sourceTag: String
) {
    fun toDomain(): GroceryItem = GroceryItem(
        id = id,
        name = name,
        quantityLabel = quantityLabel,
        category = runCatching { GroceryCategory.valueOf(category) }.getOrDefault(GroceryCategory.PANTRY_OILS),
        abroadSwap = abroadSwap,
        isChecked = isChecked,
        sourceTag = sourceTag
    )

    companion object {
        fun fromDomain(item: GroceryItem): GroceryItemEntity = GroceryItemEntity(
            id = item.id,
            name = item.name,
            quantityLabel = item.quantityLabel,
            category = item.category.name,
            abroadSwap = item.abroadSwap,
            isChecked = item.isChecked,
            sourceTag = item.sourceTag
        )
    }
}
