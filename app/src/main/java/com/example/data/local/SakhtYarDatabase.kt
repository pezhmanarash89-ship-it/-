package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [ProjectEntity::class, SavedCalculationEntity::class],
    version = 1,
    exportSchema = false
)
abstract class SakhtYarDatabase : RoomDatabase() {
    abstract fun projectDao(): ProjectDao

    companion object {
        @Volatile
        private var INSTANCE: SakhtYarDatabase? = null

        fun getInstance(context: Context): SakhtYarDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    SakhtYarDatabase::class.java,
                    "sakhtyar_database.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
