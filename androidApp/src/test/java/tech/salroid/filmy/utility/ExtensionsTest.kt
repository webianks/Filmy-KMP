package tech.salroid.filmy.utility

import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Test
import tech.salroid.filmy.R
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import retrofit2.HttpException
import retrofit2.Response
import java.io.IOException
import java.net.SocketTimeoutException

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class ExtensionsTest {

    // --- toUserMessageRes ---

    @Test
    fun `toUserMessageRes maps SocketTimeoutException to a timeout message`() {
        assertEquals(R.string.error_timeout, SocketTimeoutException().toUserMessageRes())
    }

    @Test
    fun `toUserMessageRes maps a generic IOException to a no-internet message`() {
        assertEquals(R.string.error_no_internet, IOException().toUserMessageRes())
    }

    @Test
    fun `toUserMessageRes maps HttpException to a server-side message`() {
        val httpException = HttpException(Response.error<Any>(500, "".toResponseBody(null)))

        assertEquals(R.string.error_server, httpException.toUserMessageRes())
    }

    @Test
    fun `toUserMessageRes maps any other throwable to a generic message`() {
        assertEquals(R.string.error_generic, RuntimeException("oops").toUserMessageRes())
    }
}
