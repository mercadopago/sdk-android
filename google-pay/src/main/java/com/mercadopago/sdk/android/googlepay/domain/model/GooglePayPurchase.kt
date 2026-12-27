package com.mercadopago.sdk.android.googlepay.domain.model

internal data class GooglePayPurchase(
    val totalPrice: String,
    val currencyCode: String,
    val countryCode: String,
    val siteId: String,
    val merchantId: String?,
    val merchantName: String?,
)
