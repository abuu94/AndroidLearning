package com.abubakaryussuf.androidlearning.data.repository

import com.abubakaryussuf.androidlearning.core.common.AppResult
import com.abubakaryussuf.androidlearning.core.common.safeApiCall
import com.abubakaryussuf.androidlearning.core.datastore.SessionStore
import com.abubakaryussuf.androidlearning.core.network.ShopApiService
import com.abubakaryussuf.androidlearning.data.mapper.toDomain
import com.abubakaryussuf.androidlearning.data.remote.dto.*
import com.abubakaryussuf.androidlearning.domain.model.*
import java.util.UUID

class HealthRepository(private val api: ShopApiService) {
    suspend fun checkHealth(): AppResult<HealthCheckResponseDto> = safeApiCall {
        api.healthCheck()
    }
}

class AuthRepository(
    private val api: ShopApiService,
    private val sessionStore: SessionStore,
) {
    suspend fun login(email: String, password: String): AppResult<UserDto?> = safeApiCall {
        val res = api.login(LoginRequestDto(email.trim(), password))
        sessionStore.saveTokens(res.access, res.refresh, email.trim())
        res.user
    }

    suspend fun register(
        firstName: String,
        lastName: String,
        email: String,
        phone: String,
        password: String,
        confirmPassword: String,
    ): AppResult<UserDto?> = safeApiCall {
        val res = api.register(
            RegisterRequestDto(
                email = email.trim(),
                password = password,
                passwordConfirm = confirmPassword,
                firstName = firstName.trim(),
                lastName = lastName.trim(),
                phoneNumber = phone.trim(),
            )
        )
        sessionStore.saveTokens(res.access, res.refresh, email.trim())
        res.user
    }

    suspend fun requestPasswordReset(email: String): AppResult<String> = safeApiCall {
        api.requestPasswordReset(PasswordResetRequestDto(email.trim())).detail
    }

    suspend fun logout() {
        val refresh = sessionStore.getRefreshTokenBlocking()
        if (!refresh.isNullOrBlank()) {
            try {
                api.logout(LogoutRequestDto(refresh))
            } catch (_: Exception) {
                // Always clear local session even if server unreachable
            }
        }
        sessionStore.clearTokens()
    }
}

class CatalogRepository(private val api: ShopApiService) {
    suspend fun getCategories(): AppResult<List<Category>> = safeApiCall {
        api.getCategories().results.map { it.toDomain() }
    }

    suspend fun getFeaturedProducts(): AppResult<List<Product>> = safeApiCall {
        api.getFeaturedProducts().map { it.toDomain() }
    }

    suspend fun getNewArrivals(): AppResult<List<Product>> = safeApiCall {
        api.getNewArrivals().map { it.toDomain() }
    }

    suspend fun getProducts(
        search: String? = null,
        category: String? = null,
        ordering: String? = null,
        onSale: Boolean? = null,
        inStock: Boolean? = null,
    ): AppResult<List<Product>> = safeApiCall {
        api.getProducts(
            search = search?.takeIf { it.isNotBlank() },
            category = category?.takeIf { it.isNotBlank() },
            ordering = ordering,
            onSale = onSale,
            inStock = inStock,
            pageSize = 50,
        ).results.map { it.toDomain() }
    }

    suspend fun getProductDetail(idOrSlug: String): AppResult<Product> = safeApiCall {
        api.getProductDetail(idOrSlug).toDomain()
    }
}

class CartRepository(private val api: ShopApiService) {
    suspend fun getCart(): AppResult<Cart> = safeApiCall { api.getCart().toDomain() }

    suspend fun addItem(productId: String, quantity: Int = 1): AppResult<Cart> = safeApiCall {
        api.addCartItem(AddCartItemRequestDto(productId, quantity)).toDomain()
    }

    suspend fun updateItem(itemId: String, quantity: Int): AppResult<Cart> = safeApiCall {
        api.updateCartItem(itemId, UpdateCartItemRequestDto(quantity)).toDomain()
    }

    suspend fun removeItem(itemId: String): AppResult<Cart> = safeApiCall {
        api.removeCartItem(itemId).toDomain()
    }

    suspend fun clearCart(): AppResult<Cart> = safeApiCall { api.clearCart().toDomain() }
}

class WishlistRepository(private val api: ShopApiService) {
    suspend fun getWishlist(): AppResult<List<Product>> = safeApiCall {
        api.getWishlist().map { it.product.toDomain() }
    }

    suspend fun add(productId: String): AppResult<Unit> = safeApiCall {
        api.addToWishlist(WishlistWriteRequestDto(productId))
    }

    suspend fun remove(productId: String): AppResult<Unit> = safeApiCall {
        api.removeFromWishlist(productId)
    }

    suspend fun isFavorite(productId: String): AppResult<Boolean> = safeApiCall {
        api.getWishlistStatus(productId).isFavorite
    }
}

class AddressRepository(private val api: ShopApiService) {
    suspend fun getAddresses(): AppResult<List<Address>> = safeApiCall {
        api.getAddresses().results.map { it.toDomain() }
    }

    suspend fun create(req: AddressRequestDto): AppResult<Address> = safeApiCall {
        api.createAddress(req).toDomain()
    }

    suspend fun update(id: String, req: AddressRequestDto): AppResult<Address> = safeApiCall {
        api.updateAddress(id, req).toDomain()
    }

    suspend fun delete(id: String): AppResult<Unit> = safeApiCall {
        api.deleteAddress(id)
    }

    suspend fun setDefault(id: String): AppResult<Address> = safeApiCall {
        api.setDefaultAddress(id).toDomain()
    }
}

class CheckoutAndOrderRepository(private val api: ShopApiService) {
    suspend fun previewCheckout(addressId: String): AppResult<CheckoutPreview> = safeApiCall {
        api.previewCheckout(CheckoutPreviewRequestDto(addressId)).toDomain()
    }

    suspend fun submitCheckout(
        addressId: String,
        paymentMethod: String,
        notes: String,
        idempotencyKey: String = UUID.randomUUID().toString(),
    ): AppResult<Order> = safeApiCall {
        api.submitCheckout(
            idempotencyKey = idempotencyKey,
            body = CheckoutRequestDto(
                addressId = addressId,
                paymentMethod = paymentMethod,
                notes = notes,
            ),
        ).order.toDomain()
    }

    suspend fun getOrders(): AppResult<List<Order>> = safeApiCall {
        api.getOrders().results.map { it.toDomain() }
    }

    suspend fun getOrderDetail(id: String): AppResult<Order> = safeApiCall {
        api.getOrderDetail(id).toDomain()
    }

    suspend fun cancelOrder(id: String, reason: String = "Cancelled by customer"): AppResult<Order> =
        safeApiCall { api.cancelOrder(id, CancelOrderRequestDto(reason)).toDomain() }
}

class PaymentRepository(private val api: ShopApiService) {
    suspend fun initiate(
        orderId: String,
        phoneNumber: String,
        paymentMethod: String,
    ): AppResult<PaymentInfo> = safeApiCall {
        api.initiatePayment(
            idempotencyKey = UUID.randomUUID().toString(),
            body = InitiatePaymentRequestDto(orderId, phoneNumber, paymentMethod),
        ).toDomain()
    }

    suspend fun verify(paymentId: String): AppResult<PaymentInfo> = safeApiCall {
        api.verifyPayment(paymentId).toDomain()
    }

    suspend fun simulate(paymentId: String, outcome: String): AppResult<PaymentInfo> = safeApiCall {
        api.simulatePayment(paymentId, SimulatePaymentRequestDto(outcome)).toDomain()
    }
}

class DeliveryRepository(private val api: ShopApiService) {
    suspend fun getByOrder(orderId: String): AppResult<DeliveryTracking> = safeApiCall {
        api.getDeliveryByOrder(orderId).toDomain()
    }
}

class NotificationRepository(private val api: ShopApiService) {
    suspend fun getNotifications(): AppResult<List<AppNotification>> = safeApiCall {
        api.getNotifications().results.map { it.toDomain() }
    }

    suspend fun getUnreadCount(): AppResult<Int> = safeApiCall {
        api.getUnreadNotificationCount().unreadCount
    }

    suspend fun markRead(id: String): AppResult<AppNotification> = safeApiCall {
        api.markNotificationRead(id).toDomain()
    }

    suspend fun markAllRead(): AppResult<Unit> = safeApiCall {
        api.markAllNotificationsRead()
    }
}

class ProfileRepository(private val api: ShopApiService) {
    suspend fun getProfile(): AppResult<UserProfile> = safeApiCall {
        api.getProfile().toDomain()
    }

    suspend fun updateProfile(
        firstName: String,
        lastName: String,
        phoneNumber: String,
        smsEnabled: Boolean,
        emailEnabled: Boolean,
    ): AppResult<UserProfile> = safeApiCall {
        api.updateProfile(
            UpdateProfileRequestDto(
                firstName = firstName.trim(),
                lastName = lastName.trim(),
                phoneNumber = phoneNumber.trim(),
                smsNotificationsEnabled = smsEnabled,
                emailNotificationsEnabled = emailEnabled,
            )
        ).toDomain()
    }
}
