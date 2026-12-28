package com.abubakaryussuf.androidlearning.di

import android.content.Context
import com.abubakaryussuf.androidlearning.core.datastore.SessionStore
import com.abubakaryussuf.androidlearning.core.network.RetrofitFactory
import com.abubakaryussuf.androidlearning.core.network.ShopApiService
import com.abubakaryussuf.androidlearning.data.repository.*
import com.abubakaryussuf.androidlearning.data.repository.HealthRepository

/**
 * Lightweight manual dependency injection container (compatible with AGP 9.x built-in Kotlin
 * without requiring legacy kapt/KSP plugin overrides).
 */
class AppContainer(context: Context) {
    val sessionStore: SessionStore = SessionStore(context.applicationContext)
    val apiService: ShopApiService = RetrofitFactory.create(sessionStore)


    val healthRepository = HealthRepository(apiService)
    val authRepository = AuthRepository(apiService, sessionStore)
    val catalogRepository = CatalogRepository(apiService)
    val cartRepository = CartRepository(apiService)
    val wishlistRepository = WishlistRepository(apiService)
    val addressRepository = AddressRepository(apiService)
    val orderRepository = CheckoutAndOrderRepository(apiService)
    val paymentRepository = PaymentRepository(apiService)
    val deliveryRepository = DeliveryRepository(apiService)
    val notificationRepository = NotificationRepository(apiService)
    val profileRepository = ProfileRepository(apiService)
}
