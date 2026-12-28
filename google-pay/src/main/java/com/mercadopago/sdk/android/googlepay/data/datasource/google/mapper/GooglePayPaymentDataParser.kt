package com.mercadopago.sdk.android.googlepay.data.datasource.google.mapper

import com.google.gson.Gson
import com.google.gson.JsonParseException
import com.mercadopago.sdk.android.googlepay.data.datasource.google.response.GooglePayPaymentDataResponse

internal class GooglePayPaymentDataParser(
    private val gson: Gson = Gson(),
) {
    fun parse(
        paymentDataJson: String,
    ): GooglePayPaymentDataParseResult =
        try {
            gson.fromJson(paymentDataJson, GooglePayPaymentDataResponse::class.java).toParseResult()
        } catch (ignored: JsonParseException) {
            GooglePayPaymentDataParseResult.Malformed
        }
}
