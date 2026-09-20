package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.FavoriteProductEntity
import com.example.data.local.TrackedProductEntity
import com.example.data.model.Product
import com.example.data.model.ProductCategory
import com.example.data.repository.DealRepository
import com.example.data.repository.FavoriteProductRepository
import com.example.data.repository.SearchHistoryRepository
import com.example.data.repository.TrackedProductRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

enum class SortOption(val title: String) {
    BEST_PRICE("Lowest Price"),
    BIGGEST_DISCOUNT("Biggest Discount %"),
    HIGHEST_RATED("Top Rated"),
    MOST_REVIEWS("Most Popular")
}

data class DealsUiState(
    val selectedCategory: ProductCategory = ProductCategory.ALL,
    val searchQuery: String = "",
    val isScanning: Boolean = false,
    val scanningStatusText: String = "",
    val selectedProduct: Product? = null,
    val sortOption: SortOption = SortOption.BEST_PRICE,
    val userMessage: String? = null,
    val activeTrackedAlertProduct: Product? = null,
    val showPriceAlertDialog: Boolean = false,
    val selectedCountry: com.example.data.model.Country,
    val showCountrySelector: Boolean = false,
    val isOpeningIntroVisible: Boolean = true
)

class DealsViewModel(
    private val dealRepository: DealRepository,
    private val trackedProductRepository: TrackedProductRepository,
    private val favoriteProductRepository: FavoriteProductRepository,
    private val searchHistoryRepository: SearchHistoryRepository
) : ViewModel() {

    val supportedCountries = dealRepository.supportedCountries

    private val _uiState = MutableStateFlow(
        DealsUiState(
            selectedCountry = dealRepository.defaultCountry
        )
    )
    val uiState: StateFlow<DealsUiState> = _uiState.asStateFlow()

    private val _allProducts = MutableStateFlow<List<Product>>(
        dealRepository.getProductsForCountry(dealRepository.defaultCountry)
    )

    // Combined filtered & sorted products
    val displayedProducts: StateFlow<List<Product>> = combine(
        _allProducts,
        _uiState
    ) { products, state ->
        var list = if (state.selectedCategory == ProductCategory.ALL) {
            products
        } else {
            products.filter { it.category == state.selectedCategory }
        }

        if (state.searchQuery.isNotBlank()) {
            val query = state.searchQuery.trim().lowercase()
            val isPhoneSearch = query == "phone" || query == "phones" ||
                    query == "smartphone" || query == "smartphones" ||
                    query == "mobile" || query == "mobiles" ||
                    query == "cell phone" || query == "cellphone"

            val tokens = query.split(" ", "-", "_").filter { it.isNotBlank() }

            list = list.filter { product ->
                if (isPhoneSearch && product.category == ProductCategory.SMARTPHONES) return@filter true

                val title = product.title.lowercase()
                val brand = product.brand.lowercase()
                val category = product.category.displayName.lowercase()

                if (title.contains(query) || brand.contains(query) || category.contains(query)) return@filter true

                tokens.all { token ->
                    title.contains(token) || brand.contains(token) || category.contains(token) ||
                    (token in listOf("phone", "phones", "mobile", "mobiles", "smartphone", "smartphones") && product.category == ProductCategory.SMARTPHONES)
                }
            }
        }

        when (state.sortOption) {
            SortOption.BEST_PRICE -> list.sortedBy { it.lowestPrice }
            SortOption.BIGGEST_DISCOUNT -> list.sortedByDescending { it.savingsPercentFromMSRP }
            SortOption.HIGHEST_RATED -> list.sortedByDescending { it.rating }
            SortOption.MOST_REVIEWS -> list.sortedByDescending { it.reviewCount }
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = dealRepository.getProductsForCountry(dealRepository.defaultCountry)
    )

    // Reactive list of tracked items from Room
    val trackedProducts: StateFlow<List<TrackedProductEntity>> = trackedProductRepository.allTrackedProducts
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val trackedCount: StateFlow<Int> = trackedProductRepository.trackedCount
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = 0
        )

    // Reactive list of favorite wishlist items from Room
    val favoriteProducts: StateFlow<List<FavoriteProductEntity>> = favoriteProductRepository.allFavorites
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val favoriteIds: StateFlow<Set<String>> = favoriteProductRepository.favoriteIds
        .map { it.toSet() }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptySet()
        )

    val favoriteCount: StateFlow<Int> = favoriteProductRepository.favoriteCount
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = 0
        )

    // Reactive list of recent search queries from Room
    val recentSearches: StateFlow<List<String>> = searchHistoryRepository.recentSearches
        .map { list -> list.map { it.query } }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    fun selectCategory(category: ProductCategory) {
        _uiState.value = _uiState.value.copy(selectedCategory = category)
    }

    fun updateSearchQuery(query: String) {
        _uiState.value = _uiState.value.copy(searchQuery = query)
    }

    fun setSortOption(sortOption: SortOption) {
        _uiState.value = _uiState.value.copy(sortOption = sortOption)
    }

    fun selectProduct(product: Product?) {
        _uiState.value = _uiState.value.copy(selectedProduct = product)
    }

    fun toggleCountrySelector(show: Boolean) {
        _uiState.value = _uiState.value.copy(showCountrySelector = show)
    }

    fun selectCountry(country: com.example.data.model.Country) {
        val updatedProducts = dealRepository.getProductsForCountry(country)
        _allProducts.value = updatedProducts

        // Also update selected product if viewing details
        val currentSelected = _uiState.value.selectedProduct
        val remappedSelected = if (currentSelected != null) {
            updatedProducts.find { it.id == currentSelected.id } ?: dealRepository.generateDynamicProductComparison(currentSelected.title, country)
        } else null

        _uiState.value = _uiState.value.copy(
            selectedCountry = country,
            showCountrySelector = false,
            selectedProduct = remappedSelected,
            userMessage = "Region set to ${country.flagEmoji} ${country.name} (${country.currencyCode}) • Showing ${country.popularAppNames.take(3).joinToString(", ")}"
        )
    }

    fun dismissOpeningIntro() {
        _uiState.value = _uiState.value.copy(isOpeningIntroVisible = false)
    }

    fun replayOpeningIntro() {
        _uiState.value = _uiState.value.copy(isOpeningIntroVisible = true)
    }

    fun openPriceAlert(product: Product) {
        _uiState.value = _uiState.value.copy(
            activeTrackedAlertProduct = product,
            showPriceAlertDialog = true
        )
    }

    fun dismissPriceAlertDialog() {
        _uiState.value = _uiState.value.copy(
            showPriceAlertDialog = false,
            activeTrackedAlertProduct = null
        )
    }

    fun clearUserMessage() {
        _uiState.value = _uiState.value.copy(userMessage = null)
    }

    fun performRealtimeSearch(query: String) {
        val currentCountry = _uiState.value.selectedCountry
        if (query.isBlank()) {
            _allProducts.value = dealRepository.getProductsForCountry(currentCountry)
            return
        }

        // Record search term in persistent history
        viewModelScope.launch {
            searchHistoryRepository.recordSearch(query)
        }

        viewModelScope.launch {
            val app1 = currentCountry.popularAppNames.getOrNull(0) ?: "Amazon"
            val app2 = currentCountry.popularAppNames.getOrNull(1) ?: "Retailer"
            val app3 = currentCountry.popularAppNames.getOrNull(2) ?: "Stores"

            _uiState.value = _uiState.value.copy(
                isScanning = true,
                scanningStatusText = "Scanning $app1 & $app2 in ${currentCountry.name}..."
            )
            delay(350)
            _uiState.value = _uiState.value.copy(
                scanningStatusText = "Checking $app3 and regional live discounts..."
            )
            delay(350)
            _uiState.value = _uiState.value.copy(
                scanningStatusText = "Comparing local ${currentCountry.currencyCode} prices & coupons..."
            )
            delay(300)

            val results = dealRepository.searchAndCompareProducts(query, currentCountry)
            _allProducts.value = results
            _uiState.value = _uiState.value.copy(
                isScanning = false,
                scanningStatusText = "",
                userMessage = if (results.isNotEmpty()) "Found ${results.size} deals in ${currentCountry.flagEmoji} ${currentCountry.name}" else "No deals found"
            )
        }
    }

    fun toggleFavorite(product: Product) {
        viewModelScope.launch {
            val isFav = product.id in favoriteIds.value
            if (isFav) {
                favoriteProductRepository.removeFavorite(product.id)
                _uiState.value = _uiState.value.copy(
                    userMessage = "Removed '${product.title.take(22)}...' from Wishlist"
                )
            } else {
                favoriteProductRepository.addFavorite(product)
                _uiState.value = _uiState.value.copy(
                    userMessage = "❤️ Added '${product.title.take(22)}...' to Wishlist"
                )
            }
        }
    }

    fun removeFavorite(productId: String) {
        viewModelScope.launch {
            favoriteProductRepository.removeFavorite(productId)
            _uiState.value = _uiState.value.copy(
                userMessage = "Removed item from Wishlist"
            )
        }
    }

    fun removeRecentSearch(query: String) {
        viewModelScope.launch {
            searchHistoryRepository.removeSearch(query)
        }
    }

    fun clearSearchHistory() {
        viewModelScope.launch {
            searchHistoryRepository.clearAll()
            _uiState.value = _uiState.value.copy(
                userMessage = "Search history cleared"
            )
        }
    }

    fun trackProductAlert(product: Product, targetPrice: Double) {
        viewModelScope.launch {
            val entity = TrackedProductEntity(
                id = product.id,
                title = product.title,
                brand = product.brand,
                category = product.category.displayName,
                imageUrl = product.imageUrl,
                targetPrice = targetPrice,
                currentLowestPrice = product.lowestPrice,
                msrp = product.msrp,
                lowestRetailer = product.lowestOffer?.retailer?.name ?: product.country.popularAppNames.firstOrNull() ?: "Online Store",
                currencySymbol = product.country.currencySymbol,
                countryCode = product.country.code,
                isAlertTriggered = product.lowestPrice <= targetPrice
            )
            trackedProductRepository.trackProduct(entity)
            _uiState.value = _uiState.value.copy(
                showPriceAlertDialog = false,
                activeTrackedAlertProduct = null,
                userMessage = "Alert set! Tracking '${product.title.take(22)}...' for drops under ${product.formatPrice(targetPrice)}"
            )
        }
    }

    fun untrackProduct(productId: String) {
        viewModelScope.launch {
            trackedProductRepository.removeTrackedProduct(productId)
            _uiState.value = _uiState.value.copy(
                userMessage = "Removed from price alerts"
            )
        }
    }

    fun simulateLivePriceDrop() {
        val currentCountry = _uiState.value.selectedCountry
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isScanning = true,
                scanningStatusText = "Scanning real-time price updates in ${currentCountry.name}..."
            )
            delay(800)

            val tracked = trackedProducts.value
            if (tracked.isNotEmpty()) {
                val item = tracked.first()
                val droppedPrice = ((item.currentLowestPrice * 0.88) * 100).roundToInt() / 100.0
                val updated = item.copy(
                    currentLowestPrice = droppedPrice,
                    isAlertTriggered = true
                )
                trackedProductRepository.updateTrackedProduct(updated)
                _uiState.value = _uiState.value.copy(
                    isScanning = false,
                    scanningStatusText = "",
                    userMessage = "⚡ Price Drop Alert: '${item.title.take(20)}' dropped to ${item.currencySymbol}${String.format(java.util.Locale.US, "%,.2f", droppedPrice)}!"
                )
            } else {
                val first = _allProducts.value.firstOrNull()
                if (first != null) {
                    _uiState.value = _uiState.value.copy(
                        isScanning = false,
                        scanningStatusText = "",
                        userMessage = "⚡ Flash Deal: ${first.title.take(22)}... dropped in ${currentCountry.name} to ${first.formatPrice(first.lowestPrice)}!"
                    )
                }
            }
        }
    }

    class Factory(
        private val dealRepository: DealRepository,
        private val trackedProductRepository: TrackedProductRepository,
        private val favoriteProductRepository: FavoriteProductRepository,
        private val searchHistoryRepository: SearchHistoryRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(DealsViewModel::class.java)) {
                return DealsViewModel(
                    dealRepository,
                    trackedProductRepository,
                    favoriteProductRepository,
                    searchHistoryRepository
                ) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class")
        }
    }
}
