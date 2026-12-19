package com.webianks.filmy.core.data.network

import com.webianks.filmy.core.domain.error.DataError
import com.webianks.filmy.core.domain.error.DataException
import io.ktor.client.plugins.HttpRequestTimeoutException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.test.runTest
import kotlinx.io.IOException
import kotlinx.serialization.SerializationException
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertSame

class SafeCallTest {

    private suspend fun errorFrom(failure: Exception): DataError =
        assertFailsWith<DataException> { safeCall<Unit> { throw failure } }.error

    @Test
    fun `a timeout`() = runTest {
        assertEquals(DataError.REQUEST_TIMEOUT, errorFrom(HttpRequestTimeoutException("https://x", 1_000)))
    }

    @Test
    fun `no connection`() = runTest {
        assertEquals(DataError.NO_INTERNET, errorFrom(IOException("offline")))
    }

    @Test
    fun `anything else`() = runTest {
        assertEquals(DataError.UNKNOWN, errorFrom(SerializationException("bad json")))
    }

    @Test
    fun `a data exception passes through`() = runTest {
        val original = DataException(DataError.SERVER)

        assertSame(original, assertFailsWith<DataException> { safeCall<Unit> { throw original } })
    }

    @Test
    fun `cancellation is not an error`() = runTest {
        assertFailsWith<CancellationException> { safeCall<Unit> { throw CancellationException("gone") } }
    }

    @Test
    fun `a result comes back as it is`() = runTest {
        assertEquals(42, safeCall { 42 })
    }
}
