package com.mercadopago.sdk.android.googlepay.domain.usecase

import com.google.android.gms.tasks.Task
import com.google.android.gms.wallet.PaymentData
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
import org.junit.Assert.assertSame
import org.junit.Test

internal class LoadGooglePayPaymentDataUseCaseTest {
    private val clientRepository = mockk<GooglePayClientRepository>()
    private val purchase = GooglePayPurchase("100.00", "BRL", "BR", "MLB", null, null)
    private val session = GooglePaySession(
        request = GooglePayRequest(MPGooglePayType.Token(MPGooglePayTransaction("100.00")), null, null),
        publicKey = PUBLIC_KEY,
        environment = GooglePayEnvironment.TEST,
        purchase = purchase,
        callback = {},
    ).apply { networks = setOf(GooglePayCardNetwork.VISA) }

    @Test
    fun `when the payment data is loaded Then Google receives the session environment, networks, purchase and key`() {
        val task = mockk<Task<PaymentData>>()
        every {
            clientRepository.loadPaymentData(
                GooglePayEnvironment.TEST,
                setOf(GooglePayCardNetwork.VISA),
                purchase,
                PUBLIC_KEY,
            )
        } returns task

        assertSame(task, LoadGooglePayPaymentDataUseCase(clientRepository)(session))
    }

    private companion object {
        const val PUBLIC_KEY = "TEST-public-key"
    }
}
