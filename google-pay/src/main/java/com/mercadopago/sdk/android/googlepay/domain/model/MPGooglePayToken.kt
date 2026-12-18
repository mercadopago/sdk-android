package com.mercadopago.sdk.android.googlepay.domain.model

/**
 * Single-use Mercado Pago card token generated from Google Pay.
 *
 * @property tokenId card token id, to be sent to the integrator backend.
 * @property bin card bin.
 * @property paymentMethodId `visa`, `master` or `amex`.
 * @property cardType type of the card chosen in Google Pay.
 * @property cardDescription Google text, e.g. "Visa •••• 1111", for the post-purchase screen.
 *
 * [toString] never includes [tokenId] nor [cardDescription].
 */
data class MPGooglePayToken(
    val tokenId: String,
    val bin: String,
    val paymentMethodId: String,
    val cardType: MPGooglePayCardType,
    val cardDescription: String?,
) {
    override fun toString(): String = "MPGooglePayToken(bin=$bin, paymentMethodId=$paymentMethodId, cardType=$cardType)"
}
