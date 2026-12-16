package com.mercadopago.sdk.android.googlepay.domain.model

import com.mercadopago.sdk.android.googlepay.domain.model.MPGooglePayErrorType.PAYMENT
import com.mercadopago.sdk.android.googlepay.domain.model.MPGooglePayErrorType.UNAVAILABLE
import org.junit.Assert.assertEquals
import org.junit.Test

internal class MPGooglePayErrorCodeTest {
    @Test
    fun `setup and availability codes are unavailable errors`() {
        listOf(
            MPGooglePayErrorCode.SDK_NOT_INITIALIZED,
            MPGooglePayErrorCode.INVALID_CONFIGURATION,
            MPGooglePayErrorCode.GOOGLE_PLAY_SERVICES_UNAVAILABLE,
            MPGooglePayErrorCode.WALLET_NOT_ENABLED,
            MPGooglePayErrorCode.NO_SUPPORTED_NETWORKS,
            MPGooglePayErrorCode.NO_ELIGIBLE_PAYMENT_METHOD,
            MPGooglePayErrorCode.WALLETS_FETCH_FAILED,
            MPGooglePayErrorCode.IS_READY_TO_PAY_FAILED,
        ).forEach { assertEquals(UNAVAILABLE, it.type) }
    }

    @Test
    fun `failures after the click are payment errors`() {
        listOf(
            MPGooglePayErrorCode.GOOGLE_PAY_DEVELOPER_ERROR,
            MPGooglePayErrorCode.GOOGLE_PAY_INTERNAL_ERROR,
            MPGooglePayErrorCode.GOOGLE_PAY_ERROR,
            MPGooglePayErrorCode.UNSUPPORTED_CARD_NETWORK,
            MPGooglePayErrorCode.TOKENIZATION_FAILED,
            MPGooglePayErrorCode.NETWORK_ERROR,
            MPGooglePayErrorCode.FLOW_INTERRUPTED,
        ).forEach { assertEquals(PAYMENT, it.type) }
    }
}
