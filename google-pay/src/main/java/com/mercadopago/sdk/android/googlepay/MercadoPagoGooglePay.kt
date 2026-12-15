package com.mercadopago.sdk.android.googlepay

import com.mercadopago.sdk.android.googlepay.domain.model.GooglePayRequest
import com.mercadopago.sdk.android.googlepay.domain.model.MPGooglePayErrorCode
import com.mercadopago.sdk.android.googlepay.domain.model.MPGooglePayMerchant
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
 * MercadoPagoSDK.googlePay(MPGooglePayType.Token(MPGooglePayTransaction(totalPrice = "100.00")))
 *     .build()
 *     .prepare { result ->
 *         when (result) {
 *             MPGooglePayResult.Ready -> showButton()
 *             is MPGooglePayResult.Success -> sendToBackend(result.token)
 *             is MPGooglePayResult.Error -> handle(result.error)
 *             MPGooglePayResult.Cancelled -> Unit
 *         }
 *     }
 * ```
 */
class MercadoPagoGooglePay internal constructor(
    internal val request: GooglePayRequest,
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
     * @param callback always called on the main thread. Receives [MPGooglePayResult.Ready] or an
     * [MPGooglePayResult.Error] of type `UNAVAILABLE` (for example [MPGooglePayErrorCode.SDK_NOT_INITIALIZED] or
     * [MPGooglePayErrorCode.INVALID_CONFIGURATION]), and after the button click the payment result.
     */
    fun prepare(
        callback: (MPGooglePayResult) -> Unit,
    ) {
        googlePay().prepare(request, callback)
    }

    /**
     * Builder of [MercadoPagoGooglePay].
     *
     * @param type payment mode.
     * @param merchant merchant data. Required with a production public key, optional with a `TEST-` key.
     */
    class Builder(
        private val type: MPGooglePayType,
        private val merchant: MPGooglePayMerchant? = null,
    ) {
        private var testStatus: String? = null

        /**
         * Simulates the payment result with a `TEST-` public key. Ignored with a production key.
         *
         * @param value one of `APRO`, `OTHE`, `CONT`, `CALL`, `FUND`, `SECU`, `EXPI`, `FORM`, or `null`.
         */
        fun setTestStatus(
            value: String?,
        ): Builder = apply { testStatus = value }

        /** Builds the [MercadoPagoGooglePay] of the screen. */
        fun build(): MercadoPagoGooglePay =
            MercadoPagoGooglePay(
                request = GooglePayRequest(
                    type = type,
                    merchant = merchant,
                    testStatus = testStatus,
                ),
                googlePay = MPGooglePay::getInstance,
            )
    }
}

/**
 * Starts the Google Pay of a payment screen.
 *
 * @param type payment mode: [MPGooglePayType.Token].
 * @param merchant merchant data. Required with a production public key, optional with a `TEST-` key.
 */
fun MercadoPagoSDK.Companion.googlePay(
    type: MPGooglePayType,
    merchant: MPGooglePayMerchant? = null,
): MercadoPagoGooglePay.Builder = MercadoPagoGooglePay.Builder(type, merchant)
