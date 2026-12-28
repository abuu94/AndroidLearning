
package com.abubakaryussuf.androidlearning.feature.health

import android.util.Log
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
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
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
import java.util.concurrent.TimeUnit

data class HealthCheckUiState(
    val isLoading: Boolean = true,
    val error: String? = null,
    val response: HealthCheckResponseDto? = null,
)

private suspend fun runDirectOkHttpTest(): String =
    withContext(Dispatchers.IO) {

        val client = OkHttpClient.Builder()
            .connectTimeout(10, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .build()

        val request = Request.Builder()
            .url("http://10.0.2.2:8000/api/v1/health/")
            .get()
            .build()

        try {
            client.newCall(request).execute().use { response ->
                val body = response.body?.string().orEmpty()

                Log.d(
                    "DirectOkHttpTest",
                    "HTTP ${response.code}: $body"
                )

                "HTTP ${response.code}\n$body"
            }
        } catch (e: Exception) {
            Log.e("DirectOkHttpTest", "Connection failed", e)
            "ERROR: ${e.javaClass.simpleName}: ${e.message}"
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

    init {
        checkHealth()
    }

    fun checkHealth() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isLoading = true,
                error = null,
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
                    state.isLoading -> {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            CircularProgressIndicator()
                            Text("Checking backend connection...")
                        }
                    }

                    else -> {
                        val errorMessage = state.error
                        val response = state.response

                        when {
                            errorMessage != null -> {
                                Text(
                                    text = "Connection Failed",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.error,
                                )

                                Text(
                                    text = errorMessage,
                                    color = MaterialTheme.colorScheme.error,
                                )
                            }

                            response != null -> {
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
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        Button(
            onClick = viewModel::checkHealth,
            enabled = !state.isLoading,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text("Check Connection Again")
        }

        Spacer(modifier = Modifier.height(12.dp))

        Button(
            onClick = viewModel::testDirectOkHttp,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text("Run Direct OkHttp Test")
        }
    }
}
