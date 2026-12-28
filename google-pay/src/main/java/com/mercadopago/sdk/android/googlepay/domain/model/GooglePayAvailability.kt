package com.mercadopago.sdk.android.googlepay.domain.model

internal sealed interface GooglePayAvailability {
    data class Available(val networks: Set<GooglePayCardNetwork>) : GooglePayAvailability

    data class Unavailable(val code: MPGooglePayErrorCode) : GooglePayAvailability
}
