package com.mercadopago.sdk.android.googlepay.data.repository

import com.google.android.gms.common.api.ApiException
import com.google.android.gms.common.api.CommonStatusCodes
import com.google.android.gms.common.api.Status
import com.google.android.gms.tasks.Task
import com.google.android.gms.wallet.PaymentData
import com.mercadopago.sdk.android.googlepay.data.datasource.google.GooglePayClientDataSource
import com.mercadopago.sdk.android.googlepay.data.datasource.google.GooglePayRequestFactory
import com.mercadopago.sdk.android.googlepay.domain.model.GooglePayCardNetwork
import com.mercadopago.sdk.android.googlepay.domain.model.GooglePayEnvironment
import com.mercadopago.sdk.android.googlepay.domain.model.GooglePayPurchase
import com.mercadopago.sdk.android.googlepay.domain.model.GooglePayReadyToPayResult
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test

internal class GooglePayClientRepositoryImplTest {
    private val dataSource = mockk<GooglePayClientDataSource>()
    private val requestFactory = GooglePayRequestFactory()
    private val repository = GooglePayClientRepositoryImpl(dataSource = dataSource, requestFactory = requestFactory)
    private val networks = setOf(GooglePayCardNetwork.VISA)
    private val readyJson = requestFactory.isReadyToPayRequest(networks)

    private suspend fun isReadyToPay() = repository.isReadyToPay(GooglePayEnvironment.TEST, networks)

    @Test
    fun `when google play services availability is asked Then the data source answers`() {
        every { dataSource.isGooglePlayServicesAvailable() } returns true

        assertTrue(repository.isGooglePlayServicesAvailable())
    }

    @Test
    fun `when google answers ready Then it is ready`() = runTest {
        coEvery { dataSource.isReadyToPay(GooglePayEnvironment.TEST, readyJson) } returns true

        assertEquals(GooglePayReadyToPayResult.Ready, isReadyToPay())
    }

    @Test
    fun `when google answers not ready Then it is not ready`() = runTest {
        coEvery { dataSource.isReadyToPay(GooglePayEnvironment.TEST, readyJson) } returns false

        assertEquals(GooglePayReadyToPayResult.NotReady, isReadyToPay())
    }

    @Test
    fun `when google fails Then the check failed`() = runTest {
        coEvery {
            dataSource.isReadyToPay(any(), any())
        } throws ApiException(Status(CommonStatusCodes.NETWORK_ERROR))

        assertEquals(GooglePayReadyToPayResult.Failed, isReadyToPay())
    }

    @Test(expected = CancellationException::class)
    fun `when the coroutine is cancelled Then cancellation propagates`() = runTest {
        coEvery { dataSource.isReadyToPay(any(), any()) } throws CancellationException("cancelled")

        isReadyToPay()
    }

    @Test
    fun `when the button payment methods are asked Then they are the allowed payment methods`() {
        assertEquals(requestFactory.allowedPaymentMethods(networks), repository.buttonPaymentMethods(networks))
    }

    @Test
    fun `when payment data is loaded Then the payment data request is sent to google`() {
        val purchase = GooglePayPurchase(
            totalPrice = "10.00",
            currencyCode = "BRL",
            countryCode = "BR",
            siteId = "MLB",
            merchantId = null,
            merchantName = null,
        )
        val task = mockk<Task<PaymentData>>()
        every {
            dataSource.loadPaymentData(
                GooglePayEnvironment.PRODUCTION,
                requestFactory.paymentDataRequest(networks, purchase, PUBLIC_KEY),
            )
        } returns task

        assertSame(task, repository.loadPaymentData(GooglePayEnvironment.PRODUCTION, networks, purchase, PUBLIC_KEY))
    }

    private companion object {
        const val PUBLIC_KEY = "TEST-PUBLIC-KEY"
    }
}
