
package com.abubakaryussuf.androidlearning.feature.health

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.security.NetworkSecurityPolicy
import android.util.Log
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.abubakaryussuf.androidlearning.BuildConfig
import com.abubakaryussuf.androidlearning.core.common.AppResult
import com.abubakaryussuf.androidlearning.data.remote.dto.HealthCheckResponseDto
import com.abubakaryussuf.androidlearning.data.repository.HealthRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.net.URL
import java.util.concurrent.TimeUnit

data class HealthCheckUiState(
    val isLoading: Boolean = false,
    val error: String? = null,
    val response: HealthCheckResponseDto? = null,
)

private suspend fun runDirectOkHttpTest(): String =
    withContext(Dispatchers.IO) {

        val client = OkHttpClient.Builder()
            .connectTimeout(10, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .build()

        val baseUrl = BuildConfig.API_BASE_URL
        val healthUrl = "${baseUrl}health/"
        val host = URL(healthUrl).host

        val cleartextPermitted =
            NetworkSecurityPolicy.getInstance()
                .isCleartextTrafficPermitted(host)

        val diagnostics = """
            URL: $healthUrl
            Host: $host
            Cleartext permitted: $cleartextPermitted
        """.trimIndent()

        try {
            val request = Request.Builder()
                .url(healthUrl)
                .get()
                .build()

            client.newCall(request).execute().use { response ->
                val body = response.body?.string().orEmpty()

                """
                    $diagnostics

                    HTTP STATUS: ${response.code}

                    RESPONSE:
                    $body
                """.trimIndent()
            }

        } catch (e: Exception) {
            Log.e("DirectOkHttpTest", "Connection failed", e)

            """
                $diagnostics

                CONNECTION ERROR:
                ${e.javaClass.simpleName}: ${e.message}
            """.trimIndent()

        } finally {
            client.dispatcher.executorService.shutdown()
            client.connectionPool.evictAll()
        }
    }

class HealthCheckViewModel(
    private val healthRepository: HealthRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(HealthCheckUiState())
    val uiState: StateFlow<HealthCheckUiState> = _uiState.asStateFlow()

    // Do not automatically call the API here.
    // The screen must obtain local network permission first.

    fun checkHealth() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isLoading = true,
                error = null,
                response = null,
            )

            when (val result = healthRepository.checkHealth()) {
                is AppResult.Success -> {
                    _uiState.value = HealthCheckUiState(
                        isLoading = false,
                        response = result.data,
                    )
                }

                is AppResult.Error -> {
                    _uiState.value = HealthCheckUiState(
                        isLoading = false,
                        error = result.message,
                    )
                }
            }
        }
    }

    fun testDirectOkHttp() {
        viewModelScope.launch {
            val result = runDirectOkHttpTest()
            Log.d("DirectOkHttpTest", "Final result: $result")
        }
    }
}

@Composable
fun HealthCheckScreen(
    viewModel: HealthCheckViewModel,
) {
    val state by viewModel.uiState.collectAsState()
    val context = LocalContext.current

    // Android 17 (API 37) requires ACCESS_LOCAL_NETWORK.
    // Older Android versions only require INTERNET for this use case.
    val requiresLocalNetworkPermission =
        Build.VERSION.SDK_INT >= 37

    var hasLocalNetworkPermission by remember {
        mutableStateOf(
            !requiresLocalNetworkPermission ||
                ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.ACCESS_LOCAL_NETWORK,
                ) == PackageManager.PERMISSION_GRANTED
        )
    }

    var permissionDenied by remember {
        mutableStateOf(false)
    }

    val permissionLauncher =
        rememberLauncherForActivityResult(
            contract = ActivityResultContracts.RequestPermission(),
        ) { isGranted ->

            hasLocalNetworkPermission = isGranted
            permissionDenied = !isGranted

            if (isGranted) {
                Log.d(
                    "LocalNetworkPermission",
                    "ACCESS_LOCAL_NETWORK granted",
                )
            } else {
                Log.w(
                    "LocalNetworkPermission",
                    "ACCESS_LOCAL_NETWORK denied",
                )
            }
        }

    // Start the initial health check only after permission is available.
    LaunchedEffect(hasLocalNetworkPermission) {
        if (hasLocalNetworkPermission) {
            viewModel.checkHealth()
        }
    }

    fun requestPermissionIfNeeded() {
        if (hasLocalNetworkPermission) {
            viewModel.checkHealth()
        } else if (requiresLocalNetworkPermission) {
            permissionLauncher.launch(
                Manifest.permission.ACCESS_LOCAL_NETWORK,
            )
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text(
            text = "Backend Connection",
            style = MaterialTheme.typography.headlineSmall,
        )

        Spacer(modifier = Modifier.height(20.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceVariant,
            ),
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                when {
                    !hasLocalNetworkPermission -> {
                        Text(
                            text = "Local Network Permission Required",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.error,
                        )

                        Text(
                            text = "ShopLocal needs permission to connect " +
                                "to your local development backend.",
                        )

                        if (permissionDenied) {
                            Text(
                                text = "Permission was denied. " +
                                    "Please allow it to continue.",
                                color = MaterialTheme.colorScheme.error,
                            )
                        }
                    }

                    state.isLoading -> {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            CircularProgressIndicator()
                            Text("Checking backend connection...")
                        }
                    }

                    state.error != null -> {
                        Text(
                            text = "Connection Failed",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.error,
                        )

                        Text(
                            text = state.error.orEmpty(),
                            color = MaterialTheme.colorScheme.error,
                        )
                    }

                    state.response != null -> {
                        val response = state.response!!

                        Text(
                            text = "Connection Successful",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.primary,
                        )

                        Text("API Status: ${response.status}")
                        Text("Database: ${response.database}")
                        Text("Service: ${response.service}")
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        Button(
            onClick = {
                requestPermissionIfNeeded()
            },
            enabled = !state.isLoading,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(
                if (hasLocalNetworkPermission) {
                    "Check Connection Again"
                } else {
                    "Grant Local Network Permission"
                }
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        Button(
            onClick = {
                if (hasLocalNetworkPermission) {
                    viewModel.testDirectOkHttp()
                } else if (requiresLocalNetworkPermission) {
                    permissionLauncher.launch(
                        Manifest.permission.ACCESS_LOCAL_NETWORK,
                    )
                }
            },
            enabled = !state.isLoading,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text("Run Direct OkHttp Test")
        }
    }
}
