package com.mercadopago.sdk.android.googlepay.data.datasource.google.request

import com.google.gson.annotations.SerializedName

internal data class GooglePayTokenizationSpecification(
    @SerializedName("type")
    val type: String,
    @SerializedName("parameters")
    val parameters: GooglePayGatewayParameters,
)
