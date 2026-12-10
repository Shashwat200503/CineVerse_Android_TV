package com.cineverse.tv.util

import android.util.Log
import com.cineverse.tv.domain.model.UiState
import retrofit2.HttpException
import java.io.IOException
import java.net.UnknownHostException
import javax.net.ssl.SSLException
import kotlin.coroutines.cancellation.CancellationException

private const val TAG = "CineVerse"

suspend fun <T> safeCall(block: suspend () -> T): UiState<T> = try {
    UiState.Success(block())
} catch (e: CancellationException) {
    throw e
} catch (e: SSLException) {
    Log.w(TAG, "SSL error", e)
    UiState.Error("Secure connection failed. Check the device date and time.")
} catch (e: UnknownHostException) {
    Log.w(TAG, "No network", e)
    UiState.Error("No internet connection. Check your network and try again.")
} catch (e: IOException) {
    Log.w(TAG, "Network error", e)
    UiState.Error("Network problem. Check your connection and try again.")
} catch (e: HttpException) {
    Log.w(TAG, "HTTP ${e.code()}", e)
    UiState.Error(
        when (e.code()) {
            401 -> "Invalid API key."
            404 -> "Content not found."
            429 -> "Too many requests. Please wait a moment."
            in 500..599 -> "Server error. Please try later."
            else -> "Request failed (${e.code()})."
        }
    )
} catch (e: Exception) {
    Log.w(TAG, "Unexpected error", e)
    UiState.Error("Something went wrong.")
}