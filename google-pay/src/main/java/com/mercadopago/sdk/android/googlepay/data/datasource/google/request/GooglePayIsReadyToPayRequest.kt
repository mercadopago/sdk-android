package com.mercadopago.sdk.android.googlepay.data.datasource.google.request

import com.google.gson.annotations.SerializedName

internal data class GooglePayIsReadyToPayRequest(
    @SerializedName("apiVersion")
    val apiVersion: Int,
    @SerializedName("apiVersionMinor")
    val apiVersionMinor: Int,
    @SerializedName("allowedPaymentMethods")
    val allowedPaymentMethods: List<GooglePayPaymentMethod>,
)
