package com.mercadopago.sdk.android.googlepay.data.datasource.google.request

import com.google.gson.annotations.SerializedName

internal data class GooglePayMerchantInfo(
    @SerializedName("merchantId")
    val merchantId: String?,
    @SerializedName("merchantName")
    val merchantName: String?,
)
