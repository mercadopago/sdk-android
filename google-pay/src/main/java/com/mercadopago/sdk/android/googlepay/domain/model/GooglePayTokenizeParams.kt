package com.mercadopago.sdk.android.googlepay.domain.model

internal data class GooglePayTokenizeParams(
    val payload: String,
    val testStatus: String?,
)
