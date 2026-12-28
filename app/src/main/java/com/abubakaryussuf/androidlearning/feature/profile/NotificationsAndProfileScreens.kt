package com.abubakaryussuf.androidlearning.feature.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.material3.Button
import com.abubakaryussuf.androidlearning.BuildConfig
import com.abubakaryussuf.androidlearning.core.common.AppResult
import com.abubakaryussuf.androidlearning.core.datastore.SessionStore
import com.abubakaryussuf.androidlearning.core.designsystem.*
import com.abubakaryussuf.androidlearning.data.repository.AuthRepository
import com.abubakaryussuf.androidlearning.data.repository.NotificationRepository
import com.abubakaryussuf.androidlearning.data.repository.ProfileRepository
import com.abubakaryussuf.androidlearning.domain.model.AppNotification
import com.abubakaryussuf.androidlearning.domain.model.UserProfile
import com.abubakaryussuf.androidlearning.ui.theme.ErrorColor
import kotlinx.coroutines.launch

@Composable
fun NotificationsScreen(
    notificationRepository: NotificationRepository,
    onBack: () -> Unit,
) {
    var loading by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf<String?>(null) }
    var items by remember { mutableStateOf<List<AppNotification>>(emptyList()) }
    val scope = rememberCoroutineScope()

    fun refresh() {
        scope.launch {
            loading = true; error = null
            when (val res = notificationRepository.getNotifications()) {
                is AppResult.Success -> items = res.data
                is AppResult.Error -> error = res.message
            }
            loading = false
        }
    }

    LaunchedEffect(Unit) { refresh() }

    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        ShopTopBar(
            title = "Notifications",
            onBack = onBack,
            actions = {
                if (items.any { !it.isRead }) {
                    TextButton(onClick = {
                        scope.launch { notificationRepository.markAllRead(); refresh() }
                    }) { Text("Mark all read") }
                }
            },
        )
        when {
            loading -> LoadingState()
            error != null -> ErrorState(error!!, onRetry = ::refresh)
            items.isEmpty() -> EmptyState(Icons.Default.NotificationsNone, "You're all caught up", "Order, payment, and delivery updates will appear here.")
            else -> LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items(items, key = { it.id }) { notif ->
                    ElevatedCard(
                        onClick = {
                            if (!notif.isRead) {
                                scope.launch { notificationRepository.markRead(notif.id); refresh() }
                            }
                        },
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.elevatedCardColors(
                            containerColor = if (notif.isRead) MaterialTheme.colorScheme.surface else MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                        ),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(Modifier.padding(14.dp), verticalAlignment = Alignment.Top) {
                            Icon(
                                Icons.Default.Notifications,
                                null,
                                tint = if (notif.isRead) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.primary,
                            )
                            Spacer(Modifier.width(12.dp))
                            Column(Modifier.weight(1f)) {
                                Text(notif.title, fontWeight = if (notif.isRead) FontWeight.Medium else FontWeight.Bold)
                                Spacer(Modifier.height(2.dp))
                                Text(notif.body, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            if (!notif.isRead) {
                                Box(Modifier.size(8.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primary))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ProfileScreen(
    profileRepository: ProfileRepository,
    authRepository: AuthRepository,
    onManageAddresses: () -> Unit,
    onNotificationsClick: () -> Unit,
    onSettingsClick: () -> Unit,
    onLoggedOut: () -> Unit,
) {
    var profile by remember { mutableStateOf<UserProfile?>(null) }
    var loading by remember { mutableStateOf(true) }
    var editDialog by remember { mutableStateOf(false) }
    var logoutDialog by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    fun refresh() {
        scope.launch {
            loading = true
            when (val res = profileRepository.getProfile()) {
                is AppResult.Success -> profile = res.data
                is AppResult.Error -> Unit
            }
            loading = false
        }
    }

    LaunchedEffect(Unit) { refresh() }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState()),
    ) {
        ShopTopBar("My Profile")
        if (loading && profile == null) {
            LoadingState()
            return@Column
        }
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            ElevatedCard(shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
                Row(modifier = Modifier.padding(18.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier.size(64.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primaryContainer),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(Icons.Default.Person, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(34.dp))
                    }
                    Spacer(Modifier.width(14.dp))
                    Column(Modifier.weight(1f)) {
                        Text(profile?.fullName ?: "Customer", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text(profile?.email.orEmpty(), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        profile?.phoneNumber?.takeIf { it.isNotBlank() }?.let {
                            Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                    IconButton(onClick = { editDialog = true }) {
                        Icon(Icons.Default.Edit, contentDescription = "Edit profile")
                    }
                }
            }

            ElevatedCard(shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
                Column {
                    ProfileMenuItem(Icons.Default.LocationOn, "Delivery Addresses", "Manage saved locations", onManageAddresses)
                    HorizontalDivider()
                    ProfileMenuItem(Icons.Default.Notifications, "Notifications", "Orders, payments & deliveries", onNotificationsClick)
                    HorizontalDivider()
                    ProfileMenuItem(Icons.Default.Settings, "Settings", "Theme, API info & preferences", onSettingsClick)
                }
            }

            OutlinedButton(
                onClick = { logoutDialog = true },
                modifier = Modifier.fillMaxWidth().height(50.dp),
                shape = RoundedCornerShape(12.dp),
            ) {
                Icon(Icons.Default.Logout, null, tint = ErrorColor)
                Spacer(Modifier.width(8.dp))
                Text("Sign Out", color = ErrorColor, fontWeight = FontWeight.SemiBold)
            }
        }
    }

    if (editDialog && profile != null) {
        val p = profile!!
        var first by remember { mutableStateOf(p.firstName) }
        var last by remember { mutableStateOf(p.lastName) }
        var phone by remember { mutableStateOf(p.phoneNumber) }
        var sms by remember { mutableStateOf(p.smsEnabled) }
        var email by remember { mutableStateOf(p.emailEnabled) }

        AlertDialog(
            onDismissRequest = { editDialog = false },
            title = { Text("Edit Profile") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(first, { first = it }, label = { Text("First name") }, singleLine = true)
                    OutlinedTextField(last, { last = it }, label = { Text("Last name") }, singleLine = true)
                    OutlinedTextField(phone, { phone = it }, label = { Text("Phone number") }, singleLine = true)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Switch(sms, { sms = it }); Spacer(Modifier.width(8.dp)); Text("SMS notifications")
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Switch(email, { email = it }); Spacer(Modifier.width(8.dp)); Text("Email notifications")
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    scope.launch {
                        profileRepository.updateProfile(first, last, phone, sms, email)
                        editDialog = false
                        refresh()
                    }
                }) { Text("Save") }
            },
            dismissButton = { TextButton(onClick = { editDialog = false }) { Text("Cancel") } },
        )
    }

    if (logoutDialog) {
        AlertDialog(
            onDismissRequest = { logoutDialog = false },
            title = { Text("Sign Out?") },
            text = { Text("Your JWT session will be revoked on the server and cleared from this device.") },
            confirmButton = {
                Button(
                    colors = ButtonDefaults.buttonColors(containerColor = ErrorColor),
                    onClick = {
                        logoutDialog = false
                        scope.launch { authRepository.logout(); onLoggedOut() }
                    },
                ) { Text("Sign Out") }
            },
            dismissButton = { TextButton(onClick = { logoutDialog = false }) { Text("Cancel") } },
        )
    }
}

@Composable
private fun ProfileMenuItem(icon: ImageVector, title: String, subtitle: String, onClick: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick).padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(icon, null, tint = MaterialTheme.colorScheme.primary)
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Text(title, fontWeight = FontWeight.SemiBold)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Icon(Icons.Default.ChevronRight, null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
fun SettingsScreen(
    sessionStore: SessionStore,
    onBack: () -> Unit,
    onHealthCheckClick: () -> Unit,
) {
    val darkMode by sessionStore.darkModeFlow.collectAsState(initial = false)
    val scope = rememberCoroutineScope()

    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        ShopTopBar("App Settings", onBack = onBack)
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            ElevatedCard(shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.DarkMode, null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text("Dark Theme", fontWeight = FontWeight.SemiBold)
                            Text("Switch between light and dark mode", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                    Switch(checked = darkMode, onCheckedChange = { scope.launch { sessionStore.setDarkMode(it) } })
                }
            }
            ElevatedCard(shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("Connection Info", fontWeight = FontWeight.Bold)
                    Text("Backend API: ${BuildConfig.API_BASE_URL}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("App Version: ${BuildConfig.VERSION_NAME}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("Debug Simulation: ${if (BuildConfig.ALLOW_PAYMENT_SIMULATION) "Enabled" else "Disabled"}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }

            // Test Backend Connection Button
            Button(
                onClick = onHealthCheckClick,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text("Test Backend Connection")
            }

        }
    }
}
