package com.abubakaryussuf.androidlearning.data.mapper

import com.abubakaryussuf.androidlearning.data.remote.dto.*
import com.abubakaryussuf.androidlearning.domain.model.*

fun CustomerProfileDto.toDomain() = UserProfile(
    id = id,
    email = email,
    firstName = firstName,
    lastName = lastName,
    fullName = fullName.ifBlank { "$firstName $lastName".trim().ifBlank { email } },
    phoneNumber = phoneNumber,
    role = role,
    profileImageUrl = profileImage,
    smsEnabled = smsNotificationsEnabled,
    emailEnabled = emailNotificationsEnabled,
)

fun CategoryDto.toDomain() = Category(
    id = id,
    name = name,
    slug = slug,
    description = description,
    imageUrl = image,
    productCount = productCount,
)

fun ProductDto.toDomain(): Product {
    val gallery = images.mapNotNull { it.url }.filter { it.isNotBlank() }
    val allImages = if (gallery.isNotEmpty()) gallery else listOfNotNull(primaryImageUrl)
    return Product(
        id = id,
        name = name,
        slug = slug,
        sku = sku,
        shortDescription = shortDescription,
        description = description.ifBlank { shortDescription },
        brand = brand,
        categoryName = category?.name.orEmpty(),
        categorySlug = category?.slug.orEmpty(),
        price = price,
        salePrice = salePrice,
        effectivePrice = effectivePrice,
        isOnSale = isOnSale,
        discountPercent = discountPercent,
        primaryImageUrl = primaryImageUrl ?: allImages.firstOrNull(),
        imageUrls = allImages,
        availableQuantity = availableQuantity,
        isInStock = isInStock,
        isLowStock = isLowStock,
        isFeatured = isFeatured,
        rating = averageRating,
        reviewCount = reviewCount,
    )
}

fun CartDto.toDomain() = Cart(
    items = items.map {
        CartItem(
            id = it.id,
            productId = it.productId,
            productName = it.productName,
            sku = it.sku,
            unitPrice = it.unitPrice,
            regularPrice = it.regularPrice,
            quantity = it.quantity,
            lineTotal = it.lineTotal,
            imageUrl = it.primaryImageUrl,
            availableQuantity = it.availableQuantity,
            isAvailable = it.isAvailable,
        )
    },
    totalItems = totalItems,
    subtotal = subtotal,
    currency = currency,
)

fun AddressDto.toDomain() = Address(
    id = id,
    label = label.ifBlank { "Address" },
    fullName = fullName,
    phoneNumber = phoneNumber,
    region = region,
    district = district,
    ward = ward,
    street = street,
    deliveryInstructions = deliveryInstructions,
    isDefault = isDefault,
)

fun CheckoutPreviewResponseDto.toDomain() = CheckoutPreview(
    currency = currency,
    subtotal = subtotal,
    deliveryFee = deliveryFee,
    discountAmount = discountAmount,
    totalAmount = totalAmount,
    zoneName = deliveryZone?.name,
    estimatedHours = deliveryZone?.estimatedHours,
    itemCount = itemCount,
)

fun OrderDto.toDomain(): Order {
    val addr = shippingAddressSnapshot
    val addrText = if (addr != null) {
        listOfNotNull(
            addr["street"],
            addr["ward"]?.takeIf { it.isNotBlank() },
            addr["district"],
            addr["region"],
        ).joinToString(", ")
    } else ""
    return Order(
        id = id,
        orderNumber = orderNumber,
        status = status,
        paymentStatus = paymentStatus,
        paymentMethod = paymentMethod,
        deliveryStatus = deliveryStatus,
        currency = currency,
        subtotal = subtotal,
        deliveryFee = deliveryFee,
        totalAmount = totalAmount,
        itemCount = itemCount,
        zoneName = deliveryZoneName,
        addressSummary = addrText,
        notes = notes,
        createdAt = createdAt,
        items = items.map {
            OrderItem(
                id = it.id,
                productName = it.productName,
                sku = it.productSku,
                unitPrice = it.unitPrice,
                quantity = it.quantity,
                lineTotal = it.lineTotal,
                imageUrl = it.productImageUrl,
            )
        },
        statusHistory = statusHistory.map {
            StatusStep(it.previousStatus, it.newStatus, it.note, it.createdAt)
        },
    )
}

fun PaymentDto.toDomain() = PaymentInfo(
    id = id,
    orderId = order,
    orderNumber = orderNumber,
    provider = provider,
    method = paymentMethod,
    amount = amount,
    currency = currency,
    phoneNumber = phoneNumber,
    status = status,
    reference = providerReference,
    message = instructions?.get("message").orEmpty(),
    failureReason = failureReason,
)

fun DeliveryDto.toDomain() = DeliveryTracking(
    id = id,
    orderId = order,
    orderNumber = orderNumber,
    trackingCode = trackingCode,
    zoneName = zoneName,
    staffName = staffName,
    staffPhone = staffPhone,
    status = status,
    deliveryFee = deliveryFee,
    recipientName = recipientName,
    recipientPhone = recipientPhone,
    failureReason = failureReason,
    statusHistory = statusHistory.map {
        StatusStep(it.previousStatus, it.newStatus, it.note, it.createdAt)
    },
)

fun NotificationDto.toDomain() = AppNotification(
    id = id,
    category = category,
    title = title,
    body = body,
    isRead = isRead,
    createdAt = createdAt,
)
