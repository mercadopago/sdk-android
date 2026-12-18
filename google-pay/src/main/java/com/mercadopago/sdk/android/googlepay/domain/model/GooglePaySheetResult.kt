package com.mercadopago.sdk.android.googlepay.domain.model

internal sealed interface GooglePaySheetResult {
    data class Paid(val paymentDataJson: String) : GooglePaySheetResult

    data object Cancelled : GooglePaySheetResult

    data class Failed(val code: MPGooglePayErrorCode) : GooglePaySheetResult
}
