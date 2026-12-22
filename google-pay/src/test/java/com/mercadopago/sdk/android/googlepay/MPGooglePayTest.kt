package com.mercadopago.sdk.android.googlepay

import com.mercadopago.sdk.android.domain.model.CountryCode
import com.mercadopago.sdk.android.googlepay.analytics.GooglePayTracker
import com.mercadopago.sdk.android.googlepay.data.datasource.google.mapper.aPaymentDataJson
import com.mercadopago.sdk.android.googlepay.domain.model.GooglePayAvailability
import com.mercadopago.sdk.android.googlepay.domain.model.GooglePayCardNetwork
import com.mercadopago.sdk.android.googlepay.domain.model.GooglePayEnvironment
import com.mercadopago.sdk.android.googlepay.domain.model.GooglePayRequest
import com.mercadopago.sdk.android.googlepay.domain.model.GooglePaySdkConfiguration
import com.mercadopago.sdk.android.googlepay.domain.model.GooglePaySheetResult
import com.mercadopago.sdk.android.googlepay.domain.model.MPGooglePayCardType
import com.mercadopago.sdk.android.googlepay.domain.model.MPGooglePayError
import com.mercadopago.sdk.android.googlepay.domain.model.MPGooglePayErrorCode
import com.mercadopago.sdk.android.googlepay.domain.model.MPGooglePayResult
import com.mercadopago.sdk.android.googlepay.domain.model.MPGooglePayTestStatus
import com.mercadopago.sdk.android.googlepay.domain.model.MPGooglePayToken
import com.mercadopago.sdk.android.googlepay.domain.model.MPGooglePayTransaction
import com.mercadopago.sdk.android.googlepay.domain.model.MPGooglePayType
import com.mercadopago.sdk.android.googlepay.domain.usecase.GetGooglePayAvailabilityUseCase
import com.mercadopago.sdk.android.googlepay.domain.usecase.TokenizeGooglePayUseCase
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import io.mockk.verify
import io.mockk.verifyOrder
import kotlinx.coroutines.delay
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test

internal class MPGooglePayTest {
    private val availability = mockk<GetGooglePayAvailabilityUseCase>()
    private val tokenize = mockk<TokenizeGooglePayUseCase>()
    private val tracker = mockk<GooglePayTracker>(relaxed = true)
    private val networks = setOf(GooglePayCardNetwork.VISA)
    private val results = mutableListOf<MPGooglePayResult<*>>()
    private var configuration: GooglePaySdkConfiguration? = GooglePaySdkConfiguration(TEST_KEY, CountryCode.BRA)
    private val token = MPGooglePayToken("TOKEN", "411111", "visa", MPGooglePayCardType.CREDIT_CARD, "Visa •••• 1111")

    @Before
    fun setUp() {
        coEvery { availability(GooglePayEnvironment.TEST) } returns GooglePayAvailability.Available(networks)
        coEvery {
            tokenize(any(), GooglePayEnvironment.TEST, "MLB", any(), MPGooglePayTestStatus.APPROVED)
        } returns MPGooglePayResult.Success(token)
    }

    private fun TestScope.googlePay() =
        MPGooglePay(
            sdkConfiguration = { configuration },
            getAvailability = { availability },
            tokenize = { tokenize },
            tracker = { tracker },
            scope = this,
        )

    private fun request(
        totalPrice: String = "100.00",
    ) = GooglePayRequest(
        MPGooglePayType.Token(MPGooglePayTransaction(totalPrice)),
        null,
        MPGooglePayTestStatus.APPROVED,
    )

    private fun error(
        code: MPGooglePayErrorCode,
    ) = (results.last() as MPGooglePayResult.Error).error.code.also { assertEquals(code, it) }

    private fun TestScope.ready(): MPGooglePay =
        googlePay().also {
            it.prepare(request()) { result -> results += result }
            testScheduler.advanceUntilIdle()
        }

    private fun TestScope.paying(): MPGooglePay = ready().also { it.startPayment() }

    @Test
    fun `when Google Pay is available Then prepare delivers ready and keeps the session`() = runTest {
        val googlePay = ready()

        assertEquals(listOf(MPGooglePayResult.Ready), results)
        assertEquals(networks, googlePay.session?.networks)
        assertEquals("BRL", googlePay.session?.purchase?.currencyCode)
    }

    @Test
    fun `when the SDK is not initialized or the purchase is invalid Then prepare fails without availability`() =
        runTest {
            googlePay().prepare(request(totalPrice = "1,0")) { results += it }
            error(MPGooglePayErrorCode.INVALID_CONFIGURATION)
            configuration = null
            googlePay().prepare(request()) { results += it }
            error(MPGooglePayErrorCode.SDK_NOT_INITIALIZED)
            coVerify(exactly = 0) { availability(any()) }
        }

    @Test
    fun `when the SDK is not initialized Then prepare delivers the error without resolving the tracker`() = runTest {
        configuration = null
        val googlePay = MPGooglePay(
            sdkConfiguration = { configuration },
            getAvailability = { availability },
            tokenize = { tokenize },
            tracker = { throw IllegalStateException("SDK not initialized") },
            scope = this,
        )

        googlePay.prepare(request()) { results += it }

        error(MPGooglePayErrorCode.SDK_NOT_INITIALIZED)
    }

    @Test
    fun `when Google Pay is unavailable Then prepare delivers the code and releases the session`() = runTest {
        coEvery {
            availability(any())
        } returns GooglePayAvailability.Unavailable(MPGooglePayErrorCode.WALLET_NOT_ENABLED)

        val googlePay = ready()

        error(MPGooglePayErrorCode.WALLET_NOT_ENABLED)
        assertNull(googlePay.session)
    }

    @Test
    fun `when prepare is called again Then only the last prepare receives the result`() = runTest {
        coEvery { availability(any()) } coAnswers {
            delay(DELAY)
            GooglePayAvailability.Available(networks)
        }
        val first = mutableListOf<MPGooglePayResult<*>>()
        val googlePay = googlePay()

        googlePay.prepare(request()) { first += it }
        googlePay.prepare(request()) { results += it }
        testScheduler.advanceUntilIdle()

        assertEquals(emptyList<MPGooglePayResult<*>>(), first)
        assertEquals(listOf(MPGooglePayResult.Ready), results)
    }

    @Test
    fun `when tokenize fails Then the error is delivered and the session is kept for a new try`() = runTest {
        val failure = MPGooglePayError(MPGooglePayErrorCode.NETWORK_ERROR, "timeout")
        coEvery { tokenize(any(), any(), any(), any(), any()) } returns MPGooglePayResult.Error(failure)
        val googlePay = paying()

        googlePay.onSheetResult(GooglePaySheetResult.Paid(aPaymentDataJson()))
        testScheduler.advanceUntilIdle()

        assertEquals(MPGooglePayResult.Error(failure), results.last())
        assertEquals(networks, googlePay.session?.networks)
    }

    @Test
    fun `when the sheet fails, is closed or returns invalid data Then the result is delivered`() = runTest {
        val googlePay = paying()

        googlePay.onSheetResult(GooglePaySheetResult.Paid(aPaymentDataJson(network = "DISCOVER")))
        error(MPGooglePayErrorCode.UNSUPPORTED_CARD_NETWORK)
        googlePay.startPayment()
        googlePay.onSheetResult(GooglePaySheetResult.Paid("{}"))
        error(MPGooglePayErrorCode.GOOGLE_PAY_ERROR)
        googlePay.startPayment()
        googlePay.onSheetResult(GooglePaySheetResult.Failed(MPGooglePayErrorCode.GOOGLE_PAY_DEVELOPER_ERROR))
        error(MPGooglePayErrorCode.GOOGLE_PAY_DEVELOPER_ERROR)
        googlePay.startPayment()
        googlePay.onSheetResult(GooglePaySheetResult.Cancelled)
        assertEquals(MPGooglePayResult.Cancelled, results.last())
    }

    @Test
    fun `when Google Pay is not ready or a payment is in progress Then no payment starts`() = runTest {
        val googlePay = googlePay()
        assertNull(googlePay.startPayment())
        googlePay.onSheetResult(GooglePaySheetResult.Paid(aPaymentDataJson()))
        googlePay.onSheetResult(GooglePaySheetResult.Cancelled)
        assertEquals(emptyList<MPGooglePayResult<*>>(), results)

        googlePay.prepare(request()) { results += it }
        testScheduler.advanceUntilIdle()

        val payment = googlePay.startPayment()
        assertEquals(googlePay.session, payment)
        assertNull(googlePay.startPayment())
        assertEquals(payment, googlePay.payment)
    }

    @Test
    fun `when the button is tapped during tokenize Then the payment is kept and prepare waits for the result`() =
        runTest {
            coEvery {
                tokenize(any(), GooglePayEnvironment.TEST, "MLB", any(), MPGooglePayTestStatus.APPROVED)
            } coAnswers {
                delay(DELAY)
                MPGooglePayResult.Success(token)
            }
            val googlePay = paying()
            val payment = googlePay.payment
            val next = mutableListOf<MPGooglePayResult<*>>()

            googlePay.onSheetResult(GooglePaySheetResult.Paid(aPaymentDataJson()))
            testScheduler.runCurrent()
            assertNull(googlePay.startPayment())
            googlePay.prepare(request()) { next += it }
            testScheduler.runCurrent()

            assertEquals(payment, googlePay.payment)
            assertEquals(emptyList<MPGooglePayResult<*>>(), next)

            testScheduler.advanceUntilIdle()

            assertEquals(MPGooglePayResult.Success(token), results.last())
            assertEquals(listOf(MPGooglePayResult.Ready), next)
        }

    @Test
    fun `when the payment data arrives twice Then tokenize runs once and success releases the session`() = runTest {
        val googlePay = paying()

        googlePay.onSheetResult(GooglePaySheetResult.Paid(aPaymentDataJson()))
        googlePay.onSheetResult(GooglePaySheetResult.Paid(aPaymentDataJson()))
        googlePay.onSheetResult(GooglePaySheetResult.Cancelled)
        testScheduler.advanceUntilIdle()

        coVerify(exactly = 1) { tokenize(any(), any(), any(), any(), any()) }
        assertEquals(listOf(MPGooglePayResult.Ready, MPGooglePayResult.Success(token)), results)
        assertNull(googlePay.session)
    }

    @Test
    fun `when prepare is called during a payment Then the payment result goes to its screen and prepare runs after`() =
        runTest {
            val googlePay = paying()
            val next = mutableListOf<MPGooglePayResult<*>>()

            googlePay.prepare(request()) { next += it }
            testScheduler.advanceUntilIdle()
            assertEquals(emptyList<MPGooglePayResult<*>>(), next)

            googlePay.onSheetResult(GooglePaySheetResult.Paid(aPaymentDataJson()))
            testScheduler.advanceUntilIdle()

            assertEquals(MPGooglePayResult.Success(token), results.last())
            assertEquals(listOf(MPGooglePayResult.Ready), next)
        }

    @Test
    fun `when prepare is called again inside the payment callback Then the latest prepare wins over the pending one`() =
        runTest {
            val googlePay = googlePay()
            val pending = mutableListOf<MPGooglePayResult<*>>()
            val latest = mutableListOf<MPGooglePayResult<*>>()
            googlePay.prepare(request()) { result ->
                if (result == MPGooglePayResult.Cancelled) googlePay.prepare(request()) { latest += it }
            }
            testScheduler.advanceUntilIdle()
            googlePay.startPayment()
            googlePay.prepare(request()) { pending += it }

            googlePay.onSheetResult(GooglePaySheetResult.Cancelled)
            testScheduler.advanceUntilIdle()

            assertEquals(emptyList<MPGooglePayResult<*>>(), pending)
            assertEquals(listOf(MPGooglePayResult.Ready), latest)
        }

    @Test
    fun `when the sheet result arrives Then paid tokenizes, cancelled and failed are delivered`() = runTest {
        val googlePay = paying()

        googlePay.onSheetResult(GooglePaySheetResult.Cancelled)
        assertEquals(MPGooglePayResult.Cancelled, results.last())
        googlePay.startPayment()
        googlePay.onSheetResult(GooglePaySheetResult.Failed(MPGooglePayErrorCode.GOOGLE_PAY_INTERNAL_ERROR))
        error(MPGooglePayErrorCode.GOOGLE_PAY_INTERNAL_ERROR)
        googlePay.startPayment()
        googlePay.onSheetResult(GooglePaySheetResult.Paid(aPaymentDataJson()))
        testScheduler.advanceUntilIdle()
        assertEquals(MPGooglePayResult.Success(token), results.last())
    }

    @Test
    fun `when Google Pay is ready Then the ready session is published and cleared after success`() = runTest {
        val googlePay = paying()
        assertEquals(googlePay.session, googlePay.readySession.value)

        googlePay.onSheetResult(GooglePaySheetResult.Paid(aPaymentDataJson()))
        testScheduler.advanceUntilIdle()

        assertNull(googlePay.readySession.value)
    }

    private companion object {
        const val TEST_KEY = "TEST-public-key"
        const val DELAY = 1_000L
    }

    @Test
    fun `when prepare reaches ready Then initialize and availability are tracked before the callback`() = runTest {
        val request = request()
        val googlePay = googlePay()

        googlePay.prepare(request) { result ->
            if (result == MPGooglePayResult.Ready) {
                verify {
                    tracker.trackAvailability(
                        GooglePayEnvironment.TEST,
                        networks,
                        requireNotNull(googlePay.session).purchase,
                    )
                }
            }
            results += result
        }
        testScheduler.advanceUntilIdle()

        verifyOrder {
            tracker.trackInitialize(request, GooglePayEnvironment.TEST)
            tracker.trackAvailability(GooglePayEnvironment.TEST, networks, requireNotNull(googlePay.session).purchase)
        }
        assertEquals(listOf(MPGooglePayResult.Ready), results)
    }

    @Test
    fun `when prepare is replaced before ready Then only the last prepare tracks availability`() = runTest {
        val googlePay = googlePay()

        googlePay.prepare(request()) { results += it }
        googlePay.prepare(request()) { results += it }
        testScheduler.advanceUntilIdle()

        verify(exactly = 2) { tracker.trackInitialize(any(), any()) }
        verify(exactly = 1) { tracker.trackAvailability(any(), any(), any()) }
    }

    @Test
    fun `when Google Pay is unavailable Then the error is reported`() = runTest {
        coEvery { availability(GooglePayEnvironment.TEST) } returns
            GooglePayAvailability.Unavailable(MPGooglePayErrorCode.WALLET_NOT_ENABLED)

        googlePay().prepare(request()) { results += it }
        testScheduler.advanceUntilIdle()

        verify { tracker.trackResult(results.single()) }
    }

    @Test
    fun `when the payment ends Then its result is tracked once`() = runTest {
        val googlePay = paying()

        googlePay.onSheetResult(GooglePaySheetResult.Paid(aPaymentDataJson()))
        testScheduler.advanceUntilIdle()

        verify(exactly = 1) { tracker.trackResult(MPGooglePayResult.Success(token)) }
    }
}
