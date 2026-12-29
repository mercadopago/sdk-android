package com.mercadopago.sdk.android.coremethods.data.remote.mappers

import com.mercadopago.sdk.android.coremethods.di.services.toDeviceInfo
import com.mercadopago.sdk.android.coremethods.domain.model.CardToken
import com.mercadopago.sdk.android.coremethods.domain.model.params.BuyerIdentificationParam
import com.mercadopago.sdk.android.coremethods.domain.model.params.GenerateCardTokenParams
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue
import com.mercadopago.sdk.core.coremethods.domain.model.CardToken as CoreCardToken

internal class CoreCardTokenMapperTest {
    private val buyerIdentification = BuyerIdentificationParam(name = "APRO", number = "12345678909", type = "CPF")
    private val newCard =
        GenerateCardTokenParams(
            cardNumber = "5031433215406351",
            securityCode = "123",
            expirationMonth = 11,
            expirationYear = 2030,
            buyerIdentification = buyerIdentification,
        )
    private val savedCard = GenerateCardTokenParams(cardId = "card-1", securityCode = "123")

    @Test
    fun `given a new card with the holder name when it is checked then the core supports it`() {
        assertTrue(newCard.isSupportedByCore())
    }

    @Test
    fun `given a new card without the holder name when it is checked then it keeps the legacy path`() {
        assertFalse(newCard.copy(buyerIdentification = null).isSupportedByCore())
        assertFalse(newCard.copy(buyerIdentification = buyerIdentification.copy(name = null)).isSupportedByCore())
    }

    @Test
    fun `given a saved card with the security code and no expiration when it is checked then the core supports it`() {
        assertTrue(savedCard.isSupportedByCore())
    }

    @Test
    fun `given a saved card with the expiration date when it is checked then it keeps the legacy path`() {
        assertFalse(savedCard.copy(expirationMonth = 11, expirationYear = 2030).isSupportedByCore())
    }

    @Test
    fun `given a saved card without the security code when it is checked then it keeps the legacy path`() {
        assertFalse(savedCard.copy(securityCode = null).isSupportedByCore())
        assertFalse(savedCard.copy(securityCode = "").isSupportedByCore())
    }

    @Test
    fun `given the expiration month and year when they are normalized then the date is MM slash YYYY`() {
        assertEquals("01/2031", toExpirationDate(expirationMonth = 1, expirationYear = 2031))
        assertEquals("11/2030", toExpirationDate(expirationMonth = 11, expirationYear = 2030))
    }

    @Test
    fun `given a core card token when it is mapped then the SDK token keeps token, last four digits and card id`() {
        val cardToken = CoreCardToken(token = "token-1", lastFourDigits = "6351", cardId = "card-1").toModel()

        assertEquals(CardToken(token = "token-1", cardId = "card-1", lastFourDigits = "6351"), cardToken)
    }

    @Test
    fun `given the token params when they are printed then no card data shows`() {
        val text = newCard.toString()

        assertEquals("GenerateCardTokenParams(***)", text)
        assertFalse(text.contains("5031433215406351"))
        assertFalse(text.contains("123"))
    }

    @Test
    fun `given no device info when it is read then the core gets null`() {
        assertNull(null.toDeviceInfo())
    }
}
