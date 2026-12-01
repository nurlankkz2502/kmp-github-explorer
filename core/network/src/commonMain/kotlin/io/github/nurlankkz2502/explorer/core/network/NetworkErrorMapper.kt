package io.github.nurlankkz2502.explorer.core.network

import io.github.nurlankkz2502.explorer.core.common.AppError
import io.ktor.client.network.sockets.ConnectTimeoutException
import io.ktor.client.plugins.HttpRequestTimeoutException
import io.ktor.client.plugins.ResponseException
import io.ktor.utils.io.errors.IOException

/** Maps Ktor/transport exceptions to domain-level [AppError]s. */
fun Throwable.toAppError(): AppError = when (this) {
    is ResponseException -> when (response.status.value) {
        404 -> AppError.NotFound
        403, 429 -> AppError.RateLimited
        else -> AppError.Server(response.status.value)
    }
    is HttpRequestTimeoutException, is ConnectTimeoutException, is IOException -> AppError.NoConnection
    else -> AppError.Unknown(message)
}
