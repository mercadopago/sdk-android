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
     * @property testStatus result simulated by Google. Default: [TEST_STATUS_APPROVED].
     */
    data class Sandbox(val testStatus: String = TEST_STATUS_APPROVED) : MPGooglePayEnvironment {
        /** Simulated results accepted by [testStatus]. */
        companion object {
            /** Simulated result of an approved payment. */
            const val TEST_STATUS_APPROVED = "APRO"
        }
    }
}
