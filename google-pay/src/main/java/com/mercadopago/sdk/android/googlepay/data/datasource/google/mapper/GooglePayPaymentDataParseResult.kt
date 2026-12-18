package com.mercadopago.sdk.android.googlepay.data.datasource.google.mapper

import com.mercadopago.sdk.android.googlepay.domain.model.GooglePayPaymentData

internal sealed interface GooglePayPaymentDataParseResult {
    data class Parsed(val data: GooglePayPaymentData) : GooglePayPaymentDataParseResult

    data object UnsupportedNetwork : GooglePayPaymentDataParseResult

    data object Malformed : GooglePayPaymentDataParseResult
}
