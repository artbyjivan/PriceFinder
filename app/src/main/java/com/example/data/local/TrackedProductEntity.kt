package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "tracked_products")
data class TrackedProductEntity(
    @PrimaryKey val id: String,
    val title: String,
    val brand: String,
    val category: String,
    val imageUrl: String,
    val targetPrice: Double,
    val currentLowestPrice: Double,
    val msrp: Double,
    val lowestRetailer: String,
    val currencySymbol: String = "$",
    val countryCode: String = "US",
    val trackedDate: Long = System.currentTimeMillis(),
    val isAlertTriggered: Boolean = false,
    val notifyOnDrop: Boolean = true
)
