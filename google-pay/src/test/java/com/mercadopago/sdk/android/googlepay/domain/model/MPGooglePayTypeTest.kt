package com.mercadopago.sdk.android.googlepay.domain.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

internal class MPGooglePayTypeTest {
    @Test
    fun `when the token mode is created Then it carries the transaction`() {
        val transaction = MPGooglePayTransaction(totalPrice = "100.00")

        val type: MPGooglePayType<MPGooglePayToken> = MPGooglePayType.Token(transaction)

        assertEquals(transaction, (type as MPGooglePayType.Token).transaction)
    }

    @Test
    fun `when only the price is informed Then currency and country come from the SDK`() {
        val transaction = MPGooglePayTransaction(totalPrice = "100.00")

        assertNull(transaction.currencyCode)
        assertNull(transaction.countryCode)
    }
}
