package com.abubakaryussuf.androidlearning.core.navigation

import android.net.Uri
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.abubakaryussuf.androidlearning.di.AppContainer
import com.abubakaryussuf.androidlearning.feature.addresses.AddressListScreen
import com.abubakaryussuf.androidlearning.feature.auth.*
import com.abubakaryussuf.androidlearning.feature.cart.CartScreen
import com.abubakaryussuf.androidlearning.feature.cart.CartViewModel
import com.abubakaryussuf.androidlearning.feature.cart.FavoritesScreen
import com.abubakaryussuf.androidlearning.feature.catalog.*
import com.abubakaryussuf.androidlearning.feature.checkout.*
import com.abubakaryussuf.androidlearning.feature.home.HomeScreen
import com.abubakaryussuf.androidlearning.feature.home.HomeViewModel
import com.abubakaryussuf.androidlearning.feature.orders.*
import com.abubakaryussuf.androidlearning.feature.profile.*
import com.abubakaryussuf.androidlearning.feature.health.HealthCheckScreen
import com.abubakaryussuf.androidlearning.feature.health.HealthCheckViewModel

object Routes {
    const val HEALTH_CHECK = "health_check"
    const val SPLASH = "splash"
    const val ONBOARDING = "onboarding"
    const val LOGIN = "login"
    const val REGISTER = "register"
    const val FORGOT_PASSWORD = "forgot_password"
    const val HOME = "home"
    const val CATEGORIES = "categories"
    const val PRODUCTS = "products?slug={slug}&title={title}"
    const val SEARCH = "search"
    const val PRODUCT_DETAIL = "product/{productId}"
    const val FAVORITES = "favorites"
    const val CART = "cart"
    const val ADDRESSES = "addresses"
    const val CHECKOUT = "checkout"
    const val PAYMENT = "payment/{orderId}?method={method}&phone={phone}"
    const val ORDER_CONFIRMATION = "order_confirmation/{orderId}"
    const val ORDERS = "orders"
    const val ORDER_DETAIL = "order/{orderId}"
    const val DELIVERY_TRACKING = "delivery/{orderId}"
    const val NOTIFICATIONS = "notifications"
    const val PROFILE = "profile"
    const val SETTINGS = "settings"

    fun products(slug: String? = null, title: String = "All Products"): String {
        val encodedTitle = Uri.encode(title)
        return "products?slug=${slug.orEmpty()}&title=$encodedTitle"
    }

    fun productDetail(productId: String) = "product/$productId"
    fun payment(orderId: String, method: String, phone: String = "") =
        "payment/$orderId?method=${Uri.encode(method)}&phone=${Uri.encode(phone)}"
    fun orderConfirmation(orderId: String) = "order_confirmation/$orderId"
    fun orderDetail(orderId: String) = "order/$orderId"
    fun deliveryTracking(orderId: String) = "delivery/$orderId"
}

private data class BottomNavTab(val route: String, val label: String, val icon: ImageVector)

private val bottomTabs = listOf(
    BottomNavTab(Routes.HOME, "Home", Icons.Default.Home),
    BottomNavTab(Routes.FAVORITES, "Favorites", Icons.Default.Favorite),
    BottomNavTab(Routes.CART, "Cart", Icons.Default.ShoppingCart),
    BottomNavTab(Routes.ORDERS, "Orders", Icons.Default.ReceiptLong),
    BottomNavTab(Routes.PROFILE, "Profile", Icons.Default.Person),
)

@Composable
fun ShopNavHost(container: AppContainer) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val showBottomBar = currentRoute in bottomTabs.map { it.route }

    val healthFactory = remember {
        viewModelFactory {
            initializer {
                HealthCheckViewModel(container.healthRepository)
            }
        }
    }

    val authFactory = remember {
        viewModelFactory {
            initializer { AuthViewModel(container.authRepository, container.sessionStore) }
        }
    }
    val homeFactory = remember {
        viewModelFactory {
            initializer { HomeViewModel(container.catalogRepository, container.notificationRepository) }
        }
    }
    val cartFactory = remember {
        viewModelFactory {
            initializer { CartViewModel(container.cartRepository) }
        }
    }

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                NavigationBar {
                    bottomTabs.forEach { tab ->
                        NavigationBarItem(
                            selected = currentRoute == tab.route,
                            onClick = {
                                if (currentRoute != tab.route) {
                                    navController.navigate(tab.route) {
                                        popUpTo(Routes.HOME) { saveState = true }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                }
                            },
                            icon = { Icon(tab.icon, contentDescription = tab.label) },
                            label = { Text(tab.label) },
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Routes.SPLASH,
            modifier = Modifier.padding(innerPadding),
        ) {
            composable(Routes.SPLASH) {
                SplashScreen(
                    sessionStore = container.sessionStore,
                    onNavigateOnboarding = {
                        navController.navigate(Routes.ONBOARDING) { popUpTo(Routes.SPLASH) { inclusive = true } }
                    },
                    onNavigateLogin = {
                        navController.navigate(Routes.LOGIN) { popUpTo(Routes.SPLASH) { inclusive = true } }
                    },
                    onNavigateHome = {
                        navController.navigate(Routes.HOME) { popUpTo(Routes.SPLASH) { inclusive = true } }
                    },
                )
            }
            composable(Routes.ONBOARDING) {
                val vm: AuthViewModel = viewModel(factory = authFactory)
                OnboardingScreen(onFinish = {
                    vm.completeOnboarding {
                        navController.navigate(Routes.LOGIN) { popUpTo(Routes.ONBOARDING) { inclusive = true } }
                    }
                })
            }
            composable(Routes.LOGIN) {
                val vm: AuthViewModel = viewModel(factory = authFactory)
                LoginScreen(
                    viewModel = vm,
                    onLoginSuccess = {
                        navController.navigate(Routes.HOME) { popUpTo(Routes.LOGIN) { inclusive = true } }
                    },
                    onNavigateRegister = { navController.navigate(Routes.REGISTER) },
                    onNavigateForgotPassword = { navController.navigate(Routes.FORGOT_PASSWORD) },
                    onBrowseAsGuest = {
                        navController.navigate(Routes.HOME) { popUpTo(Routes.LOGIN) { inclusive = true } }
                    },
                )
            }
            composable(Routes.REGISTER) {
                val vm: AuthViewModel = viewModel(factory = authFactory)
                RegisterScreen(
                    viewModel = vm,
                    onRegisterSuccess = {
                        navController.navigate(Routes.HOME) { popUpTo(Routes.LOGIN) { inclusive = true } }
                    },
                    onBack = { navController.popBackStack() },
                )
            }
            composable(Routes.FORGOT_PASSWORD) {
                val vm: AuthViewModel = viewModel(factory = authFactory)
                ForgotPasswordScreen(viewModel = vm, onBack = { navController.popBackStack() })
            }
            composable(Routes.HOME) {
                val vm: HomeViewModel = viewModel(factory = homeFactory)
                HomeScreen(
                    viewModel = vm,
                    onProductClick = { navController.navigate(Routes.productDetail(it)) },
                    onCategoryClick = { slug, name -> navController.navigate(Routes.products(slug, name)) },
                    onSearchClick = { navController.navigate(Routes.SEARCH) },
                    onSeeAllCategories = { navController.navigate(Routes.CATEGORIES) },
                    onSeeAllProducts = { navController.navigate(Routes.products()) },
                    onNotificationsClick = { navController.navigate(Routes.NOTIFICATIONS) },
                )
            }
            composable(Routes.CATEGORIES) {
                CategoriesScreen(
                    catalogRepository = container.catalogRepository,
                    onCategoryClick = { slug, name -> navController.navigate(Routes.products(slug, name)) },
                    onBack = { navController.popBackStack() },
                )
            }
            composable(
                route = Routes.PRODUCTS,
                arguments = listOf(
                    navArgument("slug") { type = NavType.StringType; defaultValue = "" },
                    navArgument("title") { type = NavType.StringType; defaultValue = "All Products" },
                ),
            ) { entry ->
                val slug = entry.arguments?.getString("slug")?.takeIf { it.isNotBlank() }
                val title = entry.arguments?.getString("title") ?: "Products"
                ProductListingScreen(
                    title = title,
                    categorySlug = slug,
                    catalogRepository = container.catalogRepository,
                    onProductClick = { navController.navigate(Routes.productDetail(it)) },
                    onBack = { navController.popBackStack() },
                )
            }
            composable(Routes.SEARCH) {
                SearchScreen(
                    catalogRepository = container.catalogRepository,
                    onProductClick = { navController.navigate(Routes.productDetail(it)) },
                    onBack = { navController.popBackStack() },
                )
            }
            composable(
                route = Routes.PRODUCT_DETAIL,
                arguments = listOf(navArgument("productId") { type = NavType.StringType }),
            ) { entry ->
                val productId = entry.arguments?.getString("productId").orEmpty()
                val detailFactory = remember(productId) {
                    viewModelFactory {
                        initializer {
                            ProductDetailViewModel(
                                productId,
                                container.catalogRepository,
                                container.cartRepository,
                                container.wishlistRepository,
                            )
                        }
                    }
                }
                val vm: ProductDetailViewModel = viewModel(factory = detailFactory)
                ProductDetailScreen(
                    viewModel = vm,
                    onBack = { navController.popBackStack() },
                    onGoToCart = { navController.navigate(Routes.CART) },
                )
            }
            composable(Routes.FAVORITES) {
                FavoritesScreen(
                    wishlistRepository = container.wishlistRepository,
                    onProductClick = { navController.navigate(Routes.productDetail(it)) },
                    onBrowseClick = { navController.navigate(Routes.products()) },
                )
            }
            composable(Routes.CART) {
                val vm: CartViewModel = viewModel(factory = cartFactory)
                CartScreen(
                    viewModel = vm,
                    onCheckoutClick = { navController.navigate(Routes.CHECKOUT) },
                    onBrowseClick = { navController.navigate(Routes.products()) },
                )
            }
            composable(Routes.ADDRESSES) {
                AddressListScreen(
                    addressRepository = container.addressRepository,
                    onBack = { navController.popBackStack() },
                )
            }
            composable(Routes.CHECKOUT) {
                CheckoutScreen(
                    addressRepository = container.addressRepository,
                    orderRepository = container.orderRepository,
                    onManageAddresses = { navController.navigate(Routes.ADDRESSES) },
                    onOrderCreated = { orderId, method, phone ->
                        navController.navigate(Routes.payment(orderId, method, phone)) {
                            popUpTo(Routes.CART)
                        }
                    },
                    onBack = { navController.popBackStack() },
                )
            }
            composable(
                route = Routes.PAYMENT,
                arguments = listOf(
                    navArgument("orderId") { type = NavType.StringType },
                    navArgument("method") { type = NavType.StringType; defaultValue = "MOBILE_MONEY" },
                    navArgument("phone") { type = NavType.StringType; defaultValue = "" },
                ),
            ) { entry ->
                val orderId = entry.arguments?.getString("orderId").orEmpty()
                val method = entry.arguments?.getString("method") ?: "MOBILE_MONEY"
                val phone = entry.arguments?.getString("phone").orEmpty()
                PaymentScreen(
                    orderId = orderId,
                    paymentMethod = method,
                    initialPhone = phone,
                    paymentRepository = container.paymentRepository,
                    onPaymentComplete = { id ->
                        navController.navigate(Routes.orderConfirmation(id)) {
                            popUpTo(Routes.HOME)
                        }
                    },
                    onBack = { navController.popBackStack() },
                )
            }
            composable(
                route = Routes.ORDER_CONFIRMATION,
                arguments = listOf(navArgument("orderId") { type = NavType.StringType }),
            ) { entry ->
                val orderId = entry.arguments?.getString("orderId").orEmpty()
                OrderConfirmationScreen(
                    orderId = orderId,
                    onViewOrder = { id ->
                        navController.navigate(Routes.orderDetail(id)) {
                            popUpTo(Routes.HOME)
                        }
                    },
                    onContinueShopping = {
                        navController.navigate(Routes.HOME) { popUpTo(Routes.HOME) { inclusive = true } }
                    },
                )
            }
            composable(Routes.ORDERS) {
                OrderHistoryScreen(
                    orderRepository = container.orderRepository,
                    onOrderClick = { navController.navigate(Routes.orderDetail(it)) },
                    onBrowseClick = { navController.navigate(Routes.products()) },
                )
            }
            composable(
                route = Routes.ORDER_DETAIL,
                arguments = listOf(navArgument("orderId") { type = NavType.StringType }),
            ) { entry ->
                val orderId = entry.arguments?.getString("orderId").orEmpty()
                OrderDetailScreen(
                    orderId = orderId,
                    orderRepository = container.orderRepository,
                    onTrackDelivery = { navController.navigate(Routes.deliveryTracking(it)) },
                    onPayNow = { id, method -> navController.navigate(Routes.payment(id, method)) },
                    onBack = { navController.popBackStack() },
                )
            }
            composable(
                route = Routes.DELIVERY_TRACKING,
                arguments = listOf(navArgument("orderId") { type = NavType.StringType }),
            ) { entry ->
                val orderId = entry.arguments?.getString("orderId").orEmpty()
                DeliveryTrackingScreen(
                    orderId = orderId,
                    deliveryRepository = container.deliveryRepository,
                    onBack = { navController.popBackStack() },
                )
            }
            composable(Routes.NOTIFICATIONS) {
                NotificationsScreen(
                    notificationRepository = container.notificationRepository,
                    onBack = { navController.popBackStack() },
                )
            }
            composable(Routes.PROFILE) {
                ProfileScreen(
                    profileRepository = container.profileRepository,
                    authRepository = container.authRepository,
                    onManageAddresses = { navController.navigate(Routes.ADDRESSES) },
                    onNotificationsClick = { navController.navigate(Routes.NOTIFICATIONS) },
                    onSettingsClick = { navController.navigate(Routes.SETTINGS) },
                    onLoggedOut = {
                        navController.navigate(Routes.LOGIN) {
                            popUpTo(0) { inclusive = true }
                        }
                    },
                )
            }
            composable(Routes.HEALTH_CHECK) {
                val vm: HealthCheckViewModel = viewModel(factory = healthFactory)
                HealthCheckScreen(viewModel = vm)
            }
            composable(Routes.SETTINGS) {
                SettingsScreen(
                    sessionStore = container.sessionStore,
                    onBack = { navController.popBackStack() },
                    onHealthCheckClick = {
                        navController.navigate(Routes.HEALTH_CHECK)
                    },
                )
            }
        }
    }
}
