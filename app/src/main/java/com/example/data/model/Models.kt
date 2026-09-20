package com.example.data.model

import java.util.Locale

data class Country(
    val code: String,
    val name: String,
    val flagEmoji: String,
    val currencyCode: String,
    val currencySymbol: String,
    val rateMultiplier: Double,
    val popularAppNames: List<String>
) {
    fun formatPrice(amount: Double): String {
        return when (currencyCode) {
            "JPY", "INR", "NPR" -> "${currencySymbol}${String.format(Locale.US, "%,.0f", amount)}"
            "BRL" -> "${currencySymbol} ${String.format(Locale.US, "%,.2f", amount)}"
            "EUR" -> "${String.format(Locale.US, "%,.2f", amount)} ${currencySymbol}"
            "AED" -> "${currencySymbol}${String.format(Locale.US, "%,.2f", amount)}"
            else -> "${currencySymbol}${String.format(Locale.US, "%,.2f", amount)}"
        }
    }
}

enum class ProductCategory(val displayName: String, val iconName: String) {
    ALL("All Deals", "LocalOffer"),
    SMARTPHONES("Smartphones", "PhoneAndroid"),
    ELECTRONICS("Electronics", "Tv"),
    AUDIO("Audio", "Headphones"),
    COMPUTERS("Computers", "Laptop"),
    GAMING("Gaming", "SportsEsports"),
    HOME_KITCHEN("Home & Kitchen", "Kitchen"),
    WEARABLES("Wearables", "Watch")
}

enum class DealRating(val label: String, val badgeText: String, val discountDescription: String) {
    EPIC_DEAL("Epic Deal", "🔥 All-Time Low", "Lowest price recorded in 12 months"),
    GREAT_PRICE("Great Price", "✨ Verified Drop", "Significantly lower than 90-day average"),
    FAIR_PRICE("Fair Price", "⚖️ Market Average", "Standard market retail pricing"),
    WAIT_FOR_DROP("Wait for Drop", "⏳ Likely to Drop", "Historically discounted during sales")
}

data class Retailer(
    val id: String,
    val name: String,
    val brandHexColor: Long,
    val rating: Float,
    val reviewCount: Int,
    val defaultShipping: String,
    val returnWindow: String,
    val badge: String,
    val countryCode: String = "US"
)

data class DealOffer(
    val id: String,
    val retailer: Retailer,
    val price: Double,
    val originalPrice: Double?,
    val inStock: Boolean = true,
    val stockNote: String = "In Stock",
    val shippingNote: String = "Free 2-Day Shipping",
    val couponCode: String? = null,
    val couponDiscount: Double? = null,
    val condition: String = "Brand New",
    val isLowestPrice: Boolean = false,
    val directUrl: String = "https://example.com",
    val currencySymbol: String = "$"
) {
    val finalPrice: Double
        get() = couponDiscount?.let { price - it } ?: price

    val savingsPercent: Int
        get() = if (originalPrice != null && originalPrice > finalPrice) {
            (((originalPrice - finalPrice) / originalPrice) * 100).toInt()
        } else 0

    val savingsDollars: Double
        get() = if (originalPrice != null && originalPrice > finalPrice) {
            originalPrice - finalPrice
        } else 0.0
}

data class PricePoint(
    val dateLabel: String,
    val price: Double,
    val retailerName: String,
    val currencySymbol: String = "$"
)

data class Product(
    val id: String,
    val title: String,
    val brand: String,
    val category: ProductCategory,
    val imageUrl: String,
    val rating: Float,
    val reviewCount: Int,
    val msrp: Double,
    val offers: List<DealOffer>,
    val keyFeatures: List<String>,
    val priceHistory: List<PricePoint>,
    val isAllTimeLow: Boolean,
    val dealRating: DealRating,
    val description: String,
    val country: Country
) {
    fun formatPrice(value: Double): String = country.formatPrice(value)

    val lowestOffer: DealOffer?
        get() = offers.minByOrNull { it.finalPrice }

    val lowestPrice: Double
        get() = lowestOffer?.finalPrice ?: msrp

    val highestPrice: Double
        get() = offers.maxOfOrNull { it.finalPrice } ?: msrp

    val averagePrice: Double
        get() = if (offers.isNotEmpty()) offers.map { it.finalPrice }.average() else msrp

    val totalSavingsFromMSRP: Double
        get() = if (msrp > lowestPrice) msrp - lowestPrice else 0.0

    val savingsPercentFromMSRP: Int
        get() = if (msrp > 0 && msrp > lowestPrice) (((msrp - lowestPrice) / msrp) * 100).toInt() else 0

    val storeCount: Int
        get() = offers.size
}
