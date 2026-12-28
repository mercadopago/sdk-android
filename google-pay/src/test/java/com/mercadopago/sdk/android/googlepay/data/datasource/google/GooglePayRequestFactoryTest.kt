package com.mercadopago.sdk.android.googlepay.data.datasource.google

import com.google.gson.JsonObject
import com.google.gson.JsonParser
import com.mercadopago.sdk.android.googlepay.domain.model.GooglePayCardNetwork
import com.mercadopago.sdk.android.googlepay.domain.model.GooglePayPurchase
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

internal class GooglePayRequestFactoryTest {
    private val factory = GooglePayRequestFactory()
    private val networks = setOf(GooglePayCardNetwork.MASTER, GooglePayCardNetwork.VISA)
    private val purchase = GooglePayPurchase(
        totalPrice = "100.00",
        currencyCode = "BRL",
        countryCode = "BR",
        siteId = "MLB",
        merchantId = "BCR2DN4T12345678",
        merchantName = "Loja",
    )

    private fun parse(
        json: String,
    ): JsonObject = JsonParser.parseString(json).asJsonObject

    private fun JsonObject.cardParameters(): JsonObject =
        getAsJsonArray("allowedPaymentMethods")[0].asJsonObject.getAsJsonObject("parameters")

    @Test
    fun `when the ready to pay request is built Then it allows cards with CRYPTOGRAM_3DS and the given networks`() {
        val request = parse(factory.isReadyToPayRequest(networks))

        assertEquals(2, request["apiVersion"].asInt)
        assertEquals(0, request["apiVersionMinor"].asInt)
        val parameters = request.cardParameters()
        assertEquals(listOf("CRYPTOGRAM_3DS"), parameters.getAsJsonArray("allowedAuthMethods").map { it.asString })
        assertEquals(listOf("VISA", "MASTERCARD"), parameters.getAsJsonArray("allowedCardNetworks").map { it.asString })
        assertTrue(parameters["allowCreditCards"].asBoolean)
        assertTrue(parameters["allowPrepaidCards"].asBoolean)
    }

    @Test
    fun `when the allowed payment methods are built Then they are the card method without tokenization`() {
        val methods = JsonParser.parseString(factory.allowedPaymentMethods(networks)).asJsonArray

        val method = methods[0].asJsonObject
        assertEquals("CARD", method["type"].asString)
        assertFalse(method.has("tokenizationSpecification"))
    }

    @Test
    fun `when the payment data request is built Then it carries gateway, merchant and transaction`() {
        val request = parse(factory.paymentDataRequest(networks, purchase, PUBLIC_KEY))

        val method = request.getAsJsonArray("allowedPaymentMethods")[0].asJsonObject
        val tokenization = method.getAsJsonObject("tokenizationSpecification")
        assertEquals("PAYMENT_GATEWAY", tokenization["type"].asString)
        assertEquals("mercadopago", tokenization.getAsJsonObject("parameters")["gateway"].asString)
        assertEquals(PUBLIC_KEY, tokenization.getAsJsonObject("parameters")["gatewayMerchantId"].asString)
        val merchant = request.getAsJsonObject("merchantInfo")
        assertEquals("BCR2DN4T12345678", merchant["merchantId"].asString)
        assertEquals("Loja", merchant["merchantName"].asString)
        val transaction = request.getAsJsonObject("transactionInfo")
        assertEquals("FINAL", transaction["totalPriceStatus"].asString)
        assertEquals("100.00", transaction["totalPrice"].asString)
        assertEquals("BRL", transaction["currencyCode"].asString)
        assertEquals("BR", transaction["countryCode"].asString)
    }

    @Test
    fun `when there is no merchant data Then merchant info is not sent`() {
        val request = parse(
            factory.paymentDataRequest(networks, purchase.copy(merchantId = null, merchantName = null), PUBLIC_KEY),
        )

        assertFalse(request.has("merchantInfo"))
    }

    @Test
    fun `when only the merchant name is given Then merchant info has only the name`() {
        val request = parse(factory.paymentDataRequest(networks, purchase.copy(merchantId = null), PUBLIC_KEY))

        val merchant = request.getAsJsonObject("merchantInfo")
        assertFalse(merchant.has("merchantId"))
        assertEquals("Loja", merchant["merchantName"].asString)
    }

    private companion object {
        const val PUBLIC_KEY = "TEST-PUBLIC-KEY"
    }
}
