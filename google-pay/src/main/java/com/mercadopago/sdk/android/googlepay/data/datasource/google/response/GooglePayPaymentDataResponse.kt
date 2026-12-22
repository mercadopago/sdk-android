package com.mercadopago.sdk.android.googlepay.data.datasource.google.response

import com.google.gson.annotations.SerializedName

internal data class GooglePayPaymentDataResponse(
    @SerializedName("paymentMethodData") val paymentMethodData: GooglePayPaymentMethodData?,
)
