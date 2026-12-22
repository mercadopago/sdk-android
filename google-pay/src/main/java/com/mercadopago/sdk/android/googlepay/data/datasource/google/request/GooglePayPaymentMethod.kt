package com.mercadopago.sdk.android.googlepay.data.datasource.google.request

import com.google.gson.annotations.SerializedName

internal data class GooglePayPaymentMethod(
    @SerializedName("type")
    val type: String,
    @SerializedName("parameters")
    val parameters: GooglePayCardParameters,
    @SerializedName("tokenizationSpecification")
    val tokenizationSpecification: GooglePayTokenizationSpecification?,
)
