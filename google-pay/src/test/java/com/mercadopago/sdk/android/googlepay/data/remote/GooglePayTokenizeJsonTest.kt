package com.mercadopago.sdk.android.googlepay.data.remote

import com.google.gson.FieldNamingPolicy
import com.google.gson.GsonBuilder
import com.google.gson.JsonObject
import com.mercadolibre.android.device.sdk.domain.Device
import com.mercadolibre.android.device.sdk.domain.Fingerprint
import com.mercadopago.sdk.android.googlepay.data.remote.request.GooglePayTokenizePaymentMethodRequest
import com.mercadopago.sdk.android.googlepay.data.remote.request.GooglePayTokenizeRequest
import com.mercadopago.sdk.android.googlepay.data.remote.response.GooglePayTokenizeResponse
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Test

internal class GooglePayTokenizeJsonTest {
    private val gson = GsonBuilder()
        .setFieldNamingPolicy(FieldNamingPolicy.LOWER_CASE_WITH_UNDERSCORES)
        .create()

    @Test
    fun `when the request is serialized Then it follows the tokenize body`() {
        val device = Device().apply { fingerprint = Fingerprint().apply { model = "Pixel 8" } }
        val request = GooglePayTokenizeRequest(
            paymentMethod = GooglePayTokenizePaymentMethodRequest(type = "googlepay", paymentData = "ECV2"),
            transactionIdentifier = "TRANSACTION",
            device = device,
        )

        val json = gson.toJsonTree(request).asJsonObject

        val paymentMethod = json.getAsJsonObject("payment_method")
        assertEquals("googlepay", paymentMethod["type"].asString)
        assertEquals("ECV2", paymentMethod["payment_data"].asString)
        assertEquals("TRANSACTION", json["transaction_identifier"].asString)
        assertEquals("Pixel 8", json.getAsJsonObject("device").getAsJsonObject("fingerprint")["model"].asString)
    }

    @Test
    fun `when there is no fingerprint Then the device is sent without it`() {
        val request = GooglePayTokenizeRequest(
            paymentMethod = GooglePayTokenizePaymentMethodRequest(type = "googlepay", paymentData = "ECV2"),
            transactionIdentifier = "TRANSACTION",
            device = Device().apply { fingerprint = null },
        )

        val device: JsonObject = gson.toJsonTree(request).asJsonObject.getAsJsonObject("device")

        assertFalse(device.has("fingerprint"))
    }

    @Test
    fun `when the success sample is parsed Then id and bin are read`() {
        val response = gson.fromJson(loadSample(TOKENIZE_SUCCESS), GooglePayTokenizeResponse::class.java)

        assertEquals(SAMPLE_TOKEN_ID, response.id)
        assertEquals(SAMPLE_BIN, response.bin)
    }

    @Test
    fun `when the sample has no bin Then bin is null`() {
        val response = gson.fromJson(loadSample(TOKENIZE_WITHOUT_BIN), GooglePayTokenizeResponse::class.java)

        assertEquals(SAMPLE_TOKEN_ID, response.id)
        assertNull(response.bin)
    }
}
