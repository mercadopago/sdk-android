package com.mercadopago.sdk.android.googlepay.domain.model

import org.junit.Assert.assertEquals
import org.junit.Test

internal class MPGooglePayErrorTypeTest {
    @Test
    fun `error types are unavailable and payment`() {
        assertEquals(
            listOf(MPGooglePayErrorType.UNAVAILABLE, MPGooglePayErrorType.PAYMENT),
            MPGooglePayErrorType.entries,
        )
    }
}
