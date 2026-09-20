package com.example.data.repository

import com.example.data.local.FavoriteProductDao
import com.example.data.local.FavoriteProductEntity
import com.example.data.model.DealRating
import com.example.data.model.Product
import kotlinx.coroutines.flow.Flow

class FavoriteProductRepository(private val dao: FavoriteProductDao) {
    val allFavorites: Flow<List<FavoriteProductEntity>> = dao.getAllFavorites()
    val favoriteIds: Flow<List<String>> = dao.getAllFavoriteIds()
    val favoriteCount: Flow<Int> = dao.getFavoriteCount()

    fun observeIsFavorite(id: String): Flow<Boolean> {
        return dao.observeIsFavorite(id)
    }

    suspend fun getFavorite(id: String): FavoriteProductEntity? {
        return dao.getFavoriteById(id)
    }

    suspend fun addFavorite(product: Product) {
        val entity = FavoriteProductEntity(
            id = product.id,
            title = product.title,
            brand = product.brand,
            category = product.category.displayName,
            imageUrl = product.imageUrl,
            currentLowestPrice = product.lowestPrice,
            msrp = product.msrp,
            lowestRetailer = product.lowestOffer?.retailer?.name ?: product.country.popularAppNames.firstOrNull() ?: "Retailer",
            currencySymbol = product.country.currencySymbol,
            countryCode = product.country.code,
            isAllTimeLow = product.isAllTimeLow,
            dealRating = product.dealRating.name,
            rating = product.rating,
            reviewCount = product.reviewCount,
            dateAdded = System.currentTimeMillis(),
            serializedPriceHistory = FavoriteProductEntity.serializeHistory(product.priceHistory)
        )
        dao.insertFavorite(entity)
    }

    suspend fun removeFavorite(id: String) {
        dao.deleteById(id)
    }
}
