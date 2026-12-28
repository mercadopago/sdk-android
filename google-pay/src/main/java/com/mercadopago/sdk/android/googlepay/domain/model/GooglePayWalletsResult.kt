package com.mercadopago.sdk.android.googlepay.domain.model

internal sealed interface GooglePayWalletsResult {
    data class Success(val networks: Set<GooglePayCardNetwork>) : GooglePayWalletsResult

    data class Failure(val code: MPGooglePayErrorCode) : GooglePayWalletsResult
}
