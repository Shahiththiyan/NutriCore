package com.nutricore.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.nutricore.app.data.local.entity.FoodEntity
import com.nutricore.app.data.local.entity.GroceryItemEntity
import com.nutricore.app.data.local.entity.MealLogEntity
import com.nutricore.app.data.local.entity.SuperfoodEntity
import com.nutricore.app.data.local.entity.WaterLogEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface FoodDao {
    @Query("SELECT * FROM foods ORDER BY name ASC")
    fun observeAll(): Flow<List<FoodEntity>>

    @Query("SELECT * FROM foods ORDER BY name ASC")
    suspend fun getAll(): List<FoodEntity>

    @Query("SELECT * FROM foods WHERE isCustom = 1 ORDER BY name ASC")
    suspend fun getCustomFoods(): List<FoodEntity>

    @Query("SELECT * FROM foods WHERE id = :id LIMIT 1")
    suspend fun getById(id: String): FoodEntity?

    @Query("SELECT COUNT(*) FROM foods WHERE isCustom = 0")
    suspend fun countSeeded(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(item: FoodEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<FoodEntity>)

    @Query("DELETE FROM foods WHERE isCustom = 0")
    suspend fun clearSeeded()

    @Query("DELETE FROM foods WHERE id = :id AND isCustom = 1")
    suspend fun deleteCustomById(id: String)

    @Query("DELETE FROM foods WHERE isCustom = 1")
    suspend fun clearCustom()
}

@Dao
interface SuperfoodDao {
    @Query("SELECT * FROM superfoods ORDER BY name ASC")
    fun observeAll(): Flow<List<SuperfoodEntity>>

    @Query("SELECT * FROM superfoods ORDER BY name ASC")
    suspend fun getAll(): List<SuperfoodEntity>

    @Query("SELECT COUNT(*) FROM superfoods")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<SuperfoodEntity>)

    @Query("DELETE FROM superfoods")
    suspend fun clearAll()
}

@Dao
interface MealLogDao {
    @Query("SELECT * FROM meal_logs WHERE dateIso = :dateIso ORDER BY loggedAtEpochMs DESC")
    fun observeByDate(dateIso: String): Flow<List<MealLogEntity>>

    @Query("SELECT * FROM meal_logs WHERE dateIso >= :startIso AND dateIso <= :endIso ORDER BY dateIso DESC, loggedAtEpochMs DESC")
    fun observeBetweenDates(startIso: String, endIso: String): Flow<List<MealLogEntity>>

    @Query("SELECT * FROM meal_logs ORDER BY dateIso DESC, loggedAtEpochMs DESC")
    suspend fun getAll(): List<MealLogEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entry: MealLogEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(entries: List<MealLogEntity>)

    @Query("DELETE FROM meal_logs WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM meal_logs")
    suspend fun clearAll()
}

@Dao
interface WaterLogDao {
    @Query("SELECT * FROM water_logs WHERE dateIso = :dateIso LIMIT 1")
    fun observeByDate(dateIso: String): Flow<WaterLogEntity?>

    @Query("SELECT * FROM water_logs WHERE dateIso >= :startIso AND dateIso <= :endIso ORDER BY dateIso DESC")
    fun observeBetweenDates(startIso: String, endIso: String): Flow<List<WaterLogEntity>>

    @Query("SELECT * FROM water_logs WHERE dateIso = :dateIso LIMIT 1")
    suspend fun getByDate(dateIso: String): WaterLogEntity?

    @Query("SELECT * FROM water_logs ORDER BY dateIso DESC")
    suspend fun getAll(): List<WaterLogEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entry: WaterLogEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(entries: List<WaterLogEntity>)

    @Query("DELETE FROM water_logs")
    suspend fun clearAll()
}

@Dao
interface GroceryDao {
    @Query("SELECT * FROM grocery_items ORDER BY isChecked ASC, category ASC, name ASC")
    fun observeAll(): Flow<List<GroceryItemEntity>>

    @Query("SELECT * FROM grocery_items")
    suspend fun getAll(): List<GroceryItemEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(item: GroceryItemEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<GroceryItemEntity>)

    @Query("UPDATE grocery_items SET isChecked = :checked WHERE id = :id")
    suspend fun setChecked(id: Long, checked: Boolean)

    @Query("DELETE FROM grocery_items WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM grocery_items WHERE isChecked = 1")
    suspend fun clearChecked()

    @Query("DELETE FROM grocery_items")
    suspend fun clearAll()
}
