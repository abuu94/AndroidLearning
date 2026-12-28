package com.abubakaryussuf.androidlearning.core.network

import com.abubakaryussuf.androidlearning.BuildConfig
import com.abubakaryussuf.androidlearning.core.datastore.SessionStore
import com.abubakaryussuf.androidlearning.data.remote.dto.RefreshRequestDto
import kotlinx.coroutines.runBlocking
import okhttp3.Authenticator
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import okhttp3.Route
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit
import android.util.Log

class AuthInterceptor(private val sessionStore: SessionStore) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val original = chain.request()
        val path = original.url.encodedPath
        if (path.endsWith("/auth/login/") || path.endsWith("/auth/register/") || path.endsWith("/auth/token/refresh/")) {
            return chain.proceed(original)
        }
        val token = sessionStore.getAccessTokenBlocking()
        val req = if (!token.isNullOrBlank()) {
            original.newBuilder()
                .header("Authorization", "Bearer $token")
                .build()
        } else {
            original
        }
        return chain.proceed(req)
    }
}

class TokenRefreshAuthenticator(
    private val sessionStore: SessionStore,
    private val refreshApiProvider: () -> ShopApiService,
) : Authenticator {
    @Synchronized
    override fun authenticate(route: Route?, response: Response): Request? {
        if (responseCount(response) >= 2) return null
        val path = response.request.url.encodedPath
        if (path.contains("/auth/token/refresh/") || path.contains("/auth/login/")) return null

        val refreshToken = sessionStore.getRefreshTokenBlocking() ?: return null
        return try {
            val refreshResp = refreshApiProvider().refreshTokenSync(RefreshRequestDto(refreshToken)).execute()
            val body = refreshResp.body()
            if (refreshResp.isSuccessful && body != null && body.access.isNotBlank()) {
                val newRefresh = body.refresh ?: refreshToken
                runBlocking { sessionStore.saveTokens(body.access, newRefresh) }
                response.request.newBuilder()
                    .header("Authorization", "Bearer ${body.access}")
                    .build()
            } else {
                runBlocking { sessionStore.clearTokens() }
                null
            }
        } catch (_: Exception) {
            null
        }
    }

    private fun responseCount(response: Response): Int {
        var result = 1
        var prior = response.priorResponse
        while (prior != null) {
            result++
            prior = prior.priorResponse
        }
        return result
    }
}



object RetrofitFactory {


    fun create(sessionStore: SessionStore): ShopApiService {
        Log.d(
            "ApiConfig",
            "API_BASE_URL = ${BuildConfig.API_BASE_URL}"
        )
        val logging = HttpLoggingInterceptor().apply {
            // Never log Authorization headers or sensitive credentials
            level = if (BuildConfig.DEBUG) HttpLoggingInterceptor.Level.BASIC else HttpLoggingInterceptor.Level.NONE
            redactHeader("Authorization")
        }

        val plainClient = OkHttpClient.Builder()
            .connectTimeout(20, TimeUnit.SECONDS)
            .readTimeout(25, TimeUnit.SECONDS)
            .writeTimeout(25, TimeUnit.SECONDS)
            .build()

        val refreshApi = Retrofit.Builder()
            .baseUrl(BuildConfig.API_BASE_URL)
            .client(plainClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ShopApiService::class.java)

  

        // Temporary public client for network diagnostics
        val publicClient = OkHttpClient.Builder()
            .addInterceptor(logging)
            .connectTimeout(20, TimeUnit.SECONDS)
            .readTimeout(25, TimeUnit.SECONDS)
            .writeTimeout(25, TimeUnit.SECONDS)
            .build()

        // Authenticated client - keep existing authentication configuration
        val authClient = OkHttpClient.Builder()
            .addInterceptor(AuthInterceptor(sessionStore))
            .authenticator(TokenRefreshAuthenticator(sessionStore) { refreshApi })
            .addInterceptor(logging)
            .connectTimeout(20, TimeUnit.SECONDS)
            .readTimeout(25, TimeUnit.SECONDS)
            .writeTimeout(25, TimeUnit.SECONDS)
            .build()

        return Retrofit.Builder()
            .baseUrl(BuildConfig.API_BASE_URL)
            .client(publicClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ShopApiService::class.java)
    }
}
