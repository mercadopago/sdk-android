package com.mercadopago.sdk.android.googlepay.domain.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

internal class MPGooglePayResultTest {
    private val token = MPGooglePayToken(
        tokenId = "TOKEN",
        bin = "411111",
        paymentMethodId = "visa",
        cardType = MPGooglePayCardType.CREDIT_CARD,
        cardDescription = "Visa •••• 1111",
    )

    @Test
    fun `when the payment is tokenized Then success carries the token`() {
        val result: MPGooglePayResult<MPGooglePayToken> = MPGooglePayResult.Success(token)

        assertEquals(token, (result as MPGooglePayResult.Success).data)
        assertEquals("visa", result.data.paymentMethodId)
        assertEquals(MPGooglePayCardType.CREDIT_CARD, result.data.cardType)
    }

    @Test
    fun `when Google does not inform the description Then it is null`() {
        assertNull(token.copy(cardDescription = null).cardDescription)
    }

    @Test
    fun `when the result is an error Then it carries the error`() {
        val error = MPGooglePayError(MPGooglePayErrorCode.TOKENIZATION_FAILED, "tokenize failed")

        assertEquals(error, (MPGooglePayResult.Error(error) as MPGooglePayResult.Error).error)
    }

    @Test
    fun `card types are credit, debit, prepaid and unknown`() {
        assertEquals(
            listOf(
                MPGooglePayCardType.CREDIT_CARD,
                MPGooglePayCardType.DEBIT_CARD,
                MPGooglePayCardType.PREPAID_CARD,
                MPGooglePayCardType.UNKNOWN,
            ),
            MPGooglePayCardType.entries,
        )
    }
}
