package com.mercadopago.sdk.android.googlepay.analytics

import com.mercadopago.sdk.android.analytics.domain.models.TrackType
import com.mercadopago.sdk.android.googlepay.domain.model.GooglePayCardNetwork
import com.mercadopago.sdk.android.googlepay.domain.model.GooglePayEnvironment
import com.mercadopago.sdk.android.googlepay.domain.model.GooglePayRequest
import com.mercadopago.sdk.android.googlepay.domain.model.MPGooglePayTransaction
import com.mercadopago.sdk.android.googlepay.domain.model.MPGooglePayType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.math.BigDecimal

internal class GooglePayAnalyticsTest {
    private val request = GooglePayRequest(
        type = MPGooglePayType.Token(MPGooglePayTransaction("150.00", currencyCode = "BRL")),
        merchantId = "BCR2DN4T12345678",
        merchantName = " ",
        testStatus = "APRO",
    )

    @Test
    fun `when the prepare starts Then the initialize track carries the integration data`() {
        val metric = metricGooglePayInitialize(request, GooglePayEnvironment.PRODUCTION, developerMode = true)

        assertEquals(TrackType.EVENT, metric.type)
        assertEquals("/checkout_api_native/google_pay/initialize", metric.path)
        assertEquals(
            GooglePayInitializeData(
                mode = "token",
                environment = "production",
                transactionAmount = BigDecimal("150.00"),
                currencyCode = "BRL",
                countryCode = null,
                hasMerchantId = true,
                hasMerchantName = false,
                hasTestStatus = true,
                developerMode = true,
            ),
            metric.data,
        )
    }

    @Test
    fun `when google pay is ready Then the availability track carries the networks`() {
        val metric = metricGooglePayAvailability(
            environment = GooglePayEnvironment.TEST,
            networks = setOf(GooglePayCardNetwork.VISA, GooglePayCardNetwork.MASTER),
        )

        assertEquals("/checkout_api_native/google_pay/availability", metric.path)
        assertEquals(GooglePayAvailabilityData("token", "test", listOf("visa", "master")), metric.data)
    }

    @Test
    fun `when the button is tapped or the sheet is closed Then the tracks have no data`() {
        val tap = metricGooglePayButtonTap()
        val exit = metricGooglePayExit()

        assertEquals("/checkout_api_native/google_pay/button/tap", tap.path)
        assertNull(tap.data)
        assertEquals("/checkout_api_native/google_pay/exit", exit.path)
        assertNull(exit.data)
    }

    @Test
    fun `when the tokenize succeeds Then the core methods tokenization track has the google pay wallet`() {
        val metric = metricGooglePayTokenization()

        assertEquals(TrackType.EVENT, metric.type)
        assertEquals("/checkout_api_native/core_methods/tokenization", metric.path)
        assertEquals(
            GooglePayTokenizationData(identityType = null, isSavedCard = false, typeWallet = "googlepay"),
            metric.data,
        )
    }
}
