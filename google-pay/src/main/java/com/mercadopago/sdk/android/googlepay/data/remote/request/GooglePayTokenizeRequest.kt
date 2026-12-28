package com.mercadopago.sdk.android.googlepay.data.remote.request

import com.google.gson.annotations.SerializedName
import com.mercadolibre.android.device.sdk.domain.Device

internal data class GooglePayTokenizeRequest(
    @SerializedName("payment_method")
    val paymentMethod: GooglePayTokenizePaymentMethodRequest,
    @SerializedName("transaction_identifier")
    val transactionIdentifier: String,
    @SerializedName("device")
    val device: Device?,
)

internal data class GooglePayTokenizePaymentMethodRequest(
    @SerializedName("type")
    val type: String,
    @SerializedName("payment_data")
    val paymentData: String,
)
