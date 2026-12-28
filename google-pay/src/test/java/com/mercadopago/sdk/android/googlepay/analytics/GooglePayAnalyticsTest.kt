package com.mercadopago.sdk.android.googlepay.analytics

import com.google.gson.Gson
import com.mercadopago.sdk.android.analytics.domain.models.TrackType
import com.mercadopago.sdk.android.googlepay.domain.model.GooglePayCardNetwork
import com.mercadopago.sdk.android.googlepay.domain.model.GooglePayEnvironment
import com.mercadopago.sdk.android.googlepay.domain.model.GooglePayPurchase
import com.mercadopago.sdk.android.googlepay.domain.model.GooglePayRequest
import com.mercadopago.sdk.android.googlepay.domain.model.MPGooglePayMerchant
import com.mercadopago.sdk.android.googlepay.domain.model.MPGooglePayTestStatus
import com.mercadopago.sdk.android.googlepay.domain.model.MPGooglePayTransaction
import com.mercadopago.sdk.android.googlepay.domain.model.MPGooglePayType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Test
import java.math.BigDecimal

internal class GooglePayAnalyticsTest {
    private val request = GooglePayRequest(
        type = MPGooglePayType.Token(MPGooglePayTransaction("150.00", currencyCode = "BRL")),
        merchant = MPGooglePayMerchant(id = "BCR2DN4T12345678", name = " "),
        testStatus = MPGooglePayTestStatus.APPROVED,
    )
    private val purchase = GooglePayPurchase(
        totalPrice = "150.00",
        currencyCode = "BRL",
        countryCode = "BR",
        siteId = "MLB",
        merchantId = null,
        merchantName = null,
    )

    @Test
    fun `when the prepare starts Then the initialize track carries the integration data`() {
        val metric = metricGooglePayInitialize(request, GooglePayEnvironment.PRODUCTION, developerMode = true)

        assertEquals(TrackType.VIEW, metric.type)
        assertEquals("/checkout_api_native/google_pay/initialization", metric.path)
        assertEquals(
            GooglePayInitializeData(
                integrationMode = "token",
                environment = "production",
                hasMerchantId = true,
                hasMerchantName = false,
                hasTestStatus = true,
                developerMode = true,
            ),
            metric.data,
        )
    }

    @Test
    fun `when google pay is ready Then the availability track carries the networks and the validated purchase`() {
        val metric = metricGooglePayAvailability(
            environment = GooglePayEnvironment.TEST,
            networks = setOf(GooglePayCardNetwork.VISA, GooglePayCardNetwork.MASTER),
            purchase = purchase,
        )

        assertEquals(TrackType.SHOW, metric.type)
        assertEquals("/checkout_api_native/google_pay/availability", metric.path)
        assertEquals(
            GooglePayAvailabilityData(
                integrationMode = "token",
                environment = "test",
                supportedNetworks = listOf("visa", "master"),
                transactionAmount = BigDecimal("150.00"),
                currencyCode = "BRL",
                countryCode = "BR",
            ),
            metric.data,
        )
    }

    @Test
    fun `when the initialize and availability tracks are serialized Then the mode goes as integration_mode`() {
        val initialize = Gson().toJsonTree(
            metricGooglePayInitialize(request, GooglePayEnvironment.TEST, developerMode = false).data,
        ).asJsonObject
        val availability = Gson().toJsonTree(
            metricGooglePayAvailability(GooglePayEnvironment.TEST, setOf(GooglePayCardNetwork.VISA), purchase).data,
        ).asJsonObject

        assertEquals("token", initialize["integration_mode"].asString)
        assertFalse(initialize.has("mode"))
        assertFalse(initialize.has("transaction_amount"))
        assertFalse(initialize.has("currency_code"))
        assertFalse(initialize.has("country_code"))
        assertEquals("token", availability["integration_mode"].asString)
        assertFalse(availability.has("mode"))
    }

    @Test
    fun `when the button is tapped or the sheet is closed Then the tracks have no data`() {
        val tap = metricGooglePayButtonTap()
        val exit = metricGooglePayExit()

        assertEquals("/checkout_api_native/google_pay/open_payment_sheet", tap.path)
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
