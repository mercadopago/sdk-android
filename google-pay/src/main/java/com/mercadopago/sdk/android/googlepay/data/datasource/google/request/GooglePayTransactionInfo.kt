package com.mercadopago.sdk.android.googlepay.data.datasource.google.request

import com.google.gson.annotations.SerializedName

internal data class GooglePayTransactionInfo(
    @SerializedName("totalPriceStatus")
    val totalPriceStatus: String,
    @SerializedName("totalPrice")
    val totalPrice: String,
    @SerializedName("currencyCode")
    val currencyCode: String,
    @SerializedName("countryCode")
    val countryCode: String,
)
