package com.mercadopago.sdk.android.googlepay.analytics

import com.mercadopago.sdk.android.analytics.domain.interactor.MPAnalytics
import com.mercadopago.sdk.android.analytics.domain.models.Metric
import com.mercadopago.sdk.android.analytics.observability.domain.interactor.NativeErrorReceipt
import com.mercadopago.sdk.android.analytics.observability.domain.interactor.NativeErrorReporting
import com.mercadopago.sdk.android.analytics.observability.domain.models.NativeErrorOperation
import com.mercadopago.sdk.android.googlepay.domain.model.GooglePayCardNetwork
import com.mercadopago.sdk.android.googlepay.domain.model.GooglePayEnvironment
import com.mercadopago.sdk.android.googlepay.domain.model.GooglePayPurchase
import com.mercadopago.sdk.android.googlepay.domain.model.GooglePayRequest
import com.mercadopago.sdk.android.googlepay.domain.model.MPGooglePayCardType
import com.mercadopago.sdk.android.googlepay.domain.model.MPGooglePayError
import com.mercadopago.sdk.android.googlepay.domain.model.MPGooglePayErrorCode
import com.mercadopago.sdk.android.googlepay.domain.model.MPGooglePayResult
import com.mercadopago.sdk.android.googlepay.domain.model.MPGooglePayToken
import com.mercadopago.sdk.android.googlepay.domain.model.MPGooglePayTransaction
import com.mercadopago.sdk.android.googlepay.domain.model.MPGooglePayType
import io.mockk.every
import io.mockk.mockk
import io.mockk.slot
import io.mockk.verify
import org.junit.Assert.assertEquals
import org.junit.Test

internal class GooglePayTrackerTest {
    private val analytics = mockk<MPAnalytics>(relaxed = true)
    private val reporter = mockk<NativeErrorReporting>()
    private val metrics = mutableListOf<Metric>()

    private fun tracker(
        analytics: MPAnalytics? = this.analytics,
        reporter: NativeErrorReporting? = this.reporter,
    ) = GooglePayTracker(developerMode = false, analytics = { analytics }, errorReporter = { reporter })

    private fun captureMetrics() {
        every { analytics.trackMetric(capture(metrics)) } returns Unit
    }

    @Test
    fun `when the funnel advances Then each track is sent`() {
        captureMetrics()
        val tracker = tracker()
        val request = GooglePayRequest(MPGooglePayType.Token(MPGooglePayTransaction("10.00")), null, null)

        tracker.trackInitialize(request, GooglePayEnvironment.TEST)
        tracker.trackAvailability(
            GooglePayEnvironment.TEST,
            setOf(GooglePayCardNetwork.VISA),
            GooglePayPurchase("10.00", "BRL", "BR", "MLB", null, null),
        )
        tracker.trackButtonTap()
        tracker.trackExit()

        assertEquals(
            listOf(
                "initialization",
                "availability",
                "open_payment_sheet",
                "exit",
            ).map { "/checkout_api_native/google_pay/$it" },
            metrics.map { it.path },
        )
    }

    @Test
    fun `when the result is a success Then the tokenization track is sent`() {
        captureMetrics()
        val token = MPGooglePayToken("TOKEN", "411111", "visa", MPGooglePayCardType.CREDIT_CARD, null)

        tracker().trackResult(MPGooglePayResult.Success(token))

        assertEquals(listOf("/checkout_api_native/core_methods/tokenization"), metrics.map { it.path })
    }

    @Test
    fun `when the result is an error Then only the observability error is captured`() {
        val operation = slot<NativeErrorOperation>()
        every { reporter.capture(capture(operation), any()) } returns NativeErrorReceipt("event", false)

        tracker().trackResult(MPGooglePayResult.Error(MPGooglePayError(MPGooglePayErrorCode.NETWORK_ERROR, "")))

        assertEquals(NativeErrorOperation.GOOGLE_PAY_TOKENIZATION, operation.captured)
        verify(exactly = 0) { analytics.trackMetric(any()) }
    }

    @Test
    fun `when the result is ready or cancelled Then nothing is sent`() {
        val tracker = tracker()

        tracker.trackResult(MPGooglePayResult.Ready)
        tracker.trackResult(MPGooglePayResult.Cancelled)

        verify(exactly = 0) { analytics.trackMetric(any()) }
        verify(exactly = 0) { reporter.capture(any(), any()) }
    }

    @Test
    fun `when analytics and the reporter are not configured Then nothing breaks`() {
        val tracker = tracker(analytics = null, reporter = null)

        tracker.trackButtonTap()
        tracker.trackResult(MPGooglePayResult.Error(MPGooglePayError(MPGooglePayErrorCode.GOOGLE_PAY_ERROR, "")))
    }
}
