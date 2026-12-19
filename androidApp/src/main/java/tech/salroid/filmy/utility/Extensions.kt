package tech.salroid.filmy.utility

import androidx.annotation.StringRes
import retrofit2.HttpException
import tech.salroid.filmy.R
import java.io.IOException
import java.net.SocketTimeoutException

/**
 * Maps a network/parsing failure to copy a user can act on, instead of the
 * raw exception message (e.g. "Unable to resolve host ...") that Retrofit/
 * OkHttp throwables carry by default.
 */
@StringRes
fun Throwable.toUserMessageRes(): Int = when (this) {
    is SocketTimeoutException -> R.string.error_timeout
    is IOException -> R.string.error_no_internet
    is HttpException -> R.string.error_server
    else -> R.string.error_generic
}
