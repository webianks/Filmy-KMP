package com.webianks.filmy.core.ui

import com.webianks.filmy.core.domain.error.DataError
import com.webianks.filmy.core.domain.error.DataException
import com.webianks.filmy.core.ui.resources.Res
import com.webianks.filmy.core.ui.resources.error_generic
import com.webianks.filmy.core.ui.resources.error_no_internet
import com.webianks.filmy.core.ui.resources.error_server
import com.webianks.filmy.core.ui.resources.error_timeout
import org.jetbrains.compose.resources.StringResource

fun Throwable.toUserMessage(): StringResource = when ((this as? DataException)?.error) {
    DataError.REQUEST_TIMEOUT -> Res.string.error_timeout
    DataError.NO_INTERNET -> Res.string.error_no_internet
    DataError.SERVER -> Res.string.error_server
    DataError.UNKNOWN, null -> Res.string.error_generic
}
