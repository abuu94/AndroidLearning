package com.abubakaryussuf.androidlearning

import com.abubakaryussuf.androidlearning.core.common.CurrencyFormatter
import com.abubakaryussuf.androidlearning.data.mapper.toDomain
import com.abubakaryussuf.androidlearning.data.remote.dto.*
import org.junit.Assert.*
import org.junit.Test

class AppUnitTests {

    @Test
    fun currencyFormatter_formatsTzsCorrectly() {
        assertEquals("TZS 149,000", CurrencyFormatter.format("149000.00", "TZS"))
        assertEquals("TZS 5,000", CurrencyFormatter.format("5000.00", "TZS"))
        assertEquals("TZS 0", CurrencyFormatter.format(null, "TZS"))
    }

    @Test
    fun productDto_mapsToDomainWithSalePriceAndImages() {
        val dto = ProductDto(
            id = "prod-1",
            name = "Studio Headphones",
            slug = "studio-headphones",
            sku = "HP-001",
            brand = "SoundMax",
            category = ProductCategorySummaryDto("cat-1", "Electronics", "electronics"),
            price = "185000.00",
            salePrice = "149000.00",
            effectivePrice = "149000.00",
            isOnSale = true,
            discountPercent = 19,
            primaryImageUrl = "https://example.com/hp.jpg",
            availableQuantity = 12,
            isInStock = true,
            isFeatured = true,
        )
        val domain = dto.toDomain()
        assertEquals("Electronics", domain.categoryName)
        assertEquals("149000.00", domain.effectivePrice)
        assertTrue(domain.isOnSale)
        assertEquals(19, domain.discountPercent)
        assertEquals(listOf("https://example.com/hp.jpg"), domain.imageUrls)
    }

    @Test
    fun cartDto_mapsServerCalculatedTotals() {
        val dto = CartDto(
            id = "cart-1",
            totalItems = 2,
            subtotal = "160000.00",
            currency = "TZS",
            items = listOf(
                CartItemDto(
                    id = "item-1",
                    productId = "prod-1",
                    productName = "Headphones",
                    sku = "HP-001",
                    regularPrice = "100000.00",
                    unitPrice = "80000.00",
                    quantity = 2,
                    lineTotal = "160000.00",
                    availableQuantity = 10,
                    isAvailable = true,
                )
            ),
        )
        val cart = dto.toDomain()
        assertEquals(2, cart.totalItems)
        assertEquals("160000.00", cart.subtotal)
        assertEquals(1, cart.items.size)
    }

    @Test
    fun orderDto_mapsAddressSnapshotAndHistory() {
        val dto = OrderDto(
            id = "ord-1",
            orderNumber = "ORD-20261226-ABC123",
            status = "CONFIRMED",
            paymentStatus = "PAID",
            shippingAddressSnapshot = mapOf(
                "street" to "Plot 42",
                "ward" to "Mikocheni",
                "district" to "Kinondoni",
                "region" to "Dar es Salaam",
            ),
            totalAmount = "165000.00",
            statusHistory = listOf(
                OrderStatusHistoryDto("h-1", "PENDING", "CONFIRMED", "Payment verified")
            ),
        )
        val order = dto.toDomain()
        assertEquals("Plot 42, Mikocheni, Kinondoni, Dar es Salaam", order.addressSummary)
        assertEquals(1, order.statusHistory.size)
        assertEquals("CONFIRMED", order.statusHistory.first().newStatus)
    }
}
