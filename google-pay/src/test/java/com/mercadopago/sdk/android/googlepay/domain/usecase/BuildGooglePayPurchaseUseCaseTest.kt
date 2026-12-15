package com.mercadopago.sdk.android.googlepay.domain.usecase

import com.mercadopago.sdk.android.domain.model.CountryCode
import com.mercadopago.sdk.android.googlepay.domain.model.GooglePayEnvironment
import com.mercadopago.sdk.android.googlepay.domain.model.GooglePayPurchase
import com.mercadopago.sdk.android.googlepay.domain.model.GooglePayPurchaseResult
import com.mercadopago.sdk.android.googlepay.domain.model.MPGooglePayErrorCode
import com.mercadopago.sdk.android.googlepay.domain.model.MPGooglePayMerchant
import com.mercadopago.sdk.android.googlepay.domain.model.MPGooglePayTransaction
import org.junit.Assert.assertEquals
import org.junit.Test

internal class BuildGooglePayPurchaseUseCaseTest {
    private val useCase = BuildGooglePayPurchaseUseCase()

    private fun build(
        transaction: MPGooglePayTransaction = MPGooglePayTransaction(totalPrice = "100.00"),
        country: CountryCode = CountryCode.BRA,
        merchant: MPGooglePayMerchant? = MPGooglePayMerchant(MERCHANT_ID, MERCHANT_NAME),
        environment: GooglePayEnvironment = GooglePayEnvironment.PRODUCTION,
    ) = useCase(transaction, country, merchant, environment)

    private fun assertInvalid(
        expectedMessage: String,
        result: GooglePayPurchaseResult,
    ) {
        val error = (result as GooglePayPurchaseResult.Invalid).error
        assertEquals(MPGooglePayErrorCode.INVALID_CONFIGURATION, error.code)
        assertEquals(expectedMessage, error.message)
    }

    @Test
    fun `when only the price is informed Then currency and country come from the SDK country`() {
        assertEquals(
            GooglePayPurchaseResult.Valid(
                GooglePayPurchase(
                    totalPrice = "100.00",
                    currencyCode = "BRL",
                    countryCode = "BR",
                    siteId = "MLB",
                    merchantId = MERCHANT_ID,
                    merchantName = MERCHANT_NAME,
                ),
            ),
            build(),
        )
    }

    @Test
    fun `when the price is an integer Then it is valid`() {
        assertEquals(
            "100",
            (build(MPGooglePayTransaction("100")) as GooglePayPurchaseResult.Valid).purchase.totalPrice,
        )
    }

    @Test
    fun `when the price has a comma or one decimal Then the configuration is invalid`() {
        assertInvalid("totalPrice must be an integer or have 2 decimals", build(MPGooglePayTransaction("100,00")))
        assertInvalid("totalPrice must be an integer or have 2 decimals", build(MPGooglePayTransaction("100.0")))
    }

    @Test
    fun `when the country has no fixed currency and none is informed Then the configuration is invalid`() {
        assertInvalid("currencyCode is required for this country", build(country = CountryCode.CRI))
    }

    @Test
    fun `when the country has no fixed currency and one is informed Then it is used`() {
        val result = build(MPGooglePayTransaction("10.00", currencyCode = "USD"), country = CountryCode.CRI)

        assertEquals("USD", (result as GooglePayPurchaseResult.Valid).purchase.currencyCode)
        assertEquals("CR", result.purchase.countryCode)
    }

    @Test
    fun `when the currency is not ISO 4217 or differs from the country Then the configuration is invalid`() {
        assertInvalid(
            "currencyCode must be an ISO 4217 code",
            build(MPGooglePayTransaction("1", currencyCode = "brl")),
        )
        assertInvalid(
            "currencyCode does not match the SDK country",
            build(MPGooglePayTransaction("1", currencyCode = "ARS")),
        )
    }

    @Test
    fun `when the country is not ISO 3166 or differs from the SDK Then the configuration is invalid`() {
        assertInvalid(
            "countryCode must be an ISO 3166-1 alpha-2 code",
            build(MPGooglePayTransaction("1", countryCode = "BRA")),
        )
        assertInvalid(
            "countryCode does not match the SDK country",
            build(MPGooglePayTransaction("1", countryCode = "AR")),
        )
    }

    @Test
    fun `when the currency has the ISO format but is not an ISO 4217 code Then the configuration is invalid`() {
        assertInvalid(
            "currencyCode must be an ISO 4217 code",
            build(MPGooglePayTransaction("1", currencyCode = "AAA"), country = CountryCode.CRI),
        )
    }

    @Test
    fun `when the informed currency and country match the SDK Then it is valid`() {
        val result = build(MPGooglePayTransaction("1.00", currencyCode = "BRL", countryCode = "BR"))

        assertEquals("BRL", (result as GooglePayPurchaseResult.Valid).purchase.currencyCode)
    }

    @Test
    fun `when production has no merchant Then the configuration is invalid`() {
        assertInvalid("merchant is required with a production public key", build(merchant = null))
    }

    @Test
    fun `when production has no valid merchant id Then the configuration is invalid`() {
        val message = "merchant id must have 12 to 18 characters with a production public key"
        assertInvalid(message, build(merchant = MPGooglePayMerchant(" ", MERCHANT_NAME)))
        assertInvalid(message, build(merchant = MPGooglePayMerchant("SHORT", MERCHANT_NAME)))
        assertInvalid(message, build(merchant = MPGooglePayMerchant("A".repeat(19), MERCHANT_NAME)))
    }

    @Test
    fun `when production has no merchant name Then the configuration is invalid`() {
        assertInvalid(
            "merchant name is required with a production public key",
            build(merchant = MPGooglePayMerchant(MERCHANT_ID, " ")),
        )
    }

    @Test
    fun `when the environment is test Then the merchant is optional`() {
        val result = build(merchant = null, environment = GooglePayEnvironment.TEST)

        val purchase = (result as GooglePayPurchaseResult.Valid).purchase

        assertEquals(null, purchase.merchantId)
        assertEquals(null, purchase.merchantName)
    }

    @Test
    fun `when the environment is test Then blank merchant values are dropped`() {
        val result = build(merchant = MPGooglePayMerchant(" ", ""), environment = GooglePayEnvironment.TEST)

        val purchase = (result as GooglePayPurchaseResult.Valid).purchase
        assertEquals(null, purchase.merchantId)
        assertEquals(null, purchase.merchantName)
    }

    private companion object {
        const val MERCHANT_ID = "BCR2DN4T12345678"
        const val MERCHANT_NAME = "Loja"
    }
}
