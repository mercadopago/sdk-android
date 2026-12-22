package com.mercadopago.sdk.android.googlepay.data.datasource.google.response

import com.google.gson.annotations.SerializedName

internal data class GooglePayPaymentMethodData(
    @SerializedName("description") val description: String?,
    @SerializedName("info") val info: GooglePayCardInfo?,
    @SerializedName("tokenizationData") val tokenizationData: GooglePayTokenizationData?,
)
