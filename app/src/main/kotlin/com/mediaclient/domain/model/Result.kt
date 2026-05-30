package com.mediaclient.domain.model

sealed class Result<out T> {
    data class Success<T>(val data: T) : Result<T>()
    data class Error(val error: AppError) : Result<Nothing>()
}

sealed class AppError {
    data class NetworkError(val message: String, val cause: Throwable? = null) : AppError()
    data class AuthenticationError(val message: String) : AppError()
    data class DataError(val message: String) : AppError()
    data class StorageError(val message: String) : AppError()
}

fun AppError.toUserMessage(): String {
    return when (this) {
        is AppError.NetworkError -> "Network error: ${message ?: "Unknown error"}. Check connection."
        is AppError.AuthenticationError -> message
        is AppError.DataError -> "Unable to load data. Please try again."
        is AppError.StorageError -> "Storage error occurred. Please check device storage."
    }
}
