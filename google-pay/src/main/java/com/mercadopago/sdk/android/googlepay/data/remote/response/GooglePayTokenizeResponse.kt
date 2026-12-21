package com.mercadopago.sdk.android.googlepay.data.remote.response

import com.google.gson.annotations.SerializedName

internal data class GooglePayTokenizeResponse(
    @SerializedName("id")
    val id: String?,
    @SerializedName("bin")
    val bin: String?,
)
