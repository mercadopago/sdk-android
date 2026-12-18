package com.mercadopago.sdk.android.googlepay.domain.model

/**
 * Result of Google Pay delivered to the integrator.
 */
sealed interface MPGooglePayResult {
    /** Google Pay is available and the button can be shown. */
    data object Ready : MPGooglePayResult

    /**
     * Payment completed and tokenized.
     *
     * @property token single-use Mercado Pago card token, to be sent to the integrator backend.
     */
    data class Success(val token: MPGooglePayToken) : MPGooglePayResult

    /**
     * Google Pay unavailable or payment failed.
     *
     * @property error error with type and code.
     */
    data class Error(val error: MPGooglePayError) : MPGooglePayResult

    /** Buyer closed the Google Pay sheet. */
    data object Cancelled : MPGooglePayResult
}
