package com.mercadopago.sdk.android.googlepay.analytics

import com.mercadopago.sdk.android.analytics.domain.interactor.MPAnalytics
import com.mercadopago.sdk.android.analytics.domain.models.Metric
import com.mercadopago.sdk.android.analytics.observability.domain.interactor.NativeErrorReporting
import com.mercadopago.sdk.android.analytics.observability.domain.interactor.captureOrFallback
import com.mercadopago.sdk.android.analytics.observability.runtime.NativeErrorReporterProvider
import com.mercadopago.sdk.android.googlepay.domain.model.GooglePayCardNetwork
import com.mercadopago.sdk.android.googlepay.domain.model.GooglePayEnvironment
import com.mercadopago.sdk.android.googlepay.domain.model.GooglePayPurchase
import com.mercadopago.sdk.android.googlepay.domain.model.GooglePayRequest
import com.mercadopago.sdk.android.googlepay.domain.model.MPGooglePayResult

internal class GooglePayTracker(
    private val developerMode: Boolean,
    private val analytics: () -> MPAnalytics? = MPAnalytics::tryGetInstance,
    private val errorReporter: () -> NativeErrorReporting? = NativeErrorReporterProvider::getOrNull,
    private val errorObservability: GooglePayErrorObservability = GooglePayErrorObservability(),
) {
    fun trackInitialize(
        request: GooglePayRequest,
        environment: GooglePayEnvironment,
    ) = track(metricGooglePayInitialize(request, environment, developerMode))

    fun trackAvailability(
        environment: GooglePayEnvironment,
        networks: Set<GooglePayCardNetwork>,
        purchase: GooglePayPurchase,
    ) = track(metricGooglePayAvailability(environment, networks, purchase))

    fun trackButtonTap() = track(metricGooglePayButtonTap())

    fun trackExit() = track(metricGooglePayExit())

    fun trackResult(
        result: MPGooglePayResult<*>,
    ) {
        when (result) {
            is MPGooglePayResult.Success -> track(metricGooglePayTokenization())
            is MPGooglePayResult.Error -> {
                val code = result.error.code
                errorReporter().captureOrFallback(errorObservability.operation(code)) {
                    errorObservability.input(code)
                }
            }
            MPGooglePayResult.Ready,
            MPGooglePayResult.Cancelled,
            -> Unit
        }
    }

    private fun track(
        metric: Metric,
    ) {
        analytics()?.trackMetric(metric)
    }
}
