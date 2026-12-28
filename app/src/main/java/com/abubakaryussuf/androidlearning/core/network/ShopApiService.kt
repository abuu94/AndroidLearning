package com.abubakaryussuf.androidlearning.core.network

import com.abubakaryussuf.androidlearning.data.remote.dto.*
import retrofit2.Response
import retrofit2.http.*

interface ShopApiService {
    // Health Check
    @GET("health/")
    suspend fun healthCheck(): HealthCheckResponseDto
    
    // Auth
    @POST("auth/register/")
    suspend fun register(@Body body: RegisterRequestDto): AuthResponseDto

    @POST("auth/login/")
    suspend fun login(@Body body: LoginRequestDto): AuthResponseDto

    @POST("auth/token/refresh/")
    fun refreshTokenSync(@Body body: RefreshRequestDto): retrofit2.Call<TokenRefreshResponseDto>

    @POST("auth/logout/")
    suspend fun logout(@Body body: LogoutRequestDto): DetailResponseDto

    @POST("auth/password-reset/")
    suspend fun requestPasswordReset(@Body body: PasswordResetRequestDto): DetailResponseDto

    @POST("auth/password-change/")
    suspend fun changePassword(@Body body: PasswordChangeRequestDto): DetailResponseDto

    // Profile
    @GET("customers/me/")
    suspend fun getProfile(): CustomerProfileDto

    @PATCH("customers/me/")
    suspend fun updateProfile(@Body body: UpdateProfileRequestDto): CustomerProfileDto

    // Categories & Catalog
    @GET("categories/")
    suspend fun getCategories(): PaginatedResponseDto<CategoryDto>

    @GET("products/")
    suspend fun getProducts(
        @Query("search") search: String? = null,
        @Query("category") category: String? = null,
        @Query("min_price") minPrice: String? = null,
        @Query("max_price") maxPrice: String? = null,
        @Query("ordering") ordering: String? = null,
        @Query("in_stock") inStock: Boolean? = null,
        @Query("on_sale") onSale: Boolean? = null,
        @Query("page") page: Int = 1,
        @Query("page_size") pageSize: Int = 20,
    ): PaginatedResponseDto<ProductDto>

    @GET("products/featured/")
    suspend fun getFeaturedProducts(): List<ProductDto>

    @GET("products/new-arrivals/")
    suspend fun getNewArrivals(): List<ProductDto>

    @GET("products/{id}/")
    suspend fun getProductDetail(@Path("id") idOrSlug: String): ProductDto

    // Cart
    @GET("cart/")
    suspend fun getCart(): CartDto

    @DELETE("cart/")
    suspend fun clearCart(): CartDto

    @POST("cart/items/")
    suspend fun addCartItem(@Body body: AddCartItemRequestDto): CartDto

    @PATCH("cart/items/{itemId}/")
    suspend fun updateCartItem(
        @Path("itemId") itemId: String,
        @Body body: UpdateCartItemRequestDto,
    ): CartDto

    @DELETE("cart/items/{itemId}/")
    suspend fun removeCartItem(@Path("itemId") itemId: String): CartDto

    // Wishlist
    @GET("wishlist/")
    suspend fun getWishlist(): List<WishlistItemDto>

    @POST("wishlist/")
    suspend fun addToWishlist(@Body body: WishlistWriteRequestDto): WishlistItemDto

    @DELETE("wishlist/{productId}/")
    suspend fun removeFromWishlist(@Path("productId") productId: String): Response<Unit>

    @GET("wishlist/{productId}/status/")
    suspend fun getWishlistStatus(@Path("productId") productId: String): WishlistStatusDto

    // Addresses
    @GET("addresses/")
    suspend fun getAddresses(): PaginatedResponseDto<AddressDto>

    @POST("addresses/")
    suspend fun createAddress(@Body body: AddressRequestDto): AddressDto

    @PATCH("addresses/{id}/")
    suspend fun updateAddress(@Path("id") id: String, @Body body: AddressRequestDto): AddressDto

    @DELETE("addresses/{id}/")
    suspend fun deleteAddress(@Path("id") id: String): Response<Unit>

    @POST("addresses/{id}/set-default/")
    suspend fun setDefaultAddress(@Path("id") id: String): AddressDto

    // Checkout
    @POST("checkout/preview/")
    suspend fun previewCheckout(@Body body: CheckoutPreviewRequestDto): CheckoutPreviewResponseDto

    @POST("checkout/")
    suspend fun submitCheckout(
        @Header("Idempotency-Key") idempotencyKey: String,
        @Body body: CheckoutRequestDto,
    ): CheckoutSubmitResponseDto

    // Orders
    @GET("orders/")
    suspend fun getOrders(@Query("page") page: Int = 1): PaginatedResponseDto<OrderDto>

    @GET("orders/{id}/")
    suspend fun getOrderDetail(@Path("id") id: String): OrderDto

    @POST("orders/{id}/cancel/")
    suspend fun cancelOrder(@Path("id") id: String, @Body body: CancelOrderRequestDto): OrderDto

    // Payments
    @GET("payments/")
    suspend fun getPayments(): PaginatedResponseDto<PaymentDto>

    @POST("payments/initiate/")
    suspend fun initiatePayment(
        @Header("Idempotency-Key") idempotencyKey: String,
        @Body body: InitiatePaymentRequestDto,
    ): PaymentDto

    @POST("payments/{id}/verify/")
    suspend fun verifyPayment(@Path("id") id: String): PaymentDto

    @POST("payments/{id}/simulate/")
    suspend fun simulatePayment(
        @Path("id") id: String,
        @Body body: SimulatePaymentRequestDto,
    ): PaymentDto

    // Delivery
    @GET("delivery/zones/")
    suspend fun getDeliveryZones(): PaginatedResponseDto<DeliveryZoneDto>

    @GET("delivery/by-order/{orderId}/")
    suspend fun getDeliveryByOrder(@Path("orderId") orderId: String): DeliveryDto

    // Notifications
    @GET("notifications/")
    suspend fun getNotifications(): PaginatedResponseDto<NotificationDto>

    @GET("notifications/unread-count/")
    suspend fun getUnreadNotificationCount(): UnreadCountDto

    @POST("notifications/{id}/read/")
    suspend fun markNotificationRead(@Path("id") id: String): NotificationDto

    @POST("notifications/read-all/")
    suspend fun markAllNotificationsRead(): Response<Unit>
}
