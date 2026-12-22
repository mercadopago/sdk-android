package com.mercadopago.sdk.android.googlepay.domain.usecase

import com.mercadopago.sdk.android.googlepay.domain.model.GooglePayCardNetwork
import com.mercadopago.sdk.android.googlepay.domain.model.GooglePayEnvironment
import com.mercadopago.sdk.android.googlepay.domain.model.GooglePayPurchase
import com.mercadopago.sdk.android.googlepay.domain.model.GooglePayRequest
import com.mercadopago.sdk.android.googlepay.domain.model.GooglePaySession
import com.mercadopago.sdk.android.googlepay.domain.model.MPGooglePayTransaction
import com.mercadopago.sdk.android.googlepay.domain.model.MPGooglePayType
import com.mercadopago.sdk.android.googlepay.domain.repository.GooglePayClientRepository
import io.mockk.every
import io.mockk.mockk
import org.junit.Assert.assertEquals
import org.junit.Test

internal class GetGooglePayButtonPaymentMethodsUseCaseTest {
    private val clientRepository = mockk<GooglePayClientRepository>()
    private val networks = setOf(GooglePayCardNetwork.VISA, GooglePayCardNetwork.MASTER)
    private val session = GooglePaySession(
        request = GooglePayRequest(MPGooglePayType.Token(MPGooglePayTransaction("100.00")), null, null),
        publicKey = "TEST-public-key",
        environment = GooglePayEnvironment.TEST,
        purchase = GooglePayPurchase("100.00", "BRL", "BR", "MLB", null, null),
        callback = {},
    ).apply { networks = this@GetGooglePayButtonPaymentMethodsUseCaseTest.networks }

    @Test
    fun `when the button payment methods are asked Then they come from the session networks`() {
        every { clientRepository.buttonPaymentMethods(networks) } returns "[methods]"

        assertEquals("[methods]", GetGooglePayButtonPaymentMethodsUseCase(clientRepository)(session))
    }
}
