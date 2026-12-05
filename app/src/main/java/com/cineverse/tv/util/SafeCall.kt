package com.cineverse.tv.util

import com.cineverse.tv.domain.model.UiState
import retrofit2.HttpException
import java.io.IOException
import kotlin.coroutines.cancellation.CancellationException

suspend fun <T> safeCall(block: suspend () -> T): UiState<T> = try {
    UiState.Success(block())
} catch (e: CancellationException) {
    throw e
} catch (e: IOException) {
    UiState.Error("No internet connection. Check your network and try again.")
} catch (e: HttpException) {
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
    UiState.Error("Something went wrong.")
}
