package com.mercadopago.sdk.android.googlepay.domain.model

internal data class GooglePayPaymentData(
    val payload: String,
    val network: GooglePayCardNetwork,
    val cardType: MPGooglePayCardType,
    val cardDescription: String?,
)
