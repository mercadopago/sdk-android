package com.mercadopago.sdk.android.googlepay.data.datasource.google.response

import com.google.gson.annotations.SerializedName

internal data class GooglePayCardInfo(
    @SerializedName("cardNetwork") val cardNetwork: String?,
    @SerializedName("cardFundingSource") val cardFundingSource: String?,
)
