package com.mercadopago.sdk.android.googlepay.domain.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test

internal class MPGooglePayTokenTest {
    private val token = MPGooglePayToken(
        tokenId = "a1b2c3d4e5",
        bin = "411111",
        paymentMethodId = "visa",
        cardType = MPGooglePayCardType.CREDIT_CARD,
        cardDescription = "Visa •••• 1111",
    )

    @Test
    fun `when the token is printed Then the token id is not exposed`() {
        assertFalse(token.toString().contains("a1b2c3d4e5"))
    }

    @Test
    fun `when the token is printed Then the card description is not exposed`() {
        assertFalse(token.toString().contains("Visa •••• 1111"))
    }

    @Test
    fun `when the token is printed Then only the non sensitive fields are shown`() {
        assertEquals(
            "MPGooglePayToken(bin=411111, paymentMethodId=visa, cardType=CREDIT_CARD)",
            token.toString(),
        )
    }
}
