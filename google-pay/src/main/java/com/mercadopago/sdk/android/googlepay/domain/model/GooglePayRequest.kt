package com.mercadopago.sdk.android.googlepay.domain.model

internal data class GooglePayRequest(
    val type: MPGooglePayType,
    val merchantId: String?,
    val merchantName: String?,
    val testStatus: String?,
)
