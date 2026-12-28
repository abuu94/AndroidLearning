package com.abubakaryussuf.androidlearning.feature.catalog

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import coil.compose.AsyncImage
import com.abubakaryussuf.androidlearning.core.common.AppResult
import com.abubakaryussuf.androidlearning.core.common.CurrencyFormatter
import com.abubakaryussuf.androidlearning.core.designsystem.*
import com.abubakaryussuf.androidlearning.data.repository.CartRepository
import com.abubakaryussuf.androidlearning.data.repository.CatalogRepository
import com.abubakaryussuf.androidlearning.data.repository.WishlistRepository
import com.abubakaryussuf.androidlearning.domain.model.Category
import com.abubakaryussuf.androidlearning.domain.model.Product
import com.abubakaryussuf.androidlearning.ui.theme.ErrorColor
import com.abubakaryussuf.androidlearning.ui.theme.SuccessColor
import com.abubakaryussuf.androidlearning.ui.theme.WarningColor
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

@Composable
fun CategoriesScreen(
    catalogRepository: CatalogRepository,
    onCategoryClick: (String, String) -> Unit,
    onBack: () -> Unit,
) {
    var loading by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf<String?>(null) }
    var categories by remember { mutableStateOf<List<Category>>(emptyList()) }

    LaunchedEffect(Unit) {
        when (val res = catalogRepository.getCategories()) {
            is AppResult.Success -> { categories = res.data; loading = false }
            is AppResult.Error -> { error = res.message; loading = false }
        }
    }

    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        ShopTopBar("Categories", onBack = onBack)
        when {
            loading -> LoadingState()
            error != null -> ErrorState(error!!, onRetry = {})
            else -> LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                items(categories) { cat ->
                    ElevatedCard(
                        onClick = { onCategoryClick(cat.slug, cat.name) },
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier.padding(18.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(50.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(MaterialTheme.colorScheme.primaryContainer),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(Icons.Default.Category, null, tint = MaterialTheme.colorScheme.primary)
                            }
                            Spacer(Modifier.width(14.dp))
                            Column(Modifier.weight(1f)) {
                                Text(cat.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                if (cat.description.isNotBlank()) {
                                    Text(cat.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 2)
                                }
                            }
                            Text("${cat.productCount}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ProductListingScreen(
    title: String,
    categorySlug: String?,
    catalogRepository: CatalogRepository,
    onProductClick: (String) -> Unit,
    onBack: () -> Unit,
) {
    var loading by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf<String?>(null) }
    var products by remember { mutableStateOf<List<Product>>(emptyList()) }
    var ordering by remember { mutableStateOf<String?>(null) }
    var onSaleOnly by remember { mutableStateOf(false) }

    LaunchedEffect(categorySlug, ordering, onSaleOnly) {
        loading = true
        when (
            val res = catalogRepository.getProducts(
                category = categorySlug,
                ordering = ordering,
                onSale = if (onSaleOnly) true else null,
            )
        ) {
            is AppResult.Success -> { products = res.data; error = null }
            is AppResult.Error -> error = res.message
        }
        loading = false
    }

    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        ShopTopBar(title, onBack = onBack)
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            item {
                FilterChip(
                    selected = onSaleOnly,
                    onClick = { onSaleOnly = !onSaleOnly },
                    label = { Text("On Sale") },
                )
            }
            item {
                FilterChip(
                    selected = ordering == "price",
                    onClick = { ordering = if (ordering == "price") null else "price" },
                    label = { Text("Price: Low→High") },
                )
            }
            item {
                FilterChip(
                    selected = ordering == "-price",
                    onClick = { ordering = if (ordering == "-price") null else "-price" },
                    label = { Text("Price: High→Low") },
                )
            }
        }
        when {
            loading -> LoadingState()
            error != null -> ErrorState(error!!, onRetry = { ordering = ordering })
            products.isEmpty() -> EmptyState(Icons.Default.SearchOff, "No products found", "Try changing your filter criteria.")
            else -> LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                items(products.chunked(2)) { pair ->
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        pair.forEach { p ->
                            ProductCard(p, onClick = { onProductClick(p.id) }, modifier = Modifier.weight(1f))
                        }
                        if (pair.size == 1) Spacer(Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

@Composable
fun SearchScreen(
    catalogRepository: CatalogRepository,
    onProductClick: (String) -> Unit,
    onBack: () -> Unit,
) {
    var query by remember { mutableStateOf("") }
    var loading by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var results by remember { mutableStateOf<List<Product>>(emptyList()) }
    var searched by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    fun executeSearch() {
        scope.launch {
            loading = true; searched = true; error = null
            when (val res = catalogRepository.getProducts(search = query)) {
                is AppResult.Success -> results = res.data
                is AppResult.Error -> error = res.message
            }
            loading = false
        }
    }

    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        ShopTopBar("Search Products", onBack = onBack)
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text("Headphones, sneakers, SKU...") },
                leadingIcon = { Icon(Icons.Default.Search, null) },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.weight(1f),
            )
            Button(
                onClick = ::executeSearch,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.height(54.dp),
            ) { Text("Go") }
        }
        when {
            loading -> LoadingState(message = "Searching...")
            error != null -> ErrorState(error!!, onRetry = ::executeSearch)
            searched && results.isEmpty() -> EmptyState(Icons.Default.SearchOff, "No matches", "No products matched '$query'.")
            !searched -> EmptyState(Icons.Default.Search, "Find what you need", "Search by product name, brand, category, or SKU.")
            else -> LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                items(results.chunked(2)) { pair ->
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        pair.forEach { p ->
                            ProductCard(p, onClick = { onProductClick(p.id) }, modifier = Modifier.weight(1f))
                        }
                        if (pair.size == 1) Spacer(Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

data class ProductDetailUiState(
    val isLoading: Boolean = true,
    val error: String? = null,
    val product: Product? = null,
    val isFavorite: Boolean = false,
    val quantity: Int = 1,
    val isMutating: Boolean = false,
    val message: String? = null,
)

class ProductDetailViewModel(
    private val productId: String,
    private val catalogRepository: CatalogRepository,
    private val cartRepository: CartRepository,
    private val wishlistRepository: WishlistRepository,
) : ViewModel() {
    private val _uiState = MutableStateFlow(ProductDetailUiState())
    val uiState: StateFlow<ProductDetailUiState> = _uiState.asStateFlow()

    init { load() }

    fun load() {
        viewModelScope.launch {
            _uiState.value = ProductDetailUiState(isLoading = true)
            when (val res = catalogRepository.getProductDetail(productId)) {
                is AppResult.Success -> {
                    val fav = (wishlistRepository.isFavorite(res.data.id) as? AppResult.Success)?.data ?: false
                    _uiState.value = ProductDetailUiState(isLoading = false, product = res.data, isFavorite = fav)
                }
                is AppResult.Error -> _uiState.value = ProductDetailUiState(isLoading = false, error = res.message)
            }
        }
    }

    fun updateQty(delta: Int) {
        val current = _uiState.value
        val max = current.product?.availableQuantity?.coerceAtLeast(1) ?: 1
        _uiState.value = current.copy(quantity = (current.quantity + delta).coerceIn(1, max))
    }

    fun toggleFavorite() {
        val p = _uiState.value.product ?: return
        viewModelScope.launch {
            val currentlyFav = _uiState.value.isFavorite
            val res = if (currentlyFav) wishlistRepository.remove(p.id) else wishlistRepository.add(p.id)
            when (res) {
                is AppResult.Success -> _uiState.value = _uiState.value.copy(
                    isFavorite = !currentlyFav,
                    message = if (currentlyFav) "Removed from favorites" else "Added to favorites",
                )
                is AppResult.Error -> _uiState.value = _uiState.value.copy(message = res.message)
            }
        }
    }

    fun addToCart() {
        val p = _uiState.value.product ?: return
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isMutating = true)
            when (val res = cartRepository.addItem(p.id, _uiState.value.quantity)) {
                is AppResult.Success -> _uiState.value = _uiState.value.copy(
                    isMutating = false,
                    message = "Added ${_uiState.value.quantity} item(s) to cart",
                )
                is AppResult.Error -> _uiState.value = _uiState.value.copy(isMutating = false, message = res.message)
            }
        }
    }

    fun consumeMessage() {
        _uiState.value = _uiState.value.copy(message = null)
    }
}

@Composable
fun ProductDetailScreen(
    viewModel: ProductDetailViewModel,
    onBack: () -> Unit,
    onGoToCart: () -> Unit,
) {
    val state by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(state.message) {
        state.message?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.consumeMessage()
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            ShopTopBar(
                title = "Product Details",
                onBack = onBack,
                actions = {
                    IconButton(onClick = viewModel::toggleFavorite) {
                        Icon(
                            if (state.isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                            contentDescription = "Favorite",
                            tint = if (state.isFavorite) ErrorColor else MaterialTheme.colorScheme.onSurface,
                        )
                    }
                    IconButton(onClick = onGoToCart) {
                        Icon(Icons.Default.ShoppingCart, contentDescription = "Cart")
                    }
                },
            )
        },
        bottomBar = {
            val product = state.product
            if (product != null) {
                Surface(shadowElevation = 8.dp, color = MaterialTheme.colorScheme.surface) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(MaterialTheme.colorScheme.surfaceVariant),
                        ) {
                            IconButton(onClick = { viewModel.updateQty(-1) }) { Icon(Icons.Default.Remove, null) }
                            Text("${state.quantity}", fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 6.dp))
                            IconButton(onClick = { viewModel.updateQty(1) }) { Icon(Icons.Default.Add, null) }
                        }
                        Button(
                            onClick = viewModel::addToCart,
                            enabled = product.isInStock && !state.isMutating,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f).height(50.dp),
                        ) {
                            Icon(Icons.Default.AddShoppingCart, null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(if (product.isInStock) "Add to Cart" else "Out of Stock", fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }
        },
    ) { padding ->
        when {
            state.isLoading -> LoadingState(Modifier.padding(padding))
            state.error != null -> ErrorState(state.error!!, onRetry = viewModel::load, modifier = Modifier.padding(padding))
            state.product != null -> {
                val p = state.product!!
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding)
                        .verticalScroll(rememberScrollState()),
                ) {
                    Box(
                        modifier = Modifier.fillMaxWidth().height(290.dp).background(MaterialTheme.colorScheme.surfaceVariant),
                        contentAlignment = Alignment.Center,
                    ) {
                        if (!p.primaryImageUrl.isNullOrBlank()) {
                            AsyncImage(
                                model = p.primaryImageUrl,
                                contentDescription = p.name,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize(),
                            )
                        } else {
                            Icon(Icons.Default.ShoppingBag, null, modifier = Modifier.size(72.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(0.4f))
                        }
                        if (p.isOnSale && p.discountPercent > 0) {
                            Surface(color = ErrorColor, shape = RoundedCornerShape(8.dp), modifier = Modifier.align(Alignment.TopStart).padding(16.dp)) {
                                Text("SAVE ${p.discountPercent}%", color = Color.White, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp))
                            }
                        }
                    }
                    Column(modifier = Modifier.padding(18.dp)) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                "${p.brand} • ${p.categoryName}",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary,
                            )
                            Surface(
                                color = (if (p.isInStock) SuccessColor else ErrorColor).copy(alpha = 0.14f),
                                shape = RoundedCornerShape(50),
                            ) {
                                Text(
                                    if (p.isInStock) "${p.availableQuantity} in stock" else "Out of stock",
                                    color = if (p.isInStock) SuccessColor else ErrorColor,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                )
                            }
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(p.name, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(6.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Star, null, tint = WarningColor, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("${p.rating}  (${p.reviewCount} reviews)  •  SKU: ${p.sku}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Spacer(Modifier.height(14.dp))
                        Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text(
                                CurrencyFormatter.format(p.effectivePrice),
                                style = MaterialTheme.typography.headlineMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = MaterialTheme.colorScheme.primary,
                            )
                            if (p.isOnSale) {
                                Text(
                                    CurrencyFormatter.format(p.price),
                                    style = MaterialTheme.typography.titleMedium,
                                    textDecoration = TextDecoration.LineThrough,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                        HorizontalDivider(modifier = Modifier.padding(vertical = 16.dp))
                        Text("Description", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(6.dp))
                        Text(p.description, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
    }
}
