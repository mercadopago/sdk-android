package com.mercadopago.sdk.android.googlepay.domain.extensions

import com.mercadopago.sdk.android.googlepay.domain.model.GooglePayAvailability
import com.mercadopago.sdk.android.googlepay.domain.model.GooglePayCardNetwork
import com.mercadopago.sdk.android.googlepay.domain.model.GooglePayReadyToPayResult
import com.mercadopago.sdk.android.googlepay.domain.model.MPGooglePayErrorCode
import org.junit.Assert.assertEquals
import org.junit.Test

internal class GooglePayReadyToPayResultExtensionsTest {
    private val networks = setOf(GooglePayCardNetwork.VISA)

    @Test
    fun `when google is ready Then it is available with the networks`() {
        assertEquals(
            GooglePayAvailability.Available(networks),
            GooglePayReadyToPayResult.Ready.toAvailability(networks),
        )
    }

    @Test
    fun `when google is not ready Then there is no eligible payment method`() {
        assertEquals(
            GooglePayAvailability.Unavailable(MPGooglePayErrorCode.NO_ELIGIBLE_PAYMENT_METHOD),
            GooglePayReadyToPayResult.NotReady.toAvailability(networks),
        )
    }

    @Test
    fun `when google fails Then is ready to pay failed`() {
        assertEquals(
            GooglePayAvailability.Unavailable(MPGooglePayErrorCode.IS_READY_TO_PAY_FAILED),
            GooglePayReadyToPayResult.Failed.toAvailability(networks),
        )
    }
}
