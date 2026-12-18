package com.mercadopago.sdk.android.googlepay.domain.model

internal sealed interface GooglePayPurchaseResult {
    data class Valid(val purchase: GooglePayPurchase) : GooglePayPurchaseResult

    data class Invalid(val error: MPGooglePayError) : GooglePayPurchaseResult
}
