package io.github.nurlankkz2502.explorer.core.common

import kotlin.coroutines.cancellation.CancellationException

/** Result type shared by data and domain layers. UI never sees raw exceptions. */
sealed interface AppResult<out T> {
    data class Success<out T>(val value: T) : AppResult<T>
    data class Failure(val error: AppError) : AppResult<Nothing>
}

inline fun <T, R> AppResult<T>.map(transform: (T) -> R): AppResult<R> = when (this) {
    is AppResult.Success -> AppResult.Success(transform(value))
    is AppResult.Failure -> this
}

inline fun <T> AppResult<T>.onSuccess(action: (T) -> Unit): AppResult<T> {
    if (this is AppResult.Success) action(value)
    return this
}

inline fun <T> AppResult<T>.onFailure(action: (AppError) -> Unit): AppResult<T> {
    if (this is AppResult.Failure) action(error)
    return this
}

/**
 * Runs [block] and converts exceptions into [AppResult.Failure] via [mapError].
 * [CancellationException] is always rethrown so structured concurrency keeps working.
 */
inline fun <T> resultOf(mapError: (Throwable) -> AppError = { AppError.Unknown(it.message) }, block: () -> T): AppResult<T> =
    try {
        AppResult.Success(block())
    } catch (e: CancellationException) {
        throw e
    } catch (e: Throwable) {
        AppResult.Failure(mapError(e))
    }
