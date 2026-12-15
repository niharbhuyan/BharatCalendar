package com.example.data.local.room

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

/**
 * Local-only SQLite Room database serving as the offline fallback cache for daily Panchang
 * calculations and regional/national Indian festival datasets.
 */
@Database(
    entities = [
        CachedDailyPanchangEntity::class,
        CachedFestivalEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class BharatOfflineDatabase : RoomDatabase() {
    abstract fun dailyPanchangDao(): DailyPanchangDao
    abstract fun cachedFestivalDao(): CachedFestivalDao

    companion object {
        private const val DATABASE_NAME = "bharat_offline_panchang_festivals.db"

        @Volatile
        private var instance: BharatOfflineDatabase? = null

        fun getInstance(context: Context): BharatOfflineDatabase {
            return instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    BharatOfflineDatabase::class.java,
                    DATABASE_NAME
                )
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { instance = it }
            }
        }
    }
}
