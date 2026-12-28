package com.abubakaryussuf.androidlearning.data.remote.dto

import com.google.gson.annotations.SerializedName

data class PaginatedResponseDto<T>(
    val count: Int = 0,
    val next: String? = null,
    val previous: String? = null,
    val results: List<T> = emptyList(),
)

// Auth & User
data class UserDto(
    val id: String = "",
    val email: String = "",
    @SerializedName("phone_number") val phoneNumber: String = "",
    @SerializedName("first_name") val firstName: String = "",
    @SerializedName("last_name") val lastName: String = "",
    @SerializedName("full_name") val fullName: String = "",
    val role: String = "CUSTOMER",
    @SerializedName("is_active") val isActive: Boolean = true,
    @SerializedName("email_verified") val emailVerified: Boolean = false,
)

data class AuthResponseDto(
    val access: String = "",
    val refresh: String = "",
    val user: UserDto? = null,
)

data class TokenRefreshResponseDto(
    val access: String = "",
    val refresh: String? = null,
)

data class RegisterRequestDto(
    val email: String,
    val password: String,
    @SerializedName("password_confirm") val passwordConfirm: String,
    @SerializedName("first_name") val firstName: String,
    @SerializedName("last_name") val lastName: String,
    @SerializedName("phone_number") val phoneNumber: String,
)

data class LoginRequestDto(val email: String, val password: String)
data class RefreshRequestDto(val refresh: String)
data class LogoutRequestDto(val refresh: String)
data class PasswordResetRequestDto(val email: String)
data class PasswordChangeRequestDto(
    @SerializedName("old_password") val oldPassword: String,
    @SerializedName("new_password") val newPassword: String,
)
data class DetailResponseDto(val detail: String = "")

// Customer Profile
data class CustomerProfileDto(
    val id: String = "",
    @SerializedName("user_id") val userId: String = "",
    val email: String = "",
    val role: String = "CUSTOMER",
    @SerializedName("first_name") val firstName: String = "",
    @SerializedName("last_name") val lastName: String = "",
    @SerializedName("full_name") val fullName: String = "",
    @SerializedName("phone_number") val phoneNumber: String = "",
    @SerializedName("profile_image") val profileImage: String? = null,
    @SerializedName("preferred_language") val preferredLanguage: String = "en",
    @SerializedName("sms_notifications_enabled") val smsNotificationsEnabled: Boolean = true,
    @SerializedName("email_notifications_enabled") val emailNotificationsEnabled: Boolean = true,
)

data class UpdateProfileRequestDto(
    @SerializedName("first_name") val firstName: String? = null,
    @SerializedName("last_name") val lastName: String? = null,
    @SerializedName("phone_number") val phoneNumber: String? = null,
    @SerializedName("sms_notifications_enabled") val smsNotificationsEnabled: Boolean? = null,
    @SerializedName("email_notifications_enabled") val emailNotificationsEnabled: Boolean? = null,
)

// Catalog & Categories
data class CategoryDto(
    val id: String = "",
    val name: String = "",
    val slug: String = "",
    val description: String = "",
    val image: String? = null,
    @SerializedName("product_count") val productCount: Int = 0,
)

data class ProductCategorySummaryDto(
    val id: String = "",
    val name: String = "",
    val slug: String = "",
)

data class ProductImageDto(
    val id: String = "",
    val url: String? = null,
    @SerializedName("alt_text") val altText: String = "",
    @SerializedName("is_primary") val isPrimary: Boolean = false,
)

data class ProductDto(
    val id: String = "",
    val name: String = "",
    val slug: String = "",
    val sku: String = "",
    @SerializedName("short_description") val shortDescription: String = "",
    val description: String = "",
    val brand: String = "",
    val category: ProductCategorySummaryDto? = null,
    val price: String = "0.00",
    @SerializedName("sale_price") val salePrice: String? = null,
    @SerializedName("effective_price") val effectivePrice: String = "0.00",
    @SerializedName("is_on_sale") val isOnSale: Boolean = false,
    @SerializedName("discount_percent") val discountPercent: Int = 0,
    @SerializedName("primary_image_url") val primaryImageUrl: String? = null,
    @SerializedName("available_quantity") val availableQuantity: Int = 0,
    @SerializedName("is_in_stock") val isInStock: Boolean = false,
    @SerializedName("is_low_stock") val isLowStock: Boolean = false,
    @SerializedName("is_featured") val isFeatured: Boolean = false,
    @SerializedName("average_rating") val averageRating: String = "0.00",
    @SerializedName("review_count") val reviewCount: Int = 0,
    val images: List<ProductImageDto> = emptyList(),
)

// Cart
data class CartItemDto(
    val id: String = "",
    @SerializedName("product_id") val productId: String = "",
    @SerializedName("product_name") val productName: String = "",
    @SerializedName("product_slug") val productSlug: String = "",
    val sku: String = "",
    @SerializedName("regular_price") val regularPrice: String = "0.00",
    @SerializedName("unit_price") val unitPrice: String = "0.00",
    val quantity: Int = 1,
    @SerializedName("line_total") val lineTotal: String = "0.00",
    @SerializedName("primary_image_url") val primaryImageUrl: String? = null,
    @SerializedName("available_quantity") val availableQuantity: Int = 0,
    @SerializedName("is_available") val isAvailable: Boolean = true,
)

data class CartDto(
    val id: String = "",
    val items: List<CartItemDto> = emptyList(),
    @SerializedName("total_items") val totalItems: Int = 0,
    val subtotal: String = "0.00",
    val currency: String = "TZS",
)

data class AddCartItemRequestDto(
    @SerializedName("product_id") val productId: String,
    val quantity: Int = 1,
)

data class UpdateCartItemRequestDto(val quantity: Int)

// Wishlist
data class WishlistItemDto(
    val id: String = "",
    val product: ProductDto,
)

data class WishlistWriteRequestDto(@SerializedName("product_id") val productId: String)
data class WishlistStatusDto(
    @SerializedName("product_id") val productId: String = "",
    @SerializedName("is_favorite") val isFavorite: Boolean = false,
)

// Addresses
data class AddressDto(
    val id: String = "",
    val label: String = "Home",
    @SerializedName("full_name") val fullName: String = "",
    @SerializedName("phone_number") val phoneNumber: String = "",
    val region: String = "",
    val district: String = "",
    val ward: String = "",
    val street: String = "",
    @SerializedName("delivery_instructions") val deliveryInstructions: String = "",
    @SerializedName("is_default") val isDefault: Boolean = false,
)

data class AddressRequestDto(
    val label: String,
    @SerializedName("full_name") val fullName: String,
    @SerializedName("phone_number") val phoneNumber: String,
    val region: String,
    val district: String,
    val ward: String,
    val street: String,
    @SerializedName("delivery_instructions") val deliveryInstructions: String,
    @SerializedName("is_default") val isDefault: Boolean,
)

// Checkout
data class CheckoutPreviewRequestDto(
    @SerializedName("address_id") val addressId: String,
    @SerializedName("delivery_zone_id") val deliveryZoneId: String? = null,
)

data class DeliveryZoneSummaryDto(
    val id: String = "",
    val name: String = "",
    @SerializedName("estimated_hours") val estimatedHours: Int = 24,
)

data class CheckoutPreviewResponseDto(
    val currency: String = "TZS",
    val subtotal: String = "0.00",
    @SerializedName("delivery_fee") val deliveryFee: String = "0.00",
    @SerializedName("discount_amount") val discountAmount: String = "0.00",
    @SerializedName("total_amount") val totalAmount: String = "0.00",
    @SerializedName("delivery_zone") val deliveryZone: DeliveryZoneSummaryDto? = null,
    @SerializedName("item_count") val itemCount: Int = 0,
)

data class CheckoutRequestDto(
    @SerializedName("address_id") val addressId: String,
    @SerializedName("delivery_zone_id") val deliveryZoneId: String? = null,
    @SerializedName("payment_method") val paymentMethod: String,
    val notes: String = "",
)

data class CheckoutSubmitResponseDto(
    @SerializedName("idempotent_replay") val idempotentReplay: Boolean = false,
    val order: OrderDto,
)

// Orders
data class OrderItemDto(
    val id: String = "",
    val product: String? = null,
    @SerializedName("product_name") val productName: String = "",
    @SerializedName("product_sku") val productSku: String = "",
    @SerializedName("unit_price") val unitPrice: String = "0.00",
    val quantity: Int = 1,
    @SerializedName("line_total") val lineTotal: String = "0.00",
    @SerializedName("product_image_url") val productImageUrl: String = "",
)

data class OrderStatusHistoryDto(
    val id: String = "",
    @SerializedName("previous_status") val previousStatus: String = "",
    @SerializedName("new_status") val newStatus: String = "",
    val note: String = "",
    @SerializedName("created_at") val createdAt: String = "",
)

data class OrderDto(
    val id: String = "",
    @SerializedName("order_number") val orderNumber: String = "",
    val status: String = "PENDING",
    @SerializedName("payment_status") val paymentStatus: String = "PENDING",
    @SerializedName("payment_method") val paymentMethod: String = "MOBILE_MONEY",
    @SerializedName("delivery_status") val deliveryStatus: String? = null,
    val currency: String = "TZS",
    val subtotal: String = "0.00",
    @SerializedName("delivery_fee") val deliveryFee: String = "0.00",
    @SerializedName("discount_amount") val discountAmount: String = "0.00",
    @SerializedName("total_amount") val totalAmount: String = "0.00",
    @SerializedName("item_count") val itemCount: Int = 0,
    @SerializedName("delivery_zone_name") val deliveryZoneName: String = "",
    @SerializedName("shipping_address_snapshot") val shippingAddressSnapshot: Map<String, String>? = null,
    val notes: String = "",
    @SerializedName("created_at") val createdAt: String = "",
    val items: List<OrderItemDto> = emptyList(),
    @SerializedName("status_history") val statusHistory: List<OrderStatusHistoryDto> = emptyList(),
)

data class CancelOrderRequestDto(val reason: String = "")

// Payments
data class PaymentDto(
    val id: String = "",
    val order: String = "",
    @SerializedName("order_number") val orderNumber: String = "",
    val provider: String = "",
    @SerializedName("payment_method") val paymentMethod: String = "",
    val amount: String = "0.00",
    val currency: String = "TZS",
    @SerializedName("phone_number") val phoneNumber: String = "",
    val status: String = "PENDING",
    @SerializedName("provider_reference") val providerReference: String = "",
    val instructions: Map<String, String>? = null,
    @SerializedName("failure_reason") val failureReason: String = "",
    @SerializedName("paid_at") val paidAt: String? = null,
)

data class InitiatePaymentRequestDto(
    @SerializedName("order_id") val orderId: String,
    @SerializedName("phone_number") val phoneNumber: String = "",
    @SerializedName("payment_method") val paymentMethod: String? = null,
)

data class SimulatePaymentRequestDto(val outcome: String)

// Delivery
data class DeliveryZoneDto(
    val id: String = "",
    val name: String = "",
    val region: String = "",
    @SerializedName("delivery_fee") val deliveryFee: String = "0.00",
    @SerializedName("estimated_hours") val estimatedHours: Int = 24,
)

data class DeliveryStatusHistoryDto(
    val id: String = "",
    @SerializedName("previous_status") val previousStatus: String = "",
    @SerializedName("new_status") val newStatus: String = "",
    val note: String = "",
    @SerializedName("created_at") val createdAt: String = "",
)

data class DeliveryDto(
    val id: String = "",
    val order: String = "",
    @SerializedName("order_number") val orderNumber: String = "",
    @SerializedName("tracking_code") val trackingCode: String = "",
    @SerializedName("zone_name") val zoneName: String? = null,
    @SerializedName("staff_name") val staffName: String? = null,
    @SerializedName("staff_phone") val staffPhone: String? = null,
    val status: String = "PENDING",
    @SerializedName("delivery_fee") val deliveryFee: String = "0.00",
    @SerializedName("recipient_name") val recipientName: String = "",
    @SerializedName("recipient_phone") val recipientPhone: String = "",
    @SerializedName("failure_reason") val failureReason: String = "",
    @SerializedName("delivered_at") val deliveredAt: String? = null,
    @SerializedName("status_history") val statusHistory: List<DeliveryStatusHistoryDto> = emptyList(),
)

// Notifications
data class NotificationDto(
    val id: String = "",
    val category: String = "SYSTEM",
    val channel: String = "IN_APP",
    val title: String = "",
    val body: String = "",
    val status: String = "DELIVERED",
    @SerializedName("is_read") val isRead: Boolean = false,
    @SerializedName("created_at") val createdAt: String = "",
)

data class UnreadCountDto(@SerializedName("unread_count") val unreadCount: Int = 0)

data class HealthCheckResponseDto(
    val status: String,
    val database: String,
    val service: String
)