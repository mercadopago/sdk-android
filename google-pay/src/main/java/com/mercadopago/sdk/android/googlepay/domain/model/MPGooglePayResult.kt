package com.mercadopago.sdk.android.googlepay.domain.model

/**
 * Result of Google Pay delivered to the integrator.
 *
 * The data in [Success] is defined by the [MPGooglePayType] passed to `prepare`.
 */
sealed interface MPGooglePayResult<out T> {
    /** Google Pay is available and the button can be shown. */
    data object Ready : MPGooglePayResult<Nothing>

    /**
     * Payment completed.
     *
     * @property data result of the mode: for [MPGooglePayType.Token], the single-use Mercado Pago card token
     * ([MPGooglePayToken]) to be sent to the integrator backend.
     */
    data class Success<out T>(val data: T) : MPGooglePayResult<T>

    /**
     * Google Pay unavailable or payment failed.
     *
     * @property error error with type and code.
     */
    data class Error(val error: MPGooglePayError) : MPGooglePayResult<Nothing>

    /** Buyer closed the Google Pay sheet. */
    data object Cancelled : MPGooglePayResult<Nothing>
}
