package com.mercadopago.sdk.android.googlepay.domain.model

import org.junit.Assert.assertEquals
import org.junit.Test

internal class MPGooglePayErrorTest {
    @Test
    fun `when the code is unavailable Then the error type is unavailable`() {
        val error = MPGooglePayError(MPGooglePayErrorCode.WALLET_NOT_ENABLED, "wallet not enabled")

        assertEquals(MPGooglePayErrorType.UNAVAILABLE, error.type)
    }

    @Test
    fun `when the code is a payment failure Then the error type is payment`() {
        val error = MPGooglePayError(MPGooglePayErrorCode.NETWORK_ERROR, "timeout")

        assertEquals(MPGooglePayErrorType.PAYMENT, error.type)
    }
}
