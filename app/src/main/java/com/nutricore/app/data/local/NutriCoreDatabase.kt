package com.nutricore.app.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.nutricore.app.data.local.dao.FoodDao
import com.nutricore.app.data.local.dao.GroceryDao
import com.nutricore.app.data.local.dao.MealLogDao
import com.nutricore.app.data.local.dao.SuperfoodDao
import com.nutricore.app.data.local.dao.WaterLogDao
import com.nutricore.app.data.local.entity.FoodEntity
import com.nutricore.app.data.local.entity.GroceryItemEntity
import com.nutricore.app.data.local.entity.MealLogEntity
import com.nutricore.app.data.local.entity.SuperfoodEntity
import com.nutricore.app.data.local.entity.WaterLogEntity

@Database(
    entities = [
        FoodEntity::class,
        SuperfoodEntity::class,
        MealLogEntity::class,
        WaterLogEntity::class,
        GroceryItemEntity::class
    ],
    version = 3,
    exportSchema = false
)
abstract class NutriCoreDatabase : RoomDatabase() {
    abstract fun foodDao(): FoodDao
    abstract fun superfoodDao(): SuperfoodDao
    abstract fun mealLogDao(): MealLogDao
    abstract fun waterLogDao(): WaterLogDao
    abstract fun groceryDao(): GroceryDao

    companion object {
        @Volatile
        private var INSTANCE: NutriCoreDatabase? = null

        val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE foods ADD COLUMN potassiumMg REAL NOT NULL DEFAULT 0.0")
                db.execSQL("ALTER TABLE foods ADD COLUMN vitaminCMg REAL NOT NULL DEFAULT 0.0")
                db.execSQL("ALTER TABLE foods ADD COLUMN isCustom INTEGER NOT NULL DEFAULT 0")

                db.execSQL("ALTER TABLE superfoods ADD COLUMN potassiumMg REAL NOT NULL DEFAULT 0.0")
                db.execSQL("ALTER TABLE superfoods ADD COLUMN vitaminCMg REAL NOT NULL DEFAULT 0.0")

                db.execSQL("ALTER TABLE meal_logs ADD COLUMN potassiumMg REAL NOT NULL DEFAULT 0.0")
                db.execSQL("ALTER TABLE meal_logs ADD COLUMN vitaminCMg REAL NOT NULL DEFAULT 0.0")

                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `water_logs` (`dateIso` TEXT NOT NULL, `glasses` INTEGER NOT NULL, PRIMARY KEY(`dateIso`))"
                )
                db.execSQL("DROP TABLE IF EXISTS `recipes`")
                db.execSQL("DROP TABLE IF EXISTS `meal_plan`")
            }
        }

        fun getInstance(context: Context): NutriCoreDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    NutriCoreDatabase::class.java,
                    "nutricore_offline.db"
                )
                    .addMigrations(MIGRATION_2_3)
                    .fallbackToDestructiveMigration()
                    .build()
                    .also { INSTANCE = it }
            }
    }
}
