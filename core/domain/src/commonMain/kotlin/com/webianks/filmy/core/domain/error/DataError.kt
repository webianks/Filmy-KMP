package com.webianks.filmy.core.domain.error

enum class DataError {
    NO_INTERNET,
    REQUEST_TIMEOUT,
    SERVER,
    UNKNOWN,
}

class DataException(val error: DataError, cause: Throwable? = null) : Exception(cause)
