package com.mercadopago.sdk.android.googlepay.domain.model

internal data class GooglePayRequest(
    val type: MPGooglePayType<*>,
    val merchant: MPGooglePayMerchant?,
    val testStatus: MPGooglePayTestStatus?,
)
