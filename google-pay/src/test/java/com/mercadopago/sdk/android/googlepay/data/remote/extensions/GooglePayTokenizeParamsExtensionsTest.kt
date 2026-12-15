package com.mercadopago.sdk.android.googlepay.data.remote.extensions

import com.mercadopago.sdk.android.googlepay.domain.model.GooglePayTokenizeParams
import org.junit.Assert.assertEquals
import org.junit.Test

internal class GooglePayTokenizeParamsExtensionsTest {
    private fun params(
        testStatus: String?,
    ) = GooglePayTokenizeParams(
        payload = "payload",
        siteId = "MLB",
        publicKey = "TEST-public-key",
        testStatus = testStatus,
    )

    @Test
    fun `when there is a test status Then all tokenize headers are built`() {
        assertEquals(
            mapOf(
                "X-Request-Id" to "REQUEST-ID",
                "X-Caller-SiteId" to "MLB",
                "X-Public-Key" to "TEST-public-key",
                "X-Test-Status" to "APRO",
            ),
            params(testStatus = "APRO").tokenizeHeaders(requestId = "REQUEST-ID"),
        )
    }

    @Test
    fun `when there is no test status Then the test status header is not sent`() {
        assertEquals(
            setOf("X-Request-Id", "X-Caller-SiteId", "X-Public-Key"),
            params(testStatus = null).tokenizeHeaders(requestId = "REQUEST-ID").keys,
        )
    }
}
