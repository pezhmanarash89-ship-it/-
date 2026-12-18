package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        ProjectEntity::class,
        SavedCalculationEntity::class,
        PriceProfileEntity::class,
        PriceItemEntity::class,
        PriceHistoryEntity::class,
        CostEstimateEntity::class,
        EstimateCostItemEntity::class,
        EstimateSnapshotEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class SakhtYarDatabase : RoomDatabase() {
    abstract fun projectDao(): ProjectDao
    abstract fun estimationDao(): EstimationDao

    companion object {
        @Volatile
        private var INSTANCE: SakhtYarDatabase? = null

        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `price_profiles` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `name` TEXT NOT NULL,
                        `description` TEXT NOT NULL,
                        `province` TEXT NOT NULL,
                        `city` TEXT NOT NULL,
                        `baseCostPerSqmToman` REAL NOT NULL,
                        `isSampleProfile` INTEGER NOT NULL,
                        `updatedAtMillis` INTEGER NOT NULL,
                        `createdAtMillis` INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `price_items` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `profileId` INTEGER NOT NULL,
                        `categoryId` TEXT NOT NULL,
                        `itemName` TEXT NOT NULL,
                        `unitId` TEXT NOT NULL,
                        `materialUnitPrice` REAL NOT NULL,
                        `laborUnitPrice` REAL NOT NULL,
                        `equipmentUnitPrice` REAL NOT NULL,
                        `notes` TEXT NOT NULL,
                        `updatedAtMillis` INTEGER NOT NULL,
                        FOREIGN KEY(`profileId`) REFERENCES `price_profiles`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE
                    )
                    """.trimIndent()
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_price_items_profileId` ON `price_items` (`profileId`)")
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `price_history` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `profileId` INTEGER NOT NULL,
                        `priceItemId` INTEGER NOT NULL,
                        `itemName` TEXT NOT NULL,
                        `previousMaterialPrice` REAL NOT NULL,
                        `newMaterialPrice` REAL NOT NULL,
                        `previousLaborPrice` REAL NOT NULL,
                        `newLaborPrice` REAL NOT NULL,
                        `changedAtMillis` INTEGER NOT NULL,
                        FOREIGN KEY(`profileId`) REFERENCES `price_profiles`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE
                    )
                    """.trimIndent()
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_price_history_profileId` ON `price_history` (`profileId`)")
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `cost_estimates` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `projectId` INTEGER,
                        `title` TEXT NOT NULL,
                        `mode` TEXT NOT NULL,
                        `projectTypeId` TEXT NOT NULL,
                        `province` TEXT NOT NULL,
                        `city` TEXT NOT NULL,
                        `landArea` REAL NOT NULL,
                        `builtUpPerFloor` REAL NOT NULL,
                        `aboveGroundFloors` INTEGER NOT NULL,
                        `basementFloors` INTEGER NOT NULL,
                        `structuralSystemId` TEXT NOT NULL,
                        `qualityId` TEXT NOT NULL,
                        `conditionId` TEXT NOT NULL,
                        `startDateText` TEXT NOT NULL,
                        `totalBuiltArea` REAL NOT NULL,
                        `contingencyPercent` REAL NOT NULL,
                        `preventDuplicateLabor` INTEGER NOT NULL,
                        `priceProfileId` INTEGER,
                        `priceProfileNameSnapshot` TEXT NOT NULL,
                        `priceProfileUpdatedAtSnapshot` INTEGER,
                        `customBaseCostPerSqmToman` REAL,
                        `isIllustrative` INTEGER NOT NULL,
                        `cachedTotalToman` REAL NOT NULL,
                        `createdAtMillis` INTEGER NOT NULL,
                        `updatedAtMillis` INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `estimate_cost_items` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `estimateId` INTEGER NOT NULL,
                        `categoryId` TEXT NOT NULL,
                        `itemName` TEXT NOT NULL,
                        `quantity` REAL NOT NULL,
                        `unitId` TEXT NOT NULL,
                        `materialUnitPrice` REAL NOT NULL,
                        `laborUnitPrice` REAL NOT NULL,
                        `equipmentUnitPrice` REAL NOT NULL,
                        `additionalCost` REAL NOT NULL,
                        `wastePercent` REAL NOT NULL,
                        `applyWaste` INTEGER NOT NULL,
                        `linkedToolType` TEXT,
                        `notes` TEXT NOT NULL,
                        `supplierInfo` TEXT NOT NULL,
                        `targetCategoryForLaborId` TEXT,
                        `sortOrder` INTEGER NOT NULL,
                        FOREIGN KEY(`estimateId`) REFERENCES `cost_estimates`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE
                    )
                    """.trimIndent()
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_estimate_cost_items_estimateId` ON `estimate_cost_items` (`estimateId`)")
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `estimate_snapshots` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `estimateId` INTEGER NOT NULL,
                        `snapshotTitle` TEXT NOT NULL,
                        `totalMaterialCost` REAL NOT NULL,
                        `totalLaborCost` REAL NOT NULL,
                        `totalEquipmentCost` REAL NOT NULL,
                        `totalAdditionalCost` REAL NOT NULL,
                        `adminAndIndirectCost` REAL NOT NULL,
                        `contingencyAmount` REAL NOT NULL,
                        `grandTotal` REAL NOT NULL,
                        `costPerSqm` REAL,
                        `priceProfileName` TEXT NOT NULL,
                        `priceProfileUpdatedAtMillis` INTEGER,
                        `isIllustrative` INTEGER NOT NULL,
                        `categoryBreakdownJson` TEXT NOT NULL,
                        `createdAtMillis` INTEGER NOT NULL,
                        FOREIGN KEY(`estimateId`) REFERENCES `cost_estimates`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE
                    )
                    """.trimIndent()
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_estimate_snapshots_estimateId` ON `estimate_snapshots` (`estimateId`)")
            }
        }

        fun getInstance(context: Context): SakhtYarDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    SakhtYarDatabase::class.java,
                    "sakhtyar_database.db"
                )
                    .addMigrations(MIGRATION_1_2)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
