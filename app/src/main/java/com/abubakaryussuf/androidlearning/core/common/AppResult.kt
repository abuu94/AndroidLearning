package com.abubakaryussuf.androidlearning.core.common

import com.google.gson.Gson
import com.google.gson.JsonObject
import retrofit2.HttpException
import java.io.IOException
import java.text.NumberFormat
import java.util.Locale

sealed class AppResult<out T> {
    data class Success<T>(val data: T) : AppResult<T>()
    data class Error(val message: String, val code: String? = null) : AppResult<Nothing>()
}

object ErrorParser {
    private val gson = Gson()

    fun parse(throwable: Throwable): AppResult.Error {
        return when (throwable) {
            is HttpException -> {
                val raw = try {
                    throwable.response()?.errorBody()?.string()
                } catch (_: Exception) {
                    null
                }
                if (!raw.isNullOrBlank()) {
                    try {
                        val json = gson.fromJson(raw, JsonObject::class.java)
                        val errObj = json.getAsJsonObject("error")
                        if (errObj != null) {
                            val msg = errObj.get("message")?.asString ?: "Request failed (${throwable.code()})"
                            val code = errObj.get("code")?.asString
                            return AppResult.Error(msg, code)
                        }
                        if (json.has("detail")) {
                            return AppResult.Error(json.get("detail").asString)
                        }
                    } catch (_: Exception) {
                        // Fall through
                    }
                }
                AppResult.Error("Server returned error ${throwable.code()}")
            }
            is IOException -> AppResult.Error("Unable to reach server. Check that the backend is running.")
            else -> AppResult.Error(throwable.localizedMessage ?: "An unexpected error occurred.")
        }
    }
}

suspend fun <T> safeApiCall(block: suspend () -> T): AppResult<T> {
    return try {
        AppResult.Success(block())
    } catch (e: Exception) {
        ErrorParser.parse(e)
    }
}

object CurrencyFormatter {
    fun format(amount: String?, currency: String = "TZS"): String {
        val value = amount?.toBigDecimalOrNull() ?: return "$currency 0"
        val formatter = NumberFormat.getNumberInstance(Locale.US).apply {
            maximumFractionDigits = 0
            minimumFractionDigits = 0
        }
        return "$currency ${formatter.format(value)}"
    }
}
