package com.abubakaryussuf.androidlearning.feature.orders

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.abubakaryussuf.androidlearning.core.common.AppResult
import com.abubakaryussuf.androidlearning.core.common.CurrencyFormatter
import com.abubakaryussuf.androidlearning.core.designsystem.*
import com.abubakaryussuf.androidlearning.data.repository.CheckoutAndOrderRepository
import com.abubakaryussuf.androidlearning.data.repository.DeliveryRepository
import com.abubakaryussuf.androidlearning.domain.model.DeliveryTracking
import com.abubakaryussuf.androidlearning.domain.model.Order
import com.abubakaryussuf.androidlearning.ui.theme.ErrorColor
import com.abubakaryussuf.androidlearning.ui.theme.SuccessColor
import kotlinx.coroutines.launch

@Composable
fun OrderHistoryScreen(
    orderRepository: CheckoutAndOrderRepository,
    onOrderClick: (String) -> Unit,
    onBrowseClick: () -> Unit,
) {
    var loading by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf<String?>(null) }
    var orders by remember { mutableStateOf<List<Order>>(emptyList()) }
    val scope = rememberCoroutineScope()

    fun refresh() {
        scope.launch {
            loading = true; error = null
            when (val res = orderRepository.getOrders()) {
                is AppResult.Success -> orders = res.data
                is AppResult.Error -> error = res.message
            }
            loading = false
        }
    }

    LaunchedEffect(Unit) { refresh() }

    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        ShopTopBar("My Orders")
        when {
            loading -> LoadingState()
            error != null -> ErrorState(error!!, onRetry = ::refresh)
            orders.isEmpty() -> EmptyState(
                Icons.Default.ReceiptLong,
                "No orders yet",
                "Orders you place will appear here for easy tracking.",
                actionLabel = "Start Shopping",
                onAction = onBrowseClick,
            )
            else -> LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                items(orders, key = { it.id }) { order ->
                    ElevatedCard(
                        onClick = { onOrderClick(order.id) },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Text(order.orderNumber, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                                StatusBadge(order.status)
                            }
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("${order.itemCount} item(s) • Payment: ${order.paymentStatus}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text(CurrencyFormatter.format(order.totalAmount, order.currency), fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                            }
                            order.deliveryStatus?.let {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.LocalShipping, null, modifier = Modifier.size(14.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Spacer(Modifier.width(6.dp))
                                    Text("Delivery: ${it.replace('_', ' ')}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun OrderDetailScreen(
    orderId: String,
    orderRepository: CheckoutAndOrderRepository,
    onTrackDelivery: (String) -> Unit,
    onPayNow: (orderId: String, method: String) -> Unit,
    onBack: () -> Unit,
) {
    var loading by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf<String?>(null) }
    var order by remember { mutableStateOf<Order?>(null) }
    var showCancelDialog by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    fun load() {
        scope.launch {
            loading = true; error = null
            when (val res = orderRepository.getOrderDetail(orderId)) {
                is AppResult.Success -> order = res.data
                is AppResult.Error -> error = res.message
            }
            loading = false
        }
    }

    LaunchedEffect(orderId) { load() }

    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        ShopTopBar("Order Details", onBack = onBack)
        when {
            loading -> LoadingState()
            error != null -> ErrorState(error!!, onRetry = ::load)
            order != null -> {
                val o = order!!
                Column(
                    modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    ElevatedCard(shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(o.orderNumber, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                                StatusBadge(o.status)
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                StatusBadge("PAY: ${o.paymentStatus}")
                                o.deliveryStatus?.let { StatusBadge("DLV: $it") }
                            }
                            Text("Delivery to: ${o.addressSummary}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            HorizontalDivider()
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Subtotal", color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text(CurrencyFormatter.format(o.subtotal, o.currency))
                            }
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Delivery Fee (${o.zoneName})", color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text(CurrencyFormatter.format(o.deliveryFee, o.currency))
                            }
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Total", fontWeight = FontWeight.Bold)
                                Text(CurrencyFormatter.format(o.totalAmount, o.currency), fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.primary)
                            }
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(onClick = { onTrackDelivery(o.id) }, modifier = Modifier.weight(1f), shape = RoundedCornerShape(12.dp)) {
                            Icon(Icons.Default.LocalShipping, null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Track Delivery")
                        }
                        if (o.paymentStatus != "PAID" && o.status != "CANCELLED") {
                            OutlinedButton(
                                onClick = { onPayNow(o.id, o.paymentMethod) },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(12.dp),
                            ) { Text("Pay Now") }
                        }
                    }

                    ElevatedCard(shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text("Items", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                            o.items.forEach { item ->
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Column(Modifier.weight(1f)) {
                                        Text(item.productName, fontWeight = FontWeight.Medium)
                                        Text("${item.quantity} × ${CurrencyFormatter.format(item.unitPrice)} (${item.sku})", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                    Text(CurrencyFormatter.format(item.lineTotal), fontWeight = FontWeight.SemiBold)
                                }
                            }
                        }
                    }

                    if (o.statusHistory.isNotEmpty()) {
                        ElevatedCard(shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
                            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Text("Order Timeline", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                                o.statusHistory.forEach { step ->
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Box(Modifier.size(10.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primary))
                                        Spacer(Modifier.width(10.dp))
                                        Column {
                                            Text(step.newStatus.replace('_', ' '), fontWeight = FontWeight.SemiBold)
                                            if (step.note.isNotBlank()) Text(step.note, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        }
                                    }
                                }
                            }
                        }
                    }

                    if (o.status in listOf("PENDING", "CONFIRMED")) {
                        OutlinedButton(
                            onClick = { showCancelDialog = true },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                        ) { Text("Cancel Order", color = ErrorColor) }
                    }
                }
            }
        }
    }

    if (showCancelDialog) {
        AlertDialog(
            onDismissRequest = { showCancelDialog = false },
            title = { Text("Cancel Order?") },
            text = { Text("This will cancel your order and release any reserved inventory.") },
            confirmButton = {
                Button(
                    colors = ButtonDefaults.buttonColors(containerColor = ErrorColor),
                    onClick = {
                        showCancelDialog = false
                        scope.launch {
                            orderRepository.cancelOrder(orderId)
                            load()
                        }
                    },
                ) { Text("Confirm Cancel") }
            },
            dismissButton = { TextButton(onClick = { showCancelDialog = false }) { Text("Keep Order") } },
        )
    }
}

@Composable
fun DeliveryTrackingScreen(
    orderId: String,
    deliveryRepository: DeliveryRepository,
    onBack: () -> Unit,
) {
    var loading by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf<String?>(null) }
    var delivery by remember { mutableStateOf<DeliveryTracking?>(null) }
    val scope = rememberCoroutineScope()

    fun load() {
        scope.launch {
            loading = true; error = null
            when (val res = deliveryRepository.getByOrder(orderId)) {
                is AppResult.Success -> delivery = res.data
                is AppResult.Error -> error = res.message
            }
            loading = false
        }
    }

    LaunchedEffect(orderId) { load() }

    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        ShopTopBar("Delivery Tracking", onBack = onBack)
        when {
            loading -> LoadingState()
            error != null -> ErrorState(error!!, onRetry = ::load)
            delivery != null -> {
                val d = delivery!!
                val steps = listOf("PENDING", "ASSIGNED", "PICKED_UP", "OUT_FOR_DELIVERY", "DELIVERED")
                val currentIdx = steps.indexOf(d.status).coerceAtLeast(0)
                Column(
                    modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    ElevatedCard(shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Column {
                                    Text("Tracking Code", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Text(d.trackingCode, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold)
                                }
                                StatusBadge(d.status)
                            }
                            Text("Order: ${d.orderNumber}", style = MaterialTheme.typography.bodySmall)
                            d.zoneName?.let { Text("Zone: $it", style = MaterialTheme.typography.bodySmall) }
                            d.staffName?.let {
                                HorizontalDivider()
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.TwoWheeler, null, tint = MaterialTheme.colorScheme.primary)
                                    Spacer(Modifier.width(8.dp))
                                    Column {
                                        Text("Rider: $it", fontWeight = FontWeight.SemiBold)
                                        d.staffPhone?.let { ph -> Text(ph, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant) }
                                    }
                                }
                            }
                            if (d.failureReason.isNotBlank()) {
                                Text("Failure note: ${d.failureReason}", color = ErrorColor, style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }

                    ElevatedCard(shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                            Text("Delivery Progress", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                            steps.forEachIndexed { idx, step ->
                                val reached = idx <= currentIdx && d.status != "CANCELLED"
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .size(28.dp)
                                            .clip(CircleShape)
                                            .background(if (reached) SuccessColor else MaterialTheme.colorScheme.surfaceVariant),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Icon(
                                            if (reached) Icons.Default.Check else Icons.Default.Circle,
                                            null,
                                            tint = if (reached) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant.copy(0.4f),
                                            modifier = Modifier.size(14.dp),
                                        )
                                    }
                                    Spacer(Modifier.width(12.dp))
                                    Text(
                                        step.replace('_', ' '),
                                        fontWeight = if (idx == currentIdx) FontWeight.Bold else FontWeight.Normal,
                                        color = if (reached) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                        }
                    }

                    if (d.statusHistory.isNotEmpty()) {
                        ElevatedCard(shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
                            Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text("Event History", fontWeight = FontWeight.Bold)
                                d.statusHistory.forEach { h ->
                                    Text("• ${h.newStatus.replace('_', ' ')}${if (h.note.isNotBlank()) " — ${h.note}" else ""}", style = MaterialTheme.typography.bodySmall)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
