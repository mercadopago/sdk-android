package com.mercadopago.sdk.android.googlepay.domain.model

/**
 * Google Pay account of the store.
 */
sealed interface MPGooglePayEnvironment {
    /**
     * Real payments of the Google merchant.
     *
     * Requires a public key that is not a `TEST-` key.
     *
     * @property merchant Google merchant of the store.
     */
    data class Production(val merchant: MPGooglePayMerchant) : MPGooglePayEnvironment

    /**
     * Simulated payments. Requires a `TEST-` public key.
     *
     * @property testStatus result simulated by the payment, sent in the `X-Test-Status` header. Default:
     * [MPGooglePayTestStatus.APPROVED].
     */
    data class Sandbox(
        val testStatus: MPGooglePayTestStatus = MPGooglePayTestStatus.APPROVED,
    ) : MPGooglePayEnvironment
}
