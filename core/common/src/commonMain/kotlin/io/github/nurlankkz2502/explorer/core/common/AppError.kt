package io.github.nurlankkz2502.explorer.core.common

sealed interface AppError {
    data object NoConnection : AppError
    data object NotFound : AppError

    /** GitHub API rate limit for unauthenticated clients (10 search requests per minute). */
    data object RateLimited : AppError
    data class Server(val code: Int) : AppError
    data class Unknown(val message: String?) : AppError
}
