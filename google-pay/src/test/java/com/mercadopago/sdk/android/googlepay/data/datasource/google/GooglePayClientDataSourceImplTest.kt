package com.mercadopago.sdk.android.googlepay.data.datasource.google

import android.content.Context
import com.google.android.gms.common.ConnectionResult
import com.google.android.gms.common.GoogleApiAvailability
import com.google.android.gms.tasks.Task
import com.google.android.gms.tasks.Tasks
import com.google.android.gms.wallet.IsReadyToPayRequest
import com.google.android.gms.wallet.PaymentData
import com.google.android.gms.wallet.PaymentDataRequest
import com.google.android.gms.wallet.PaymentsClient
import com.mercadopago.sdk.android.googlepay.domain.model.GooglePayEnvironment
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkStatic
import io.mockk.unmockkAll
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

internal class GooglePayClientDataSourceImplTest {
    private val context = mockk<Context>()
    private val applicationContext = mockk<Context>()
    private val googleApiAvailability = mockk<GoogleApiAvailability>()
    private val paymentsClient = mockk<PaymentsClient>()
    private val environments = mutableListOf<GooglePayEnvironment>()
    private val isReadyToPayRequest = mockk<IsReadyToPayRequest>()
    private val paymentDataRequest = mockk<PaymentDataRequest>()
    private val dataSource by lazy {
        GooglePayClientDataSourceImpl(
            context = context,
            googleApiAvailability = googleApiAvailability,
            paymentsClient = { environment ->
                environments += environment
                paymentsClient
            },
        )
    }

    @Before
    fun setUp() {
        every { context.applicationContext } returns applicationContext
        mockkStatic(IsReadyToPayRequest::class, PaymentDataRequest::class)
        every { IsReadyToPayRequest.fromJson(READY_JSON) } returns isReadyToPayRequest
        every { PaymentDataRequest.fromJson(PAYMENT_JSON) } returns paymentDataRequest
    }

    @After
    fun tearDown() = unmockkAll()

    @Test
    fun `when google play services is available Then it is available`() {
        every {
            googleApiAvailability.isGooglePlayServicesAvailable(applicationContext)
        } returns ConnectionResult.SUCCESS

        assertTrue(dataSource.isGooglePlayServicesAvailable())
    }

    @Test
    fun `when google play services is missing Then it is not available`() {
        every {
            googleApiAvailability.isGooglePlayServicesAvailable(applicationContext)
        } returns ConnectionResult.SERVICE_MISSING

        assertFalse(dataSource.isGooglePlayServicesAvailable())
    }

    @Test
    fun `when google answers ready Then is ready to pay is true for the given environment`() = runTest {
        every { paymentsClient.isReadyToPay(isReadyToPayRequest) } returns Tasks.forResult(true)

        assertTrue(dataSource.isReadyToPay(GooglePayEnvironment.TEST, READY_JSON))
        assertEquals(listOf(GooglePayEnvironment.TEST), environments)
    }

    @Test
    fun `when google answers not ready Then is ready to pay is false`() = runTest {
        every { paymentsClient.isReadyToPay(isReadyToPayRequest) } returns Tasks.forResult(false)

        assertFalse(dataSource.isReadyToPay(GooglePayEnvironment.PRODUCTION, READY_JSON))
    }

    @Test
    fun `when payment data is loaded Then the google task is returned for the given environment`() {
        val task = mockk<Task<PaymentData>>()
        every { paymentsClient.loadPaymentData(paymentDataRequest) } returns task

        assertSame(task, dataSource.loadPaymentData(GooglePayEnvironment.PRODUCTION, PAYMENT_JSON))
        assertEquals(listOf(GooglePayEnvironment.PRODUCTION), environments)
    }

    private companion object {
        const val READY_JSON = "{\"ready\":true}"
        const val PAYMENT_JSON = "{\"payment\":true}"
    }
}
