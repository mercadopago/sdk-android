package com.mercadopago.sdk.android.googlepay.data.remote.mapper

import com.mercadopago.sdk.android.googlepay.data.remote.response.GooglePaySupportedPaymentMethodResponse
import com.mercadopago.sdk.android.googlepay.data.remote.response.GooglePayWalletResponse
import com.mercadopago.sdk.android.googlepay.domain.model.GooglePayCardNetwork
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

internal class GooglePayWalletsMapperTest {
    @Test
    fun `the google_pay wallet maps its payment methods to card networks`() {
        val wallets = listOf(
            wallet("mercadopago_wallet", "visa"),
            wallet("google_pay", "visa", "master", "amex"),
        )

        assertEquals(
            setOf(GooglePayCardNetwork.VISA, GooglePayCardNetwork.MASTER, GooglePayCardNetwork.AMEX),
            wallets.toGooglePayNetworks(),
        )
    }

    @Test
    fun `without a google_pay wallet there are no networks`() {
        assertNull(listOf(wallet("mercadopago_wallet", "visa")).toGooglePayNetworks())
    }

    @Test
    fun `unknown and missing payment method ids are left out`() {
        val wallets = listOf(wallet("google_pay", "elo", null, "amex"))

        assertEquals(setOf(GooglePayCardNetwork.AMEX), wallets.toGooglePayNetworks())
    }

    private fun wallet(
        code: String,
        vararg ids: String?,
    ) = GooglePayWalletResponse(
        code = code,
        supportedPaymentMethods = ids.map { GooglePaySupportedPaymentMethodResponse(id = it) },
    )
}
