package com.mercadopago.sdk.android.googlepay

import com.mercadopago.sdk.android.googlepay.domain.model.GooglePayRequest
import com.mercadopago.sdk.android.googlepay.domain.model.MPGooglePayEnvironment
import com.mercadopago.sdk.android.googlepay.domain.model.MPGooglePayMerchant
import com.mercadopago.sdk.android.googlepay.domain.model.MPGooglePayResult
import com.mercadopago.sdk.android.googlepay.domain.model.MPGooglePayTestStatus
import com.mercadopago.sdk.android.googlepay.domain.model.MPGooglePayTransaction
import com.mercadopago.sdk.android.googlepay.domain.model.MPGooglePayType
import com.mercadopago.sdk.android.initializer.MercadoPagoSDK
import io.mockk.mockk
import io.mockk.verify
import org.junit.Assert.assertEquals
import org.junit.Test

internal class MercadoPagoGooglePayTest {
    private val type = MPGooglePayType.Token(MPGooglePayTransaction(totalPrice = "100.00"))
    private val facade = mockk<MPGooglePay>(relaxed = true)
    private val callback: (MPGooglePayResult) -> Unit = {}

    @Test
    fun `when the builder is built Then it keeps the environment`() {
        val environment = MPGooglePayEnvironment.Sandbox()

        assertEquals(environment, MercadoPagoSDK.googlePay(environment).build().environment)
    }

    @Test
    fun `when the environment is sandbox Then prepare sends the test status without merchant`() {
        MercadoPagoGooglePay(MPGooglePayEnvironment.Sandbox()) { facade }.prepare(type, callback)

        verify { facade.prepare(GooglePayRequest(type, null, MPGooglePayTestStatus.APPROVED), callback) }
    }

    @Test
    fun `when the environment is production Then prepare sends the merchant without test status`() {
        val merchant = MPGooglePayMerchant("BCR2DN4T12345678", "Loja")

        MercadoPagoGooglePay(MPGooglePayEnvironment.Production(merchant)) { facade }.prepare(type, callback)

        verify { facade.prepare(GooglePayRequest(type, merchant, null), callback) }
    }
}
