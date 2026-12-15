package com.mercadopago.sdk.android.googlepay

import com.mercadopago.sdk.android.googlepay.domain.model.GooglePayRequest
import com.mercadopago.sdk.android.googlepay.domain.model.MPGooglePayMerchant
import com.mercadopago.sdk.android.googlepay.domain.model.MPGooglePayResult
import com.mercadopago.sdk.android.googlepay.domain.model.MPGooglePayTransaction
import com.mercadopago.sdk.android.googlepay.domain.model.MPGooglePayType
import com.mercadopago.sdk.android.initializer.MercadoPagoSDK
import io.mockk.mockk
import io.mockk.verify
import org.junit.Assert.assertEquals
import org.junit.Test

internal class MercadoPagoGooglePayTest {
    private val type = MPGooglePayType.Token(MPGooglePayTransaction(totalPrice = "100.00"))
    private val merchant = MPGooglePayMerchant(id = "BCR2DN4T12345678", name = "Loja")

    @Test
    fun `when only the type is informed Then merchant data and test status are empty`() {
        val googlePay = MercadoPagoSDK.googlePay(type).build()

        assertEquals(GooglePayRequest(type, null, null), googlePay.request)
    }

    @Test
    fun `when merchant data and test status are informed Then the request carries them`() {
        val googlePay = MercadoPagoSDK.googlePay(type, merchant)
            .setTestStatus("APRO")
            .build()

        assertEquals(GooglePayRequest(type, merchant, "APRO"), googlePay.request)
    }

    @Test
    fun `when the test status is cleared Then it is not sent`() {
        val googlePay = MercadoPagoGooglePay.Builder(type).setTestStatus("APRO").setTestStatus(null).build()

        assertEquals(null, googlePay.request.testStatus)
    }

    @Test
    fun `when prepare is called Then the request and the callback go to the Google Pay facade`() {
        val facade = mockk<MPGooglePay>(relaxed = true)
        val request = GooglePayRequest(type, null, null)
        val callback: (MPGooglePayResult) -> Unit = {}

        MercadoPagoGooglePay(request) { facade }.prepare(callback)

        verify { facade.prepare(request, callback) }
    }
}
