package com.mercadopago.sdk.android.googlepay.domain.model

/**
 * Merchant data registered in the Google Pay & Wallet Console, used by [MPGooglePayEnvironment.Production] with a
 * production public key.
 *
 * @property id Google merchant id, 12 to 18 characters. Ex. `"BCR2DN4T12345678"`.
 * @property name merchant name shown in the Google Pay sheet.
 */
data class MPGooglePayMerchant(
    val id: String,
    val name: String,
)
