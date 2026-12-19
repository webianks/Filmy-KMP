package com.webianks.filmy.core.data.network

import com.webianks.filmy.core.domain.error.DataError
import com.webianks.filmy.core.domain.error.DataException
import io.ktor.client.network.sockets.ConnectTimeoutException
import io.ktor.client.network.sockets.SocketTimeoutException
import io.ktor.client.plugins.HttpRequestTimeoutException
import io.ktor.client.plugins.ResponseException
import kotlinx.coroutines.CancellationException
import kotlinx.io.IOException

suspend fun <T> safeCall(block: suspend () -> T): T = try {
    block()
} catch (e: CancellationException) {
    throw e
} catch (e: DataException) {
    throw e
} catch (e: Exception) {
    throw DataException(e.toDataError(), e)
}

internal fun Throwable.toDataError(): DataError = when (this) {
    is HttpRequestTimeoutException,
    is ConnectTimeoutException,
    is SocketTimeoutException -> DataError.REQUEST_TIMEOUT
    is ResponseException -> DataError.SERVER
    is IOException -> DataError.NO_INTERNET
    else -> DataError.UNKNOWN
}
