package com.abubakaryussuf.androidlearning.feature.checkout

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.abubakaryussuf.androidlearning.BuildConfig
import com.abubakaryussuf.androidlearning.core.common.AppResult
import com.abubakaryussuf.androidlearning.core.common.CurrencyFormatter
import com.abubakaryussuf.androidlearning.core.designsystem.*
import com.abubakaryussuf.androidlearning.data.repository.AddressRepository
import com.abubakaryussuf.androidlearning.data.repository.CheckoutAndOrderRepository
import com.abubakaryussuf.androidlearning.data.repository.PaymentRepository
import com.abubakaryussuf.androidlearning.domain.model.*
import com.abubakaryussuf.androidlearning.ui.theme.ErrorColor
import com.abubakaryussuf.androidlearning.ui.theme.SuccessColor
import kotlinx.coroutines.launch
import java.util.UUID

@Composable
fun CheckoutScreen(
    addressRepository: AddressRepository,
    orderRepository: CheckoutAndOrderRepository,
    onManageAddresses: () -> Unit,
    onOrderCreated: (orderId: String, paymentMethod: String, phone: String) -> Unit,
    onBack: () -> Unit,
) {
    var loading by remember { mutableStateOf(true) }
    var submitting by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var addresses by remember { mutableStateOf<List<Address>>(emptyList()) }
    var selectedAddressId by remember { mutableStateOf<String?>(null) }
    var preview by remember { mutableStateOf<CheckoutPreview?>(null) }
    var paymentMethod by remember { mutableStateOf("MOBILE_MONEY") }
    var notes by remember { mutableStateOf("") }
    val idempotencyKey = remember { UUID.randomUUID().toString() }
    val scope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        when (val res = addressRepository.getAddresses()) {
            is AppResult.Success -> {
                addresses = res.data
                selectedAddressId = res.data.firstOrNull { it.isDefault }?.id ?: res.data.firstOrNull()?.id
            }
            is AppResult.Error -> error = res.message
        }
        loading = false
    }

    LaunchedEffect(selectedAddressId) {
        val addrId = selectedAddressId ?: return@LaunchedEffect
        when (val res = orderRepository.previewCheckout(addrId)) {
            is AppResult.Success -> { preview = res.data; error = null }
            is AppResult.Error -> error = res.message
        }
    }

    Scaffold(
        topBar = { ShopTopBar("Checkout", onBack = onBack) },
        bottomBar = {
            if (preview != null && selectedAddressId != null) {
                Surface(shadowElevation = 8.dp, color = MaterialTheme.colorScheme.surface) {
                    Column(Modifier.fillMaxWidth().padding(16.dp)) {
                        Button(
                            onClick = {
                                scope.launch {
                                    submitting = true; error = null
                                    val selectedAddr = addresses.firstOrNull { it.id == selectedAddressId }
                                    when (
                                        val res = orderRepository.submitCheckout(
                                            addressId = selectedAddressId!!,
                                            paymentMethod = paymentMethod,
                                            notes = notes,
                                            idempotencyKey = idempotencyKey,
                                        )
                                    ) {
                                        is AppResult.Success -> onOrderCreated(
                                            res.data.id,
                                            paymentMethod,
                                            selectedAddr?.phoneNumber.orEmpty(),
                                        )
                                        is AppResult.Error -> error = res.message
                                    }
                                    submitting = false
                                }
                            },
                            enabled = !submitting,
                            modifier = Modifier.fillMaxWidth().height(54.dp),
                            shape = RoundedCornerShape(12.dp),
                        ) {
                            if (submitting) CircularProgressIndicator(color = Color.White, modifier = Modifier.size(22.dp), strokeWidth = 2.dp)
                            else Text("Place Order • ${CurrencyFormatter.format(preview!!.totalAmount)}", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        },
    ) { padding ->
        if (loading) {
            LoadingState(Modifier.padding(padding))
            return@Scaffold
        }
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            // Address section
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("Delivery Address", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                TextButton(onClick = onManageAddresses) { Text("Manage") }
            }
            if (addresses.isEmpty()) {
                ElevatedCard(Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp)) {
                    Column(Modifier.padding(16.dp)) {
                        Text("No delivery address found. Please add one to place your order.")
                        Spacer(Modifier.height(8.dp))
                        Button(onClick = onManageAddresses) { Text("Add Address") }
                    }
                }
            } else {
                addresses.forEach { addr ->
                    val selected = addr.id == selectedAddressId
                    OutlinedCard(
                        onClick = { selectedAddressId = addr.id },
                        shape = RoundedCornerShape(14.dp),
                        border = CardDefaults.outlinedCardBorder(enabled = true).let {
                            if (selected) androidx.compose.foundation.BorderStroke(2.dp, MaterialTheme.colorScheme.primary) else it
                        },
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                            RadioButton(selected = selected, onClick = { selectedAddressId = addr.id })
                            Spacer(Modifier.width(8.dp))
                            Column {
                                Text("${addr.label} • ${addr.fullName}", fontWeight = FontWeight.SemiBold)
                                Text("${addr.street}, ${addr.district}, ${addr.region}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            }

            // Payment method section
            Text("Payment Method", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            val methods = listOf(
                Triple("MOBILE_MONEY", "Mobile Money (Snippe / M-Pesa / Tigo Pesa)", Icons.Default.PhoneAndroid),
                Triple("CARD", "Debit / Credit Card", Icons.Default.CreditCard),
                Triple("CASH_ON_DELIVERY", "Cash on Delivery", Icons.Default.LocalAtm),
            )
            methods.forEach { (key, label, icon) ->
                val selected = paymentMethod == key
                OutlinedCard(
                    modifier = Modifier.fillMaxWidth().clickable { paymentMethod = key },
                    shape = RoundedCornerShape(12.dp),
                ) {
                    Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                        RadioButton(selected = selected, onClick = { paymentMethod = key })
                        Icon(icon, null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.width(10.dp))
                        Text(label, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
                    }
                }
            }

            OutlinedTextField(
                value = notes,
                onValueChange = { notes = it },
                label = { Text("Order notes (optional)") },
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth(),
            )

            // Server-calculated summary
            preview?.let { p ->
                ElevatedCard(shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Order Summary", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        SummaryRow("Items (${p.itemCount})", CurrencyFormatter.format(p.subtotal, p.currency))
                        SummaryRow("Delivery (${p.zoneName ?: "Standard"})", CurrencyFormatter.format(p.deliveryFee, p.currency))
                        HorizontalDivider()
                        SummaryRow("Total", CurrencyFormatter.format(p.totalAmount, p.currency), bold = true)
                    }
                }
            }

            if (error != null) {
                Text(error!!, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}

@Composable
private fun SummaryRow(label: String, value: String, bold: Boolean = false) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, fontWeight = if (bold) FontWeight.Bold else FontWeight.Normal, color = if (bold) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, fontWeight = if (bold) FontWeight.ExtraBold else FontWeight.Medium)
    }
}

@Composable
fun PaymentScreen(
    orderId: String,
    paymentMethod: String,
    initialPhone: String,
    paymentRepository: PaymentRepository,
    onPaymentComplete: (orderId: String) -> Unit,
    onBack: () -> Unit,
) {
    var phone by remember { mutableStateOf(initialPhone.ifBlank { "+255" }) }
    var payment by remember { mutableStateOf<PaymentInfo?>(null) }
    var loading by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()

    Column(
        modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background),
    ) {
        ShopTopBar("Complete Payment", onBack = onBack)
        Column(
            modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            if (payment == null) {
                ElevatedCard(shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text("Payment Method: ${paymentMethod.replace('_', ' ')}", fontWeight = FontWeight.Bold)
                        if (paymentMethod == "MOBILE_MONEY") {
                            OutlinedTextField(
                                value = phone,
                                onValueChange = { phone = it },
                                label = { Text("Mobile Money Phone Number") },
                                leadingIcon = { Icon(Icons.Default.PhoneAndroid, null) },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth(),
                            )
                        }
                        Text(
                            "Payment is verified strictly on the server. Initiating does not mark your order paid until confirmed by the provider.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Button(
                            onClick = {
                                scope.launch {
                                    loading = true; error = null
                                    when (val res = paymentRepository.initiate(orderId, phone, paymentMethod)) {
                                        is AppResult.Success -> payment = res.data
                                        is AppResult.Error -> error = res.message
                                    }
                                    loading = false
                                }
                            },
                            enabled = !loading,
                            modifier = Modifier.fillMaxWidth().height(52.dp),
                            shape = RoundedCornerShape(12.dp),
                        ) {
                            if (loading) CircularProgressIndicator(color = Color.White, modifier = Modifier.size(22.dp), strokeWidth = 2.dp)
                            else Text("Initiate Payment", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            } else {
                val p = payment!!
                ElevatedCard(shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text("Ref: ${p.reference}", fontWeight = FontWeight.Bold)
                            StatusBadge(p.status)
                        }
                        Text("Amount: ${CurrencyFormatter.format(p.amount, p.currency)}", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold)
                        Text(p.message, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        if (p.failureReason.isNotBlank()) {
                            Text("Reason: ${p.failureReason}", color = ErrorColor, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }

                if (p.status == "SUCCEEDED" || p.provider == "cash_on_delivery") {
                    Button(
                        onClick = { onPaymentComplete(orderId) },
                        modifier = Modifier.fillMaxWidth().height(52.dp),
                        shape = RoundedCornerShape(12.dp),
                    ) { Text("View Order Confirmation", fontWeight = FontWeight.Bold) }
                } else {
                    OutlinedButton(
                        onClick = {
                            scope.launch {
                                loading = true
                                when (val res = paymentRepository.verify(p.id)) {
                                    is AppResult.Success -> payment = res.data
                                    is AppResult.Error -> error = res.message
                                }
                                loading = false
                            }
                        },
                        enabled = !loading,
                        modifier = Modifier.fillMaxWidth(),
                    ) { Text("Check Payment Status") }

                    if (BuildConfig.ALLOW_PAYMENT_SIMULATION && p.provider == "mock") {
                        HorizontalDivider()
                        Text(
                            "Development Mock Controls (Debug Build Only)",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Button(
                                onClick = {
                                    scope.launch {
                                        loading = true
                                        when (val res = paymentRepository.simulate(p.id, "succeeded")) {
                                            is AppResult.Success -> {
                                                payment = res.data
                                                onPaymentComplete(orderId)
                                            }
                                            is AppResult.Error -> error = res.message
                                        }
                                        loading = false
                                    }
                                },
                                enabled = !loading,
                                colors = ButtonDefaults.buttonColors(containerColor = SuccessColor),
                                modifier = Modifier.weight(1f),
                            ) { Text("Simulate Paid") }
                            OutlinedButton(
                                onClick = {
                                    scope.launch {
                                        loading = true
                                        when (val res = paymentRepository.simulate(p.id, "failed")) {
                                            is AppResult.Success -> payment = res.data
                                            is AppResult.Error -> error = res.message
                                        }
                                        loading = false
                                    }
                                },
                                enabled = !loading,
                                modifier = Modifier.weight(1f),
                            ) { Text("Simulate Failed", color = ErrorColor) }
                        }
                    }
                }
            }
            if (error != null) {
                Text(error!!, color = ErrorColor, style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}

@Composable
fun OrderConfirmationScreen(
    orderId: String,
    onViewOrder: (String) -> Unit,
    onContinueShopping: () -> Unit,
) {
    Column(
        modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).padding(28.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Box(
            modifier = Modifier.size(96.dp).clip(CircleShape).background(SuccessColor.copy(alpha = 0.14f)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(Icons.Default.CheckCircle, null, tint = SuccessColor, modifier = Modifier.size(56.dp))
        }
        Spacer(Modifier.height(20.dp))
        Text("Order Confirmed!", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.ExtraBold)
        Spacer(Modifier.height(8.dp))
        Text(
            "Thank you for shopping with ShopLocal. You'll receive updates as your order is packed and dispatched.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(28.dp))
        Button(
            onClick = { onViewOrder(orderId) },
            modifier = Modifier.fillMaxWidth().height(52.dp),
            shape = RoundedCornerShape(12.dp),
        ) { Text("View Order & Track Delivery", fontWeight = FontWeight.SemiBold) }
        Spacer(Modifier.height(10.dp))
        OutlinedButton(
            onClick = onContinueShopping,
            modifier = Modifier.fillMaxWidth().height(52.dp),
            shape = RoundedCornerShape(12.dp),
        ) { Text("Continue Shopping") }
    }
}
