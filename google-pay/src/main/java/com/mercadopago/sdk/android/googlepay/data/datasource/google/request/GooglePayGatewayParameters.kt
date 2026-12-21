package com.mercadopago.sdk.android.googlepay.data.datasource.google.request

import com.google.gson.annotations.SerializedName

internal data class GooglePayGatewayParameters(
    @SerializedName("gateway")
    val gateway: String,
    @SerializedName("gatewayMerchantId")
    val gatewayMerchantId: String,
)
