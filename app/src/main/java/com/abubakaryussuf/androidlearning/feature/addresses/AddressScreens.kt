package com.abubakaryussuf.androidlearning.feature.addresses

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.abubakaryussuf.androidlearning.core.common.AppResult
import com.abubakaryussuf.androidlearning.core.designsystem.*
import com.abubakaryussuf.androidlearning.data.remote.dto.AddressRequestDto
import com.abubakaryussuf.androidlearning.data.repository.AddressRepository
import com.abubakaryussuf.androidlearning.domain.model.Address
import kotlinx.coroutines.launch

@Composable
fun AddressListScreen(
    addressRepository: AddressRepository,
    onBack: () -> Unit,
) {
    var loading by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf<String?>(null) }
    var addresses by remember { mutableStateOf<List<Address>>(emptyList()) }
    var showDialog by remember { mutableStateOf(false) }
    var snackbarMsg by remember { mutableStateOf<String?>(null) }
    val snackbar = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    fun refresh() {
        scope.launch {
            loading = true; error = null
            when (val res = addressRepository.getAddresses()) {
                is AppResult.Success -> addresses = res.data
                is AppResult.Error -> error = res.message
            }
            loading = false
        }
    }

    LaunchedEffect(Unit) { refresh() }
    LaunchedEffect(snackbarMsg) { snackbarMsg?.let { snackbar.showSnackbar(it); snackbarMsg = null } }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbar) },
        topBar = { ShopTopBar("Delivery Addresses", onBack = onBack) },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { showDialog = true },
                icon = { Icon(Icons.Default.AddLocationAlt, null) },
                text = { Text("Add Address") },
            )
        },
    ) { padding ->
        when {
            loading -> LoadingState(Modifier.padding(padding))
            error != null -> ErrorState(error!!, onRetry = ::refresh, modifier = Modifier.padding(padding))
            addresses.isEmpty() -> EmptyState(
                Icons.Default.LocationOn,
                "No saved addresses",
                "Add a delivery address so you can check out smoothly.",
                actionLabel = "Add Address",
                onAction = { showDialog = true },
                modifier = Modifier.padding(padding),
            )
            else -> LazyColumn(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentPadding = PaddingValues(16.dp, 16.dp, 16.dp, 96.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                items(addresses, key = { it.id }) { addr ->
                    ElevatedCard(shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(16.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.LocationOn, null, tint = MaterialTheme.colorScheme.primary)
                                Spacer(Modifier.width(8.dp))
                                Text(addr.label, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                                if (addr.isDefault) {
                                    Spacer(Modifier.width(8.dp))
                                    StatusBadge("DEFAULT")
                                }
                            }
                            Spacer(Modifier.height(6.dp))
                            Text("${addr.fullName} • ${addr.phoneNumber}", fontWeight = FontWeight.Medium)
                            Text(
                                listOf(addr.street, addr.ward, addr.district, addr.region).filter { it.isNotBlank() }.joinToString(", "),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            if (addr.deliveryInstructions.isNotBlank()) {
                                Text("Note: ${addr.deliveryInstructions}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Spacer(Modifier.height(8.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                if (!addr.isDefault) {
                                    TextButton(onClick = {
                                        scope.launch {
                                            addressRepository.setDefault(addr.id)
                                            snackbarMsg = "Default address updated"
                                            refresh()
                                        }
                                    }) { Text("Set Default") }
                                }
                                TextButton(onClick = {
                                    scope.launch {
                                        addressRepository.delete(addr.id)
                                        snackbarMsg = "Address deleted"
                                        refresh()
                                    }
                                }) { Text("Delete", color = MaterialTheme.colorScheme.error) }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showDialog) {
        AddAddressDialog(
            onDismiss = { showDialog = false },
            onSave = { req ->
                scope.launch {
                    when (val res = addressRepository.create(req)) {
                        is AppResult.Success -> { showDialog = false; snackbarMsg = "Address saved"; refresh() }
                        is AppResult.Error -> snackbarMsg = res.message
                    }
                }
            },
        )
    }
}

@Composable
private fun AddAddressDialog(onDismiss: () -> Unit, onSave: (AddressRequestDto) -> Unit) {
    var label by remember { mutableStateOf("Home") }
    var fullName by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("+255") }
    var region by remember { mutableStateOf("Dar es Salaam") }
    var district by remember { mutableStateOf("Kinondoni") }
    var ward by remember { mutableStateOf("") }
    var street by remember { mutableStateOf("") }
    var instructions by remember { mutableStateOf("") }
    var isDefault by remember { mutableStateOf(true) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("New Delivery Address") },
        text = {
            Column(modifier = Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(label, { label = it }, label = { Text("Label (Home/Work)") }, singleLine = true)
                OutlinedTextField(fullName, { fullName = it }, label = { Text("Recipient full name") }, singleLine = true)
                OutlinedTextField(phone, { phone = it }, label = { Text("Phone number") }, singleLine = true)
                OutlinedTextField(region, { region = it }, label = { Text("Region") }, singleLine = true)
                OutlinedTextField(district, { district = it }, label = { Text("District") }, singleLine = true)
                OutlinedTextField(ward, { ward = it }, label = { Text("Ward (optional)") }, singleLine = true)
                OutlinedTextField(street, { street = it }, label = { Text("Street / Plot") }, singleLine = true)
                OutlinedTextField(instructions, { instructions = it }, label = { Text("Delivery instructions") })
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(isDefault, { isDefault = it })
                    Text("Set as default address")
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(AddressRequestDto(label, fullName, phone, region, district, ward, street, instructions, isDefault))
                },
                enabled = fullName.isNotBlank() && street.isNotBlank() && region.isNotBlank(),
            ) { Text("Save") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
    )
}
