package com.mercadopago.sdk.android.googlepay.domain.model

import com.mercadopago.sdk.android.googlepay.domain.model.MPGooglePayErrorType.PAYMENT
import com.mercadopago.sdk.android.googlepay.domain.model.MPGooglePayErrorType.UNAVAILABLE

/**
 * Codes delivered in [MPGooglePayError.code].
 *
 * New codes may be added in minor versions: always handle an `else` branch when using `when` on this enum.
 * The `name` of each code is stable; the `ordinal` is not part of the contract.
 *
 * The buyer closing the Google Pay sheet is not an error: it is delivered as `MPGooglePayResult.Cancelled`.
 *
 * @property type type of the error, fixed by the code.
 */
enum class MPGooglePayErrorCode(
    val type: MPGooglePayErrorType,
) {
    /** `MercadoPagoSDK.initialize` was not called before `prepare`. */
    SDK_NOT_INITIALIZED(UNAVAILABLE),

    /** Invalid options (no public key, purchase data or merchant data with a production key). */
    INVALID_CONFIGURATION(UNAVAILABLE),

    /** Device without Google Play Services or with an incompatible version. */
    GOOGLE_PLAY_SERVICES_UNAVAILABLE(UNAVAILABLE),

    /** Google Pay is not enabled for the seller/site. */
    WALLET_NOT_ENABLED(UNAVAILABLE),

    /** No card network left after intersecting Mercado Pago and the options. */
    NO_SUPPORTED_NETWORKS(UNAVAILABLE),

    /** Buyer has no compatible tokenized card in Google Wallet. */
    NO_ELIGIBLE_PAYMENT_METHOD(UNAVAILABLE),

    /** Network error or invalid response from the wallets service. */
    WALLETS_FETCH_FAILED(UNAVAILABLE),

    /** Google Play Services failed on `isReadyToPay`. */
    IS_READY_TO_PAY_FAILED(UNAVAILABLE),

    /** Google Pay rejected the request as a developer error. */
    GOOGLE_PAY_DEVELOPER_ERROR(PAYMENT),

    /** Google Pay internal error. */
    GOOGLE_PAY_INTERNAL_ERROR(PAYMENT),

    /** Any other Google Pay failure on the payment sheet. */
    GOOGLE_PAY_ERROR(PAYMENT),

    /** Card network chosen in the sheet has no Mercado Pago mapping. */
    UNSUPPORTED_CARD_NETWORK(PAYMENT),

    /** Tokenize answered with an error or an invalid body. */
    TOKENIZATION_FAILED(PAYMENT),

    /** Timeout or no connection on tokenize. */
    NETWORK_ERROR(PAYMENT),

    /**
     * Reserved for a payment interrupted because the system closed the app. Not delivered in this version.
     *
     * If the system closes the app during the payment, no result reaches the recreated screen: its `prepare`
     * starts a new check, and the interrupted payment is never retried. Check the payment status in your backend.
     */
    FLOW_INTERRUPTED(PAYMENT),
}
