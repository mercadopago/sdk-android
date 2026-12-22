package com.mercadopago.sdk.android.googlepay

import com.mercadopago.sdk.android.googlepay.domain.model.GooglePayRequest
import com.mercadopago.sdk.android.googlepay.domain.model.MPGooglePayEnvironment
import com.mercadopago.sdk.android.googlepay.domain.model.MPGooglePayErrorCode
import com.mercadopago.sdk.android.googlepay.domain.model.MPGooglePayResult
import com.mercadopago.sdk.android.googlepay.domain.model.MPGooglePayType
import com.mercadopago.sdk.android.initializer.MercadoPagoSDK

/**
 * Google Pay of one payment screen. Create it with [MercadoPagoSDK.Companion.googlePay] and call [prepare].
 *
 * There is nothing to release when the screen is left: a new [prepare] replaces the previous one, and the SDK
 * releases the screen after [MPGooglePayResult.Success] or an unavailability error. A payment in progress is never
 * cancelled.
 *
 * ```kotlin
 * MercadoPagoSDK.googlePay(MPGooglePayEnvironment.Sandbox())
 *     .build()
 *     .prepare(MPGooglePayType.Token(MPGooglePayTransaction(totalPrice = "100.00"))) { result ->
 *         when (result) {
 *             MPGooglePayResult.Ready -> showButton()
 *             is MPGooglePayResult.Success -> sendToBackend(result.data)
 *             is MPGooglePayResult.Error -> handle(result.error)
 *             MPGooglePayResult.Cancelled -> Unit
 *         }
 *     }
 * ```
 */
class MercadoPagoGooglePay internal constructor(
    internal val environment: MPGooglePayEnvironment,
    private val googlePay: () -> MPGooglePay,
) {
    /**
     * Checks whether Google Pay is available for this screen and keeps [callback] for the payment.
     *
     * Call it on the main thread. Every call checks everything again, without cache. The public key, the
     * environment (`TEST-` keys use the Google test environment) and the country are read here and stay fixed until
     * the end of the payment. A new call cancels the previous check; while a payment is in progress, it runs after
     * the payment result is delivered to the screen that started it.
     *
     * @param type payment mode with the purchase data: [MPGooglePayType.Token].
     * @param callback always called on the main thread. Receives [MPGooglePayResult.Ready] or an
     * [MPGooglePayResult.Error] of type `UNAVAILABLE` (for example [MPGooglePayErrorCode.SDK_NOT_INITIALIZED] or
     * [MPGooglePayErrorCode.INVALID_CONFIGURATION]), and after the button click the payment result.
     */
    fun <T> prepare(
        type: MPGooglePayType<T>,
        callback: (MPGooglePayResult<T>) -> Unit,
    ) {
        googlePay().prepare(
            GooglePayRequest(
                type = type,
                merchant = (environment as? MPGooglePayEnvironment.Production)?.merchant,
                testStatus = (environment as? MPGooglePayEnvironment.Sandbox)?.testStatus,
            ),
        ) { result ->
            @Suppress("UNCHECKED_CAST")
            callback(result as MPGooglePayResult<T>)
        }
    }

    /**
     * Builder of [MercadoPagoGooglePay].
     *
     * @param environment [MPGooglePayEnvironment.Sandbox] with a `TEST-` public key, or
     * [MPGooglePayEnvironment.Production] with the merchant and a production public key.
     */
    class Builder(
        private val environment: MPGooglePayEnvironment,
    ) {
        /** Builds the [MercadoPagoGooglePay] of the screen. */
        fun build(): MercadoPagoGooglePay =
            MercadoPagoGooglePay(
                environment = environment,
                googlePay = MPGooglePay::getInstance,
            )
    }
}

/**
 * Starts the Google Pay of a payment screen.
 *
 * @param environment [MPGooglePayEnvironment.Sandbox] with a `TEST-` public key, or
 * [MPGooglePayEnvironment.Production] with the merchant and a production public key.
 */
fun MercadoPagoSDK.Companion.googlePay(
    environment: MPGooglePayEnvironment,
): MercadoPagoGooglePay.Builder = MercadoPagoGooglePay.Builder(environment)
