package com.mercadopago.sdk.android.googlepay.domain.model

internal sealed interface GooglePayTokenizeResult {
    data class Tokenized(
        val tokenId: String,
        val bin: String,
    ) : GooglePayTokenizeResult

    data class Failed(
        val code: MPGooglePayErrorCode,
    ) : GooglePayTokenizeResult
}
