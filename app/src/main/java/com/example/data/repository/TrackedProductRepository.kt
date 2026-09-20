package com.example.data.repository

import com.example.data.local.TrackedProductDao
import com.example.data.local.TrackedProductEntity
import kotlinx.coroutines.flow.Flow

class TrackedProductRepository(private val dao: TrackedProductDao) {
    val allTrackedProducts: Flow<List<TrackedProductEntity>> = dao.getAllTrackedProducts()
    val trackedCount: Flow<Int> = dao.getTrackedCount()

    fun observeIsTracked(productId: String): Flow<TrackedProductEntity?> {
        return dao.observeTrackedProductById(productId)
    }

    suspend fun getTrackedProduct(id: String): TrackedProductEntity? {
        return dao.getTrackedProductById(id)
    }

    suspend fun trackProduct(product: TrackedProductEntity) {
        dao.insertOrUpdate(product)
    }

    suspend fun updateTrackedProduct(product: TrackedProductEntity) {
        dao.update(product)
    }

    suspend fun removeTrackedProduct(id: String) {
        dao.deleteById(id)
    }
}
