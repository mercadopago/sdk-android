package com.mercadopago.sdk.android.googlepay.domain.model

/**
 * Google Pay mode.
 */
sealed interface MPGooglePayType {
    /**
     * Generates a single-use Mercado Pago card token, delivered in [MPGooglePayResult.Success].
     *
     * @property transaction purchase data.
     */
    data class Token(val transaction: MPGooglePayTransaction) : MPGooglePayType
}
