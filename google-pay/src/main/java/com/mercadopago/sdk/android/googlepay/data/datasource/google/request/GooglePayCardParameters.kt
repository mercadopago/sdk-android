package com.mercadopago.sdk.android.googlepay.data.datasource.google.request

import com.google.gson.annotations.SerializedName

internal data class GooglePayCardParameters(
    @SerializedName("allowedAuthMethods")
    val allowedAuthMethods: List<String>,
    @SerializedName("allowedCardNetworks")
    val allowedCardNetworks: List<String>,
    @SerializedName("allowCreditCards")
    val allowCreditCards: Boolean,
    @SerializedName("allowPrepaidCards")
    val allowPrepaidCards: Boolean,
)
