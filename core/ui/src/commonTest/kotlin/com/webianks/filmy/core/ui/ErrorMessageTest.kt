package com.webianks.filmy.core.ui

import com.webianks.filmy.core.domain.error.DataError
import com.webianks.filmy.core.domain.error.DataException
import com.webianks.filmy.core.ui.resources.Res
import com.webianks.filmy.core.ui.resources.error_generic
import com.webianks.filmy.core.ui.resources.error_no_internet
import com.webianks.filmy.core.ui.resources.error_server
import com.webianks.filmy.core.ui.resources.error_timeout
import kotlin.test.Test
import kotlin.test.assertEquals

class ErrorMessageTest {

    @Test
    fun `each data error has its own message`() {
        assertEquals(Res.string.error_timeout, DataException(DataError.REQUEST_TIMEOUT).toUserMessage())
        assertEquals(Res.string.error_no_internet, DataException(DataError.NO_INTERNET).toUserMessage())
        assertEquals(Res.string.error_server, DataException(DataError.SERVER).toUserMessage())
        assertEquals(Res.string.error_generic, DataException(DataError.UNKNOWN).toUserMessage())
    }

    @Test
    fun `any other throwable gets the generic message`() {
        assertEquals(Res.string.error_generic, IllegalStateException("boom").toUserMessage())
    }
}
