package com.nutricore.app.data.backup

import com.nutricore.app.data.local.entity.FoodEntity
import com.nutricore.app.data.local.entity.GroceryItemEntity
import com.nutricore.app.data.local.entity.MealLogEntity
import com.nutricore.app.data.local.entity.WaterLogEntity
import com.nutricore.app.data.seed.FoodSeedDto
import com.nutricore.app.data.seed.seedJson
import com.nutricore.app.domain.model.ActivityLevel
import com.nutricore.app.domain.model.DietaryMode
import com.nutricore.app.domain.model.HealthGoal
import com.nutricore.app.domain.model.RegionPreference
import com.nutricore.app.domain.model.Sex
import com.nutricore.app.domain.model.ThemeMode
import com.nutricore.app.domain.model.UserProfile
import kotlinx.serialization.Serializable

@Serializable
data class NutriCoreBackup(
    val version: Int = 1,
    val exportedAtEpochMs: Long = System.currentTimeMillis(),
    val profile: BackupProfileDto,
    val mealLogs: List<BackupMealLogDto> = emptyList(),
    val waterLogs: List<BackupWaterLogDto> = emptyList(),
    val customFoods: List<FoodSeedDto> = emptyList(),
    val groceries: List<BackupGroceryDto> = emptyList()
)

@Serializable
data class BackupProfileDto(
    val name: String = "Friend",
    val age: Int = 32,
    val sex: String = Sex.FEMALE.name,
    val heightCm: Float = 165f,
    val weightKg: Float = 66f,
    val activityLevel: String = ActivityLevel.LIGHTLY_ACTIVE.name,
    val primaryGoal: String = HealthGoal.DAILY_BALANCED.name,
    val selectedGoals: List<String> = listOf(HealthGoal.DAILY_BALANCED.name),
    val dietaryMode: String = DietaryMode.PURE_VEG.name,
    val regionPreference: String = RegionPreference.INDIAN_TAMIL.name,
    val onboardingCompleted: Boolean = true,
    val themeMode: String = ThemeMode.LIGHT.name,
    val abroadSubstitutionsEnabled: Boolean = false
) {
    fun toDomain(): UserProfile {
        val primary = runCatching { HealthGoal.valueOf(primaryGoal) }.getOrDefault(HealthGoal.DAILY_BALANCED)
        val goals = selectedGoals.mapNotNull { runCatching { HealthGoal.valueOf(it) }.getOrNull() }.toSet() + primary
        return UserProfile(
            name = name.ifBlank { "Friend" },
            age = age.coerceIn(14, 95),
            sex = runCatching { Sex.valueOf(sex) }.getOrDefault(Sex.FEMALE),
            heightCm = heightCm.coerceIn(120f, 225f),
            weightKg = weightKg.coerceIn(32f, 200f),
            activityLevel = runCatching { ActivityLevel.valueOf(activityLevel) }.getOrDefault(ActivityLevel.LIGHTLY_ACTIVE),
            primaryGoal = primary,
            selectedGoals = goals,
            dietaryMode = runCatching { DietaryMode.valueOf(dietaryMode) }.getOrDefault(DietaryMode.PURE_VEG),
            regionPreference = runCatching { RegionPreference.valueOf(regionPreference) }.getOrDefault(RegionPreference.INDIAN_TAMIL),
            onboardingCompleted = onboardingCompleted,
            themeMode = runCatching { ThemeMode.valueOf(themeMode) }.getOrDefault(ThemeMode.LIGHT),
            abroadSubstitutionsEnabled = abroadSubstitutionsEnabled
        )
    }

    companion object {
        fun fromDomain(profile: UserProfile): BackupProfileDto = BackupProfileDto(
            name = profile.name,
            age = profile.age,
            sex = profile.sex.name,
            heightCm = profile.heightCm,
            weightKg = profile.weightKg,
            activityLevel = profile.activityLevel.name,
            primaryGoal = profile.primaryGoal.name,
            selectedGoals = profile.selectedGoals.map { it.name },
            dietaryMode = profile.dietaryMode.name,
            regionPreference = profile.regionPreference.name,
            onboardingCompleted = profile.onboardingCompleted,
            themeMode = profile.themeMode.name,
            abroadSubstitutionsEnabled = profile.abroadSubstitutionsEnabled
        )
    }
}

@Serializable
data class BackupMealLogDto(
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
    fun toEntity(): MealLogEntity = MealLogEntity(
        dateIso = dateIso,
        mealSlot = mealSlot,
        foodId = foodId,
        displayName = displayName,
        servingLabel = servingLabel,
        quantityMultiplier = quantityMultiplier,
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
        vitaminDMcg = vitaminDMcg,
        glycemicIndex = glycemicIndex,
        imageAsset = imageAsset,
        loggedAtEpochMs = loggedAtEpochMs
    )

    companion object {
        fun fromEntity(e: MealLogEntity): BackupMealLogDto = BackupMealLogDto(
            dateIso = e.dateIso,
            mealSlot = e.mealSlot,
            foodId = e.foodId,
            displayName = e.displayName,
            servingLabel = e.servingLabel,
            quantityMultiplier = e.quantityMultiplier,
            calories = e.calories,
            proteinG = e.proteinG,
            carbsG = e.carbsG,
            fiberG = e.fiberG,
            fatG = e.fatG,
            saturatedFatG = e.saturatedFatG,
            cholesterolMg = e.cholesterolMg,
            ironMg = e.ironMg,
            calciumMg = e.calciumMg,
            magnesiumMg = e.magnesiumMg,
            zincMg = e.zincMg,
            potassiumMg = e.potassiumMg,
            vitaminCMg = e.vitaminCMg,
            vitaminB12Mcg = e.vitaminB12Mcg,
            vitaminDMcg = e.vitaminDMcg,
            glycemicIndex = e.glycemicIndex,
            imageAsset = e.imageAsset,
            loggedAtEpochMs = e.loggedAtEpochMs
        )
    }
}

@Serializable
data class BackupWaterLogDto(
    val dateIso: String,
    val glasses: Int
) {
    fun toEntity(): WaterLogEntity = WaterLogEntity(dateIso = dateIso, glasses = glasses.coerceIn(0, 20))
}

@Serializable
data class BackupGroceryDto(
    val name: String,
    val quantityLabel: String,
    val category: String,
    val abroadSwap: String? = null,
    val isChecked: Boolean = false,
    val sourceTag: String = "Gap Finder"
) {
    fun toEntity(): GroceryItemEntity = GroceryItemEntity(
        name = name,
        quantityLabel = quantityLabel,
        category = category,
        abroadSwap = abroadSwap,
        isChecked = isChecked,
        sourceTag = sourceTag
    )

    companion object {
        fun fromEntity(e: GroceryItemEntity): BackupGroceryDto = BackupGroceryDto(
            name = e.name,
            quantityLabel = e.quantityLabel,
            category = e.category,
            abroadSwap = e.abroadSwap,
            isChecked = e.isChecked,
            sourceTag = e.sourceTag
        )
    }
}

fun FoodEntity.toBackupDto(): FoodSeedDto = FoodSeedDto(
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
    glycemicIndex = glycemicIndex,
    dietType = dietType,
    regions = regionsCsv.split(",").map { it.trim() }.filter { it.isNotEmpty() },
    tags = tagsCsv.split(",").map { it.trim() }.filter { it.isNotEmpty() },
    mealSlots = mealSlotsCsv.split(",").map { it.trim() }.filter { it.isNotEmpty() },
    searchAliases = runCatching { seedJson.decodeFromString<List<String>>(searchAliasesJson) }.getOrDefault(emptyList()),
    imageAsset = imageAsset,
    isSuperfood = isSuperfood,
    abroadSwap = abroadSwap,
    isCustom = true
)
