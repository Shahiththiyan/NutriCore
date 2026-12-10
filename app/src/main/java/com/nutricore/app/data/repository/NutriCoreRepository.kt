package com.nutricore.app.data.repository

import android.content.Context
import com.nutricore.app.data.backup.BackupGroceryDto
import com.nutricore.app.data.backup.BackupMealLogDto
import com.nutricore.app.data.backup.BackupProfileDto
import com.nutricore.app.data.backup.BackupWaterLogDto
import com.nutricore.app.data.backup.NutriCoreBackup
import com.nutricore.app.data.backup.toBackupDto
import com.nutricore.app.data.local.NutriCoreDatabase
import com.nutricore.app.data.local.UserPreferencesStore
import com.nutricore.app.data.local.entity.FoodEntity
import com.nutricore.app.data.local.entity.GroceryItemEntity
import com.nutricore.app.data.local.entity.MealLogEntity
import com.nutricore.app.data.local.entity.WaterLogEntity
import com.nutricore.app.data.seed.FoodSeedDto
import com.nutricore.app.data.seed.SuperfoodSeedDto
import com.nutricore.app.data.seed.seedJson
import com.nutricore.app.domain.engine.NutrientGapEngine
import com.nutricore.app.domain.model.DietaryMode
import com.nutricore.app.domain.model.FoodItem
import com.nutricore.app.domain.model.GlycemicIndex
import com.nutricore.app.domain.model.GroceryCategory
import com.nutricore.app.domain.model.GroceryItem
import com.nutricore.app.domain.model.MealLogEntry
import com.nutricore.app.domain.model.MealSlot
import com.nutricore.app.domain.model.RegionPreference
import com.nutricore.app.domain.model.Superfood
import com.nutricore.app.domain.model.ThemeMode
import com.nutricore.app.domain.model.UserProfile
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.serialization.encodeToString
import java.time.LocalDate

class NutriCoreRepository(
    private val context: Context,
    private val db: NutriCoreDatabase,
    private val prefs: UserPreferencesStore
) {
    private val seedMutex = Mutex()
    @Volatile
    private var seeded = false

    val profileFlow: Flow<UserProfile> = prefs.profileFlow

    val allFoodsFlow: Flow<List<FoodItem>> = db.foodDao().observeAll().map { list ->
        list.map { it.toDomain() }
    }

    val allSuperfoodsFlow: Flow<List<Superfood>> = db.superfoodDao().observeAll().map { list ->
        list.map { it.toDomain() }
    }

    val groceryItemsFlow: Flow<List<GroceryItem>> = db.groceryDao().observeAll().map { list ->
        list.map { it.toDomain() }
    }

    fun observeMealLogs(dateIso: String): Flow<List<MealLogEntry>> =
        db.mealLogDao().observeByDate(dateIso).map { list -> list.map { it.toDomain() } }

    fun observeMealLogsBetween(startIso: String, endIso: String): Flow<List<MealLogEntry>> =
        db.mealLogDao().observeBetweenDates(startIso, endIso).map { list -> list.map { it.toDomain() } }

    fun observeWaterGlasses(dateIso: String): Flow<Int> =
        db.waterLogDao().observeByDate(dateIso).map { it?.glasses ?: 0 }

    fun observeWaterBetween(startIso: String, endIso: String): Flow<Map<String, Int>> =
        db.waterLogDao().observeBetweenDates(startIso, endIso).map { list ->
            list.associate { it.dateIso to it.glasses }
        }

    companion object {
        private const val CURRENT_SEED_VERSION = 18
    }

    suspend fun ensureSeeded() {
        if (seeded) return
        seedMutex.withLock {
            if (seeded) return
            withContext(Dispatchers.IO) {
                val installedSeedVer = prefs.getSeedVersion()
                val needsRefresh = installedSeedVer < CURRENT_SEED_VERSION

                val rawFoods = context.assets.open("seed/foods.json").bufferedReader().use { it.readText() }
                val foodDtos = seedJson.decodeFromString<List<FoodSeedDto>>(rawFoods)
                if (needsRefresh || db.foodDao().countSeeded() != foodDtos.size) {
                    db.foodDao().clearSeeded()
                    db.foodDao().insertAll(foodDtos.map { it.toEntity() })
                }

                val rawSuperfoods = context.assets.open("seed/superfoods.json").bufferedReader().use { it.readText() }
                val superfoodDtos = seedJson.decodeFromString<List<SuperfoodSeedDto>>(rawSuperfoods)
                if (needsRefresh || db.superfoodDao().count() != superfoodDtos.size) {
                    db.superfoodDao().clearAll()
                    db.superfoodDao().insertAll(superfoodDtos.map { it.toEntity() })
                }

                if (needsRefresh) {
                    prefs.setSeedVersion(CURRENT_SEED_VERSION)
                }
                seeded = true
            }
        }
    }

    suspend fun saveProfile(profile: UserProfile) {
        prefs.saveProfile(profile)
    }

    suspend fun setAbroadSubstitutions(enabled: Boolean) = prefs.setAbroadSubstitutions(enabled)
    suspend fun setThemeMode(mode: ThemeMode) = prefs.setThemeMode(mode)

    suspend fun logFood(
        food: FoodItem,
        mealSlot: MealSlot,
        multiplier: Double = 1.0,
        customServingLabel: String? = null,
        dateIso: String = LocalDate.now().toString()
    ) {
        val scaled = food.scaledNutrients(multiplier)
        val label = customServingLabel ?: if (multiplier == 1.0) food.servingLabel else "${formatMult(multiplier)} × ${food.servingLabel}"
        val cleanName = NutrientGapEngine.cleanSingleIngredientTitle(food)
        db.mealLogDao().insert(
            MealLogEntity.fromDomain(
                MealLogEntry(
                    dateIso = dateIso,
                    mealSlot = mealSlot,
                    foodId = food.id,
                    displayName = cleanName,
                    servingLabel = label,
                    quantityMultiplier = multiplier,
                    nutrients = scaled,
                    glycemicIndex = food.glycemicIndex,
                    imageAsset = food.imageAsset
                )
            )
        )
    }

    suspend fun logFoodById(
        foodId: String,
        mealSlot: MealSlot,
        multiplier: Double = 1.0,
        dateIso: String = LocalDate.now().toString()
    ) {
        ensureSeeded()
        val food = db.foodDao().getById(foodId)?.toDomain() ?: return
        logFood(food = food, mealSlot = mealSlot, multiplier = multiplier, dateIso = dateIso)
    }

    suspend fun deleteMealLog(id: Long) {
        db.mealLogDao().deleteById(id)
    }

    suspend fun adjustWaterGlasses(dateIso: String, delta: Int) {
        withContext(Dispatchers.IO) {
            val current = db.waterLogDao().getByDate(dateIso)?.glasses ?: 0
            val updated = (current + delta).coerceIn(0, 20)
            db.waterLogDao().upsert(WaterLogEntity(dateIso = dateIso, glasses = updated))
        }
    }

    suspend fun createCustomFood(
        name: String,
        category: String,
        servingLabel: String,
        servingGrams: Double,
        calories: Double,
        proteinG: Double,
        carbsG: Double,
        fiberG: Double,
        fatG: Double,
        saturatedFatG: Double,
        ironMg: Double,
        calciumMg: Double,
        magnesiumMg: Double,
        zincMg: Double,
        potassiumMg: Double,
        vitaminCMg: Double,
        dietType: DietaryMode
    ): FoodItem = withContext(Dispatchers.IO) {
        val trimmedName = name.trim()
        val imageAsset = when (category) {
            "Fruits" -> "sf_apple.webp"
            "Vegetables" -> "sf_spinach_kale.webp"
            "Meats" -> "sf_chicken.webp"
            "Seafood" -> "sf_mathi.webp"
            "Dairy & Eggs" -> "sf_curd.webp"
            "Nuts & Seeds" -> "sf_almonds.webp"
            else -> "dish_red_rice_sambar.webp"
        }
        val extraTag = when (category) {
            "Fruits" -> "FRUIT"
            "Vegetables" -> "VEGETABLE"
            "Meats" -> "MEAT"
            "Seafood" -> "SEAFOOD"
            "Nuts & Seeds" -> "NUT_SEED"
            else -> "EVERYDAY_MEAL"
        }
        val custom = FoodItem(
            id = "custom_${System.currentTimeMillis()}",
            name = trimmedName,
            tamilName = trimmedName,
            englishName = trimmedName,
            category = category,
            servingLabel = servingLabel.ifBlank { "1 serving (${servingGrams.toInt()}g)" },
            servingGrams = servingGrams.coerceAtLeast(1.0),
            caloriesPerServing = calories.coerceAtLeast(0.0),
            proteinG = proteinG.coerceAtLeast(0.0),
            carbsG = carbsG.coerceAtLeast(0.0),
            fiberG = fiberG.coerceAtLeast(0.0),
            fatG = fatG.coerceAtLeast(0.0),
            saturatedFatG = saturatedFatG.coerceAtLeast(0.0),
            cholesterolMg = 0.0,
            ironMg = ironMg.coerceAtLeast(0.0),
            calciumMg = calciumMg.coerceAtLeast(0.0),
            magnesiumMg = magnesiumMg.coerceAtLeast(0.0),
            zincMg = zincMg.coerceAtLeast(0.0),
            potassiumMg = potassiumMg.coerceAtLeast(0.0),
            vitaminCMg = vitaminCMg.coerceAtLeast(0.0),
            vitaminB12Mcg = 0.0,
            vitaminDMcg = 0.0,
            glycemicIndex = GlycemicIndex.MEDIUM,
            dietType = dietType,
            regions = setOf(RegionPreference.INDIAN_TAMIL, RegionPreference.SRILANKAN_TAMIL, RegionPreference.DIASPORA),
            tags = setOf("CUSTOM", extraTag),
            mealSlots = setOf(MealSlot.BREAKFAST, MealSlot.LUNCH, MealSlot.DINNER, MealSlot.SNACK),
            searchAliases = listOf(trimmedName.lowercase(), "custom"),
            imageAsset = imageAsset,
            isSuperfood = false,
            abroadSwap = null,
            isCustom = true
        )
        db.foodDao().insert(FoodEntity.fromDomain(custom))
        custom
    }

    suspend fun deleteCustomFood(id: String) {
        db.foodDao().deleteCustomById(id)
    }

    suspend fun exportBackupJson(): String = withContext(Dispatchers.IO) {
        val profile = prefs.profileFlow.first()
        val mealLogs = db.mealLogDao().getAll().map { BackupMealLogDto.fromEntity(it) }
        val waterLogs = db.waterLogDao().getAll().map { BackupWaterLogDto(it.dateIso, it.glasses) }
        val customFoods = db.foodDao().getCustomFoods().map { it.toBackupDto() }
        val groceries = db.groceryDao().getAll().map { BackupGroceryDto.fromEntity(it) }

        val backup = NutriCoreBackup(
            version = 1,
            exportedAtEpochMs = System.currentTimeMillis(),
            profile = BackupProfileDto.fromDomain(profile),
            mealLogs = mealLogs,
            waterLogs = waterLogs,
            customFoods = customFoods,
            groceries = groceries
        )
        seedJson.encodeToString(backup)
    }

    suspend fun importBackupJson(rawJson: String): Result<String> = withContext(Dispatchers.IO) {
        runCatching {
            val backup = seedJson.decodeFromString<NutriCoreBackup>(rawJson)
            prefs.saveProfile(backup.profile.toDomain())

            db.mealLogDao().clearAll()
            if (backup.mealLogs.isNotEmpty()) {
                db.mealLogDao().insertAll(backup.mealLogs.map { it.toEntity() })
            }

            db.waterLogDao().clearAll()
            if (backup.waterLogs.isNotEmpty()) {
                db.waterLogDao().insertAll(backup.waterLogs.map { it.toEntity() })
            }

            db.foodDao().clearCustom()
            if (backup.customFoods.isNotEmpty()) {
                db.foodDao().insertAll(backup.customFoods.map { it.copy(isCustom = true).toEntity() })
            }

            db.groceryDao().clearAll()
            if (backup.groceries.isNotEmpty()) {
                db.groceryDao().insertAll(backup.groceries.map { it.toEntity() })
            }

            "Restored ${backup.mealLogs.size} meals, ${backup.waterLogs.size} water days & ${backup.customFoods.size} custom foods!"
        }
    }

    suspend fun addGroceryItem(
        name: String,
        quantityLabel: String,
        category: GroceryCategory,
        abroadSwap: String? = null,
        sourceTag: String = "Added by You"
    ) {
        val resolvedSwap = abroadSwap ?: NutrientGapEngine.findAbroadSwap(name)
        val existing = db.groceryDao().getAll().firstOrNull { it.name.equals(name, ignoreCase = true) }
        if (existing != null) {
            db.groceryDao().setChecked(existing.id, false)
            return
        }
        db.groceryDao().insert(
            GroceryItemEntity.fromDomain(
                GroceryItem(
                    name = name,
                    quantityLabel = quantityLabel,
                    category = category,
                    abroadSwap = resolvedSwap,
                    isChecked = false,
                    sourceTag = sourceTag
                )
            )
        )
    }

    suspend fun toggleGroceryChecked(id: Long, checked: Boolean) = db.groceryDao().setChecked(id, checked)
    suspend fun deleteGroceryItem(id: Long) = db.groceryDao().deleteById(id)
    suspend fun clearCheckedGroceries() = db.groceryDao().clearChecked()

    private fun formatMult(m: Double): String = if (m % 1.0 == 0.0) "${m.toInt()}" else "%.1f".format(m)
}
