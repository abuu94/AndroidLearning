package com.abubakaryussuf.androidlearning.feature.cart

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import coil.compose.AsyncImage
import com.abubakaryussuf.androidlearning.core.common.AppResult
import com.abubakaryussuf.androidlearning.core.common.CurrencyFormatter
import com.abubakaryussuf.androidlearning.core.designsystem.*
import com.abubakaryussuf.androidlearning.data.repository.CartRepository
import com.abubakaryussuf.androidlearning.data.repository.WishlistRepository
import com.abubakaryussuf.androidlearning.domain.model.Cart
import com.abubakaryussuf.androidlearning.domain.model.Product
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class CartUiState(
    val isLoading: Boolean = true,
    val error: String? = null,
    val cart: Cart? = null,
    val message: String? = null,
)

class CartViewModel(private val cartRepository: CartRepository) : ViewModel() {
    private val _uiState = MutableStateFlow(CartUiState())
    val uiState: StateFlow<CartUiState> = _uiState.asStateFlow()

    fun load() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            when (val res = cartRepository.getCart()) {
                is AppResult.Success -> _uiState.value = CartUiState(isLoading = false, cart = res.data)
                is AppResult.Error -> _uiState.value = CartUiState(isLoading = false, error = res.message)
            }
        }
    }

    fun updateQuantity(itemId: String, newQty: Int) {
        viewModelScope.launch {
            when (val res = cartRepository.updateItem(itemId, newQty)) {
                is AppResult.Success -> _uiState.value = _uiState.value.copy(cart = res.data)
                is AppResult.Error -> _uiState.value = _uiState.value.copy(message = res.message)
            }
        }
    }

    fun removeItem(itemId: String) {
        viewModelScope.launch {
            when (val res = cartRepository.removeItem(itemId)) {
                is AppResult.Success -> _uiState.value = _uiState.value.copy(cart = res.data, message = "Item removed")
                is AppResult.Error -> _uiState.value = _uiState.value.copy(message = res.message)
            }
        }
    }

    fun clearCart() {
        viewModelScope.launch {
            when (val res = cartRepository.clearCart()) {
                is AppResult.Success -> _uiState.value = _uiState.value.copy(cart = res.data, message = "Cart cleared")
                is AppResult.Error -> _uiState.value = _uiState.value.copy(message = res.message)
            }
        }
    }

    fun consumeMessage() {
        _uiState.value = _uiState.value.copy(message = null)
    }
}

@Composable
fun CartScreen(
    viewModel: CartViewModel,
    onCheckoutClick: () -> Unit,
    onBrowseClick: () -> Unit,
) {
    val state by viewModel.uiState.collectAsState()
    val snackbar = remember { SnackbarHostState() }

    LaunchedEffect(Unit) { viewModel.load() }
    LaunchedEffect(state.message) {
        state.message?.let { snackbar.showSnackbar(it); viewModel.consumeMessage() }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbar) },
        topBar = {
            ShopTopBar(
                title = "Shopping Cart",
                actions = {
                    if (state.cart?.items?.isNotEmpty() == true) {
                        TextButton(onClick = viewModel::clearCart) { Text("Clear") }
                    }
                },
            )
        },
        bottomBar = {
            val cart = state.cart
            if (cart != null && cart.items.isNotEmpty()) {
                Surface(shadowElevation = 8.dp, color = MaterialTheme.colorScheme.surface) {
                    Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Subtotal (${cart.totalItems} items)", color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(CurrencyFormatter.format(cart.subtotal, cart.currency), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        }
                        Spacer(Modifier.height(10.dp))
                        Button(
                            onClick = onCheckoutClick,
                            modifier = Modifier.fillMaxWidth().height(52.dp),
                            shape = RoundedCornerShape(12.dp),
                        ) {
                            Text("Proceed to Checkout", fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }
        },
    ) { padding ->
        when {
            state.isLoading -> LoadingState(Modifier.padding(padding))
            state.error != null -> ErrorState(state.error!!, onRetry = viewModel::load, modifier = Modifier.padding(padding))
            state.cart?.items.isNullOrEmpty() -> EmptyState(
                icon = Icons.Default.ShoppingCart,
                title = "Your cart is empty",
                subtitle = "Add products to start your order.",
                actionLabel = "Browse Products",
                onAction = onBrowseClick,
                modifier = Modifier.padding(padding),
            )
            else -> LazyColumn(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                items(state.cart!!.items, key = { it.id }) { item ->
                    ElevatedCard(shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
                        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier.size(74.dp).clip(RoundedCornerShape(10.dp)).background(MaterialTheme.colorScheme.surfaceVariant),
                                contentAlignment = Alignment.Center,
                            ) {
                                if (!item.imageUrl.isNullOrBlank()) {
                                    AsyncImage(model = item.imageUrl, contentDescription = item.productName, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
                                } else {
                                    Icon(Icons.Default.ShoppingBag, null)
                                }
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(Modifier.weight(1f)) {
                                Text(item.productName, fontWeight = FontWeight.SemiBold, maxLines = 2)
                                Text(CurrencyFormatter.format(item.unitPrice), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                                Spacer(Modifier.height(6.dp))
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    IconButton(onClick = { viewModel.updateQuantity(item.id, item.quantity - 1) }, modifier = Modifier.size(32.dp)) {
                                        Icon(Icons.Default.RemoveCircleOutline, null, modifier = Modifier.size(20.dp))
                                    }
                                    Text("${item.quantity}", fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 8.dp))
                                    IconButton(onClick = { viewModel.updateQuantity(item.id, item.quantity + 1) }, modifier = Modifier.size(32.dp)) {
                                        Icon(Icons.Default.AddCircleOutline, null, modifier = Modifier.size(20.dp))
                                    }
                                    Spacer(Modifier.weight(1f))
                                    Text(CurrencyFormatter.format(item.lineTotal), fontWeight = FontWeight.Bold)
                                }
                            }
                            IconButton(onClick = { viewModel.removeItem(item.id) }) {
                                Icon(Icons.Default.DeleteOutline, contentDescription = "Remove", tint = MaterialTheme.colorScheme.error)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun FavoritesScreen(
    wishlistRepository: WishlistRepository,
    onProductClick: (String) -> Unit,
    onBrowseClick: () -> Unit,
) {
    var loading by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf<String?>(null) }
    var items by remember { mutableStateOf<List<Product>>(emptyList()) }
    val scope = rememberCoroutineScope()

    fun refresh() {
        scope.launch {
            loading = true; error = null
            when (val res = wishlistRepository.getWishlist()) {
                is AppResult.Success -> items = res.data
                is AppResult.Error -> error = res.message
            }
            loading = false
        }
    }

    LaunchedEffect(Unit) { refresh() }

    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        ShopTopBar("Favorites")
        when {
            loading -> LoadingState()
            error != null -> ErrorState(error!!, onRetry = ::refresh)
            items.isEmpty() -> EmptyState(
                Icons.Default.FavoriteBorder,
                "No favorites yet",
                "Tap the heart icon on any product to save it here.",
                actionLabel = "Explore Catalog",
                onAction = onBrowseClick,
            )
            else -> LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                items(items.chunked(2)) { pair ->
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        pair.forEach { product ->
                            Column(modifier = Modifier.weight(1f)) {
                                ProductCard(product, onClick = { onProductClick(product.id) })
                                TextButton(
                                    onClick = {
                                        scope.launch {
                                            wishlistRepository.remove(product.id)
                                            refresh()
                                        }
                                    },
                                    modifier = Modifier.align(Alignment.End),
                                ) { Text("Remove") }
                            }
                        }
                        if (pair.size == 1) Spacer(Modifier.weight(1f))
                    }
                }
            }
        }
    }
}
