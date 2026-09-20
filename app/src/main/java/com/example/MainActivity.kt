package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ElectricBolt
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.LocalOffer
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.LocalOffer
import androidx.compose.material.icons.outlined.NotificationsNone
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.local.PriceCompareDatabase
import com.example.data.repository.DealRepository
import com.example.data.repository.FavoriteProductRepository
import com.example.data.repository.SearchHistoryRepository
import com.example.data.repository.TrackedProductRepository
import com.example.ui.components.AppOpeningSplash
import com.example.ui.components.CountrySelectorBottomSheet
import com.example.ui.components.SetPriceAlertDialog
import com.example.ui.components.SettingsBottomSheet
import com.example.ui.screens.DealsExploreScreen
import com.example.ui.screens.ProductDetailScreen
import com.example.ui.screens.TrackedAlertsScreen
import com.example.ui.screens.WishlistScreen
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.theme.ThemePreferencesManager
import com.example.ui.viewmodel.DealsViewModel

class MainActivity : ComponentActivity() {

    private val dealRepository by lazy { DealRepository() }
    private val database by lazy { PriceCompareDatabase.getDatabase(applicationContext) }
    private val trackedProductRepository by lazy { TrackedProductRepository(database.trackedProductDao()) }
    private val favoriteProductRepository by lazy { FavoriteProductRepository(database.favoriteProductDao()) }
    private val searchHistoryRepository by lazy { SearchHistoryRepository(database.searchHistoryDao()) }
    private val themePreferencesManager by lazy { ThemePreferencesManager(applicationContext) }

    private val viewModel: DealsViewModel by viewModels {
        DealsViewModel.Factory(
            dealRepository,
            trackedProductRepository,
            favoriteProductRepository,
            searchHistoryRepository
        )
    }

    @OptIn(ExperimentalMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            val currentThemeMode by themePreferencesManager.themeMode.collectAsStateWithLifecycle()
            val currentAccent by themePreferencesManager.accentColor.collectAsStateWithLifecycle()

            MyApplicationTheme(
                themeMode = currentThemeMode,
                accentPreset = currentAccent
            ) {
                val uiState by viewModel.uiState.collectAsStateWithLifecycle()
                val products by viewModel.displayedProducts.collectAsStateWithLifecycle()
                val trackedProducts by viewModel.trackedProducts.collectAsStateWithLifecycle()
                val trackedCount by viewModel.trackedCount.collectAsStateWithLifecycle()
                val favoriteProducts by viewModel.favoriteProducts.collectAsStateWithLifecycle()
                val favoriteIds by viewModel.favoriteIds.collectAsStateWithLifecycle()
                val favoriteCount by viewModel.favoriteCount.collectAsStateWithLifecycle()
                val recentSearches by viewModel.recentSearches.collectAsStateWithLifecycle()

                var selectedTab by remember { mutableIntStateOf(0) }
                var showSettingsSheet by remember { mutableStateOf(false) }
                val snackbarHostState = remember { SnackbarHostState() }

                // Display snackbars for user feedback
                LaunchedEffect(uiState.userMessage) {
                    uiState.userMessage?.let { msg ->
                        snackbarHostState.showSnackbar(
                            message = msg,
                            duration = SnackbarDuration.Short
                        )
                        viewModel.clearUserMessage()
                    }
                }

                Box(modifier = Modifier.fillMaxSize()) {
                    // Main App Content (when opening intro is dismissed or underlying)
                    if (uiState.selectedProduct != null) {
                        BackHandler {
                            viewModel.selectProduct(null)
                        }

                        ProductDetailScreen(
                            product = uiState.selectedProduct!!,
                            onBack = { viewModel.selectProduct(null) },
                            onSetAlertClick = { viewModel.openPriceAlert(it) },
                            isFavorite = uiState.selectedProduct?.id in favoriteIds,
                            onToggleFavorite = { viewModel.toggleFavorite(it) }
                        )
                    } else {
                        Scaffold(
                            topBar = {
                                TopAppBar(
                                    title = {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(
                                                imageVector = when (selectedTab) {
                                                    0 -> Icons.Default.ElectricBolt
                                                    1 -> Icons.Default.Favorite
                                                    else -> Icons.Default.NotificationsActive
                                                },
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.size(20.dp)
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(
                                                text = when (selectedTab) {
                                                    0 -> "PriceFinder"
                                                    1 -> "Wishlist"
                                                    else -> "Price Alerts"
                                                },
                                                fontWeight = FontWeight.ExtraBold,
                                                fontSize = 20.sp,
                                                letterSpacing = (-0.5).sp
                                            )
                                        }
                                    },
                                    actions = {
                                        // Quick Country Selector in TopAppBar
                                        Surface(
                                            shape = RoundedCornerShape(10.dp),
                                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                                            border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(10.dp))
                                                .clickable { viewModel.toggleCountrySelector(true) }
                                                .testTag("topbar_country_btn")
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(text = uiState.selectedCountry.flagEmoji, fontSize = 14.sp)
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text(
                                                    text = uiState.selectedCountry.currencyCode,
                                                    fontSize = 11.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = MaterialTheme.colorScheme.primary
                                                )
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Icon(
                                                    imageVector = Icons.Default.Public,
                                                    contentDescription = "Country selector",
                                                    modifier = Modifier.size(13.dp),
                                                    tint = MaterialTheme.colorScheme.primary
                                                )
                                            }
                                        }

                                        Spacer(modifier = Modifier.width(4.dp))

                                        // Theme & Accent Settings Menu Button
                                        IconButton(
                                            onClick = { showSettingsSheet = true },
                                            modifier = Modifier.testTag("topbar_settings_btn")
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Tune,
                                                contentDescription = "Theme & Accent Settings",
                                                tint = MaterialTheme.colorScheme.onSurface
                                            )
                                        }

                                        Spacer(modifier = Modifier.width(4.dp))
                                    },
                                    colors = TopAppBarDefaults.topAppBarColors(
                                        containerColor = MaterialTheme.colorScheme.surface
                                    )
                                )
                            },
                            bottomBar = {
                                NavigationBar(
                                    containerColor = MaterialTheme.colorScheme.surface,
                                    modifier = Modifier.testTag("bottom_nav_bar")
                                ) {
                                    NavigationBarItem(
                                        selected = selectedTab == 0,
                                        onClick = { selectedTab = 0 },
                                        icon = {
                                            Icon(
                                                imageVector = if (selectedTab == 0) Icons.Default.LocalOffer else Icons.Outlined.LocalOffer,
                                                contentDescription = "Explore Deals"
                                            )
                                        },
                                        label = { Text("Compare Deals") },
                                        colors = NavigationBarItemDefaults.colors(
                                            indicatorColor = MaterialTheme.colorScheme.primaryContainer
                                        ),
                                        modifier = Modifier.testTag("nav_explore_tab")
                                    )

                                    NavigationBarItem(
                                        selected = selectedTab == 1,
                                        onClick = { selectedTab = 1 },
                                        icon = {
                                            BadgedBox(
                                                badge = {
                                                    if (favoriteCount > 0) {
                                                        Badge {
                                                            Text(favoriteCount.toString())
                                                        }
                                                    }
                                                }
                                            ) {
                                                Icon(
                                                    imageVector = if (selectedTab == 1) Icons.Default.Favorite else Icons.Outlined.FavoriteBorder,
                                                    contentDescription = "Wishlist"
                                                )
                                            }
                                        },
                                        label = { Text("Wishlist") },
                                        colors = NavigationBarItemDefaults.colors(
                                            indicatorColor = MaterialTheme.colorScheme.primaryContainer
                                        ),
                                        modifier = Modifier.testTag("nav_wishlist_tab")
                                    )

                                    NavigationBarItem(
                                        selected = selectedTab == 2,
                                        onClick = { selectedTab = 2 },
                                        icon = {
                                            BadgedBox(
                                                badge = {
                                                    if (trackedCount > 0) {
                                                        Badge {
                                                            Text(trackedCount.toString())
                                                        }
                                                    }
                                                }
                                            ) {
                                                Icon(
                                                    imageVector = if (selectedTab == 2) Icons.Default.NotificationsActive else Icons.Outlined.NotificationsNone,
                                                    contentDescription = "Price Alerts"
                                                )
                                            }
                                        },
                                        label = { Text("Price Alerts") },
                                        colors = NavigationBarItemDefaults.colors(
                                            indicatorColor = MaterialTheme.colorScheme.primaryContainer
                                        ),
                                        modifier = Modifier.testTag("nav_alerts_tab")
                                    )
                                }
                            },
                            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
                            modifier = Modifier.fillMaxSize()
                        ) { innerPadding ->
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(innerPadding)
                            ) {
                                when (selectedTab) {
                                    0 -> {
                                        DealsExploreScreen(
                                            products = products,
                                            selectedCategory = uiState.selectedCategory,
                                            searchQuery = uiState.searchQuery,
                                            isScanning = uiState.isScanning,
                                            scanningStatusText = uiState.scanningStatusText,
                                            sortOption = uiState.sortOption,
                                            selectedCountry = uiState.selectedCountry,
                                            onCountryClick = { viewModel.toggleCountrySelector(true) },
                                            onCategorySelected = { viewModel.selectCategory(it) },
                                            onSearchQueryChange = { viewModel.updateSearchQuery(it) },
                                            onSearchTriggered = { viewModel.performRealtimeSearch(it) },
                                            onSortOptionChanged = { viewModel.setSortOption(it) },
                                            onProductClick = { viewModel.selectProduct(it) },
                                            onSetAlertClick = { viewModel.openPriceAlert(it) },
                                            favoriteIds = favoriteIds,
                                            onToggleFavorite = { viewModel.toggleFavorite(it) },
                                            recentSearches = recentSearches,
                                            onRemoveSearch = { viewModel.removeRecentSearch(it) },
                                            onClearSearches = { viewModel.clearSearchHistory() }
                                        )
                                    }
                                    1 -> {
                                        WishlistScreen(
                                            wishlistItems = favoriteProducts,
                                            onItemClick = { id ->
                                                val product = dealRepository.getProductById(id)
                                                if (product != null) {
                                                    viewModel.selectProduct(product)
                                                }
                                            },
                                            onRemoveClick = { id -> viewModel.removeFavorite(id) },
                                            onSetAlertClick = { fav ->
                                                val product = dealRepository.getProductById(fav.id)
                                                if (product != null) {
                                                    viewModel.openPriceAlert(product)
                                                }
                                            },
                                            onExploreDealsClick = { selectedTab = 0 }
                                        )
                                    }
                                    else -> {
                                        TrackedAlertsScreen(
                                            trackedItems = trackedProducts,
                                            onItemClick = { id ->
                                                val product = dealRepository.getProductById(id)
                                                if (product != null) {
                                                    viewModel.selectProduct(product)
                                                }
                                            },
                                            onUntrackClick = { id -> viewModel.untrackProduct(id) },
                                            onSimulateDropClick = { viewModel.simulateLivePriceDrop() }
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Satisfying App Opening Style & Splash Overlay
                    AnimatedVisibility(
                        visible = uiState.isOpeningIntroVisible,
                        enter = fadeIn(),
                        exit = fadeOut()
                    ) {
                        AppOpeningSplash(
                            selectedCountry = uiState.selectedCountry,
                            onExploreClick = { viewModel.dismissOpeningIntro() },
                            onChangeCountryClick = { viewModel.toggleCountrySelector(true) }
                        )
                    }

                    // Country Selection Bottom Sheet
                    if (uiState.showCountrySelector) {
                        CountrySelectorBottomSheet(
                            countries = viewModel.supportedCountries,
                            selectedCountry = uiState.selectedCountry,
                            onCountrySelected = { country ->
                                viewModel.selectCountry(country)
                            },
                            onDismiss = { viewModel.toggleCountrySelector(false) }
                        )
                    }

                    // Price Alert Dialog
                    if (uiState.showPriceAlertDialog && uiState.activeTrackedAlertProduct != null) {
                        SetPriceAlertDialog(
                            product = uiState.activeTrackedAlertProduct!!,
                            onDismiss = { viewModel.dismissPriceAlertDialog() },
                            onConfirm = { targetPrice ->
                                viewModel.trackProductAlert(uiState.activeTrackedAlertProduct!!, targetPrice)
                            }
                        )
                    }

                    // User Settings Menu Bottom Sheet (Theme & Accent Color)
                    if (showSettingsSheet) {
                        SettingsBottomSheet(
                            currentThemeMode = currentThemeMode,
                            currentAccent = currentAccent,
                            onThemeModeSelected = { themePreferencesManager.setThemeMode(it) },
                            onAccentSelected = { themePreferencesManager.setAccentColor(it) },
                            onDismiss = { showSettingsSheet = false }
                        )
                    }
                }
            }
        }
    }
}

