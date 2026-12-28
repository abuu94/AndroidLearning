package com.abubakaryussuf.androidlearning.domain.model

data class UserProfile(
    val id: String,
    val email: String,
    val firstName: String,
    val lastName: String,
    val fullName: String,
    val phoneNumber: String,
    val role: String,
    val profileImageUrl: String? = null,
    val smsEnabled: Boolean = true,
    val emailEnabled: Boolean = true,
)

data class Category(
    val id: String,
    val name: String,
    val slug: String,
    val description: String,
    val imageUrl: String?,
    val productCount: Int,
)

data class Product(
    val id: String,
    val name: String,
    val slug: String,
    val sku: String,
    val shortDescription: String,
    val description: String,
    val brand: String,
    val categoryName: String,
    val categorySlug: String,
    val price: String,
    val salePrice: String?,
    val effectivePrice: String,
    val isOnSale: Boolean,
    val discountPercent: Int,
    val primaryImageUrl: String?,
    val imageUrls: List<String>,
    val availableQuantity: Int,
    val isInStock: Boolean,
    val isLowStock: Boolean,
    val isFeatured: Boolean,
    val rating: String,
    val reviewCount: Int,
)

data class CartItem(
    val id: String,
    val productId: String,
    val productName: String,
    val sku: String,
    val unitPrice: String,
    val regularPrice: String,
    val quantity: Int,
    val lineTotal: String,
    val imageUrl: String?,
    val availableQuantity: Int,
    val isAvailable: Boolean,
)

data class Cart(
    val items: List<CartItem>,
    val totalItems: Int,
    val subtotal: String,
    val currency: String,
)

data class Address(
    val id: String,
    val label: String,
    val fullName: String,
    val phoneNumber: String,
    val region: String,
    val district: String,
    val ward: String,
    val street: String,
    val deliveryInstructions: String,
    val isDefault: Boolean,
)

data class CheckoutPreview(
    val currency: String,
    val subtotal: String,
    val deliveryFee: String,
    val discountAmount: String,
    val totalAmount: String,
    val zoneName: String?,
    val estimatedHours: Int?,
    val itemCount: Int,
)

data class OrderItem(
    val id: String,
    val productName: String,
    val sku: String,
    val unitPrice: String,
    val quantity: Int,
    val lineTotal: String,
    val imageUrl: String,
)

data class StatusStep(
    val previousStatus: String,
    val newStatus: String,
    val note: String,
    val createdAt: String,
)

data class Order(
    val id: String,
    val orderNumber: String,
    val status: String,
    val paymentStatus: String,
    val paymentMethod: String,
    val deliveryStatus: String?,
    val currency: String,
    val subtotal: String,
    val deliveryFee: String,
    val totalAmount: String,
    val itemCount: Int,
    val zoneName: String,
    val addressSummary: String,
    val notes: String,
    val createdAt: String,
    val items: List<OrderItem>,
    val statusHistory: List<StatusStep>,
)

data class PaymentInfo(
    val id: String,
    val orderId: String,
    val orderNumber: String,
    val provider: String,
    val method: String,
    val amount: String,
    val currency: String,
    val phoneNumber: String,
    val status: String,
    val reference: String,
    val message: String,
    val failureReason: String,
)

data class DeliveryTracking(
    val id: String,
    val orderId: String,
    val orderNumber: String,
    val trackingCode: String,
    val zoneName: String?,
    val staffName: String?,
    val staffPhone: String?,
    val status: String,
    val deliveryFee: String,
    val recipientName: String,
    val recipientPhone: String,
    val failureReason: String,
    val statusHistory: List<StatusStep>,
)

data class AppNotification(
    val id: String,
    val category: String,
    val title: String,
    val body: String,
    val isRead: Boolean,
    val createdAt: String,
)
