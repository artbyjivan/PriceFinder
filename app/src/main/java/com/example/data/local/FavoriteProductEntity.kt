package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.data.model.PricePoint

@Entity(tableName = "favorite_products")
data class FavoriteProductEntity(
    @PrimaryKey val id: String,
    val title: String,
    val brand: String,
    val category: String,
    val imageUrl: String,
    val currentLowestPrice: Double,
    val msrp: Double,
    val lowestRetailer: String,
    val currencySymbol: String = "$",
    val countryCode: String = "US",
    val isAllTimeLow: Boolean = false,
    val dealRating: String = "EPIC_DEAL",
    val rating: Float = 4.8f,
    val reviewCount: Int = 1000,
    val dateAdded: Long = System.currentTimeMillis(),
    val serializedPriceHistory: String = ""
) {
    fun getPriceHistory(): List<PricePoint> {
        if (serializedPriceHistory.isBlank()) return emptyList()
        return serializedPriceHistory.split(";;").mapNotNull { item ->
            val parts = item.split("::")
            if (parts.size >= 4) {
                PricePoint(
                    dateLabel = parts[0],
                    price = parts[1].toDoubleOrNull() ?: 0.0,
                    retailerName = parts[2],
                    currencySymbol = parts[3]
                )
            } else null
        }
    }

    companion object {
        fun serializeHistory(points: List<PricePoint>): String {
            return points.joinToString(";;") {
                "${it.dateLabel}::${it.price}::${it.retailerName}::${it.currencySymbol}"
            }
        }
    }
}
