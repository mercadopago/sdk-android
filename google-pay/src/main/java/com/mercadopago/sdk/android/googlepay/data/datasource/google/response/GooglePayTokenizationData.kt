package com.mercadopago.sdk.android.googlepay.data.datasource.google.response

import com.google.gson.annotations.SerializedName

internal data class GooglePayTokenizationData(
    @SerializedName("token") val token: String?,
)
