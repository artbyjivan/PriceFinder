package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface TrackedProductDao {
    @Query("SELECT * FROM tracked_products ORDER BY trackedDate DESC")
    fun getAllTrackedProducts(): Flow<List<TrackedProductEntity>>

    @Query("SELECT * FROM tracked_products WHERE id = :id LIMIT 1")
    suspend fun getTrackedProductById(id: String): TrackedProductEntity?

    @Query("SELECT * FROM tracked_products WHERE id = :id LIMIT 1")
    fun observeTrackedProductById(id: String): Flow<TrackedProductEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdate(product: TrackedProductEntity)

    @Update
    suspend fun update(product: TrackedProductEntity)

    @Query("DELETE FROM tracked_products WHERE id = :id")
    suspend fun deleteById(id: String)

    @Query("SELECT COUNT(*) FROM tracked_products")
    fun getTrackedCount(): Flow<Int>
}
