package com.mercadopago.sdk.android.googlepay.domain.model

/**
 * Merchant data registered in the Google Pay & Wallet Console. Required with a production public key: without it,
 * `prepare` delivers [MPGooglePayErrorCode.INVALID_CONFIGURATION]. Optional with a `TEST-` public key.
 *
 * @property id Google merchant id, 12 to 18 characters. Ex. `"BCR2DN4T12345678"`.
 * @property name merchant name shown in the Google Pay sheet.
 */
data class MPGooglePayMerchant(
    val id: String,
    val name: String,
)
