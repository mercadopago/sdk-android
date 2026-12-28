package com.mercadopago.sdk.android.googlepay

import com.mercadopago.sdk.android.googlepay.domain.model.GooglePayRequest
import com.mercadopago.sdk.android.googlepay.domain.model.MPGooglePayCardType
import com.mercadopago.sdk.android.googlepay.domain.model.MPGooglePayEnvironment
import com.mercadopago.sdk.android.googlepay.domain.model.MPGooglePayMerchant
import com.mercadopago.sdk.android.googlepay.domain.model.MPGooglePayResult
import com.mercadopago.sdk.android.googlepay.domain.model.MPGooglePayTestStatus
import com.mercadopago.sdk.android.googlepay.domain.model.MPGooglePayToken
import com.mercadopago.sdk.android.googlepay.domain.model.MPGooglePayTransaction
import com.mercadopago.sdk.android.googlepay.domain.model.MPGooglePayType
import com.mercadopago.sdk.android.initializer.MercadoPagoSDK
import io.mockk.every
import io.mockk.mockk
import io.mockk.slot
import io.mockk.verify
import org.junit.Assert.assertEquals
import org.junit.Test

internal class MercadoPagoGooglePayTest {
    private val type = MPGooglePayType.Token(MPGooglePayTransaction(totalPrice = "100.00"))
    private val facade = mockk<MPGooglePay>(relaxed = true)
    private val results = mutableListOf<MPGooglePayResult<MPGooglePayToken>>()
    private val callback: (MPGooglePayResult<MPGooglePayToken>) -> Unit = { results += it }

    @Test
    fun `when the builder is built Then it keeps the environment`() {
        val environment = MPGooglePayEnvironment.Sandbox()

        assertEquals(environment, MercadoPagoSDK.googlePay(environment).build().environment)
    }

    @Test
    fun `when the environment is sandbox Then prepare sends the test status without merchant`() {
        MercadoPagoGooglePay(MPGooglePayEnvironment.Sandbox()) { facade }.prepare(type, callback)

        verify { facade.prepare(GooglePayRequest(type, null, MPGooglePayTestStatus.APPROVED), any()) }
    }

    @Test
    fun `when the environment is production Then prepare sends the merchant without test status`() {
        val merchant = MPGooglePayMerchant("BCR2DN4T12345678", "Loja")

        MercadoPagoGooglePay(MPGooglePayEnvironment.Production(merchant)) { facade }.prepare(type, callback)

        verify { facade.prepare(GooglePayRequest(type, merchant, null), any()) }
    }

    @Test
    fun `when the SDK delivers a result Then the integrator callback receives it typed by the mode`() {
        val delivered = slot<(MPGooglePayResult<*>) -> Unit>()
        every { facade.prepare(any(), capture(delivered)) } returns Unit
        val token = MPGooglePayToken(
            tokenId = "TOKEN",
            bin = "411111",
            paymentMethodId = "visa",
            cardType = MPGooglePayCardType.CREDIT_CARD,
            cardDescription = null,
        )

        MercadoPagoGooglePay(MPGooglePayEnvironment.Sandbox()) { facade }.prepare(type, callback)
        delivered.captured(MPGooglePayResult.Ready)
        delivered.captured(MPGooglePayResult.Success(token))

        assertEquals(listOf(MPGooglePayResult.Ready, MPGooglePayResult.Success(token)), results)
        assertEquals("TOKEN", (results.last() as MPGooglePayResult.Success).data.tokenId)
    }
}
