package com.mercadopago.sdk.android.googlepay.domain.model

internal data class GooglePayTokenizeParams(
    val payload: String,
    val siteId: String,
    val publicKey: String,
    val testStatus: MPGooglePayTestStatus?,
)
