package com.anantdesai.vehiclepractice.domain

sealed interface DataResult<out T> {
    data class Success<T>(val data: T) : DataResult<T>
    data class Failure(val error: DataError) : DataResult<Nothing>
}

enum class DataError { NO_CONNECTION, NOT_FOUND, SERVER, INVALID_DATA, UNKNOWN }
