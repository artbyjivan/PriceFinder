package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        TrackedProductEntity::class,
        FavoriteProductEntity::class,
        SearchHistoryEntity::class
    ],
    version = 3,
    exportSchema = false
)
abstract class PriceCompareDatabase : RoomDatabase() {
    abstract fun trackedProductDao(): TrackedProductDao
    abstract fun favoriteProductDao(): FavoriteProductDao
    abstract fun searchHistoryDao(): SearchHistoryDao

    companion object {
        @Volatile
        private var INSTANCE: PriceCompareDatabase? = null

        fun getDatabase(context: Context): PriceCompareDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    PriceCompareDatabase::class.java,
                    "price_compare_database"
                ).fallbackToDestructiveMigration(dropAllTables = true).build()
                INSTANCE = instance
                instance
            }
        }
    }
}
