package com.abubakaryussuf.androidlearning.feature.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.abubakaryussuf.androidlearning.core.common.AppResult
import com.abubakaryussuf.androidlearning.core.designsystem.*
import com.abubakaryussuf.androidlearning.data.repository.CatalogRepository
import com.abubakaryussuf.androidlearning.data.repository.NotificationRepository
import com.abubakaryussuf.androidlearning.domain.model.Category
import com.abubakaryussuf.androidlearning.domain.model.Product
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class HomeUiState(
    val isLoading: Boolean = true,
    val error: String? = null,
    val categories: List<Category> = emptyList(),
    val featured: List<Product> = emptyList(),
    val newArrivals: List<Product> = emptyList(),
    val unreadNotifications: Int = 0,
)

class HomeViewModel(
    private val catalogRepository: CatalogRepository,
    private val notificationRepository: NotificationRepository,
) : ViewModel() {
    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    init {
        load()
    }

    fun load() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            val catsDeferred = async { catalogRepository.getCategories() }
            val featDeferred = async { catalogRepository.getFeaturedProducts() }
            val newDeferred = async { catalogRepository.getNewArrivals() }
            val unreadDeferred = async { notificationRepository.getUnreadCount() }

            val cats = catsDeferred.await()
            val feat = featDeferred.await()
            val arrivals = newDeferred.await()
            val unread = (unreadDeferred.await() as? AppResult.Success)?.data ?: 0

            val error = listOf(cats, feat, arrivals).filterIsInstance<AppResult.Error>().firstOrNull()?.message
            if (error != null && cats is AppResult.Error && feat is AppResult.Error) {
                _uiState.value = HomeUiState(isLoading = false, error = error)
            } else {
                _uiState.value = HomeUiState(
                    isLoading = false,
                    categories = (cats as? AppResult.Success)?.data.orEmpty(),
                    featured = (feat as? AppResult.Success)?.data.orEmpty(),
                    newArrivals = (arrivals as? AppResult.Success)?.data.orEmpty(),
                    unreadNotifications = unread,
                )
            }
        }
    }
}

@Composable
fun HomeScreen(
    viewModel: HomeViewModel,
    onProductClick: (String) -> Unit,
    onCategoryClick: (String, String) -> Unit,
    onSearchClick: () -> Unit,
    onSeeAllCategories: () -> Unit,
    onSeeAllProducts: () -> Unit,
    onNotificationsClick: () -> Unit,
) {
    val state by viewModel.uiState.collectAsState()

    Column(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        // Header bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.surface)
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column {
                Text("ShopLocal", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.primary)
                Text("Same-day delivery across Dar & beyond", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            BadgedBox(
                badge = {
                    if (state.unreadNotifications > 0) {
                        Badge { Text(state.unreadNotifications.toString()) }
                    }
                }
            ) {
                IconButton(onClick = onNotificationsClick) {
                    Icon(Icons.Default.Notifications, contentDescription = "Notifications")
                }
            }
        }

        when {
            state.isLoading -> LoadingState(message = "Loading catalog...")
            state.error != null -> ErrorState(message = state.error!!, onRetry = viewModel::load)
            else -> LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = 24.dp),
            ) {
                // Search shortcut bar
                item {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                            .clickable(onClick = onSearchClick),
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 13.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(Icons.Default.Search, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                            Spacer(Modifier.width(10.dp))
                            Text("Search products, brands, SKU...", color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }

                // Promotional Hero Banner
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                            .clip(RoundedCornerShape(20.dp))
                            .background(
                                Brush.horizontalGradient(
                                    listOf(MaterialTheme.colorScheme.primary, Color(0xFF0284C7))
                                )
                            )
                            .clickable(onClick = onSeeAllProducts)
                            .padding(20.dp),
                    ) {
                        Column(modifier = Modifier.fillMaxWidth(0.75f)) {
                            Surface(color = Color.White.copy(alpha = 0.2f), shape = RoundedCornerShape(50)) {
                                Text(
                                    "SEASON DEALS",
                                    color = Color.White,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                )
                            }
                            Spacer(Modifier.height(10.dp))
                            Text(
                                "Up to 25% Off Electronics & Essentials",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White,
                            )
                            Spacer(Modifier.height(6.dp))
                            Text(
                                "Pay securely via Mobile Money or COD.",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.9f),
                            )
                        }
                    }
                    Spacer(Modifier.height(14.dp))
                }

                // Categories row
                item {
                    SectionHeader("Categories", actionLabel = "See All", onAction = onSeeAllCategories)
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        items(state.categories) { cat ->
                            ElevatedCard(
                                onClick = { onCategoryClick(cat.slug, cat.name) },
                                shape = RoundedCornerShape(14.dp),
                                colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface),
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Icon(Icons.Default.Category, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(8.dp))
                                    Column {
                                        Text(cat.name, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                                        Text("${cat.productCount} items", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                }
                            }
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                }

                // Featured products horizontal / grid rows
                if (state.featured.isNotEmpty()) {
                    item { SectionHeader("Featured Picks", actionLabel = "View All", onAction = onSeeAllProducts) }
                    items(state.featured.chunked(2)) { pair ->
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            pair.forEach { product ->
                                ProductCard(
                                    product = product,
                                    onClick = { onProductClick(product.id) },
                                    modifier = Modifier.weight(1f),
                                )
                            }
                            if (pair.size == 1) Spacer(Modifier.weight(1f))
                        }
                    }
                }

                // New arrivals
                if (state.newArrivals.isNotEmpty()) {
                    item {
                        Spacer(Modifier.height(8.dp))
                        SectionHeader("New Arrivals", actionLabel = "Explore", onAction = onSeeAllProducts)
                    }
                    items(state.newArrivals.chunked(2)) { pair ->
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            pair.forEach { product ->
                                ProductCard(
                                    product = product,
                                    onClick = { onProductClick(product.id) },
                                    modifier = Modifier.weight(1f),
                                )
                            }
                            if (pair.size == 1) Spacer(Modifier.weight(1f))
                        }
                    }
                }
            }
        }
    }
}
