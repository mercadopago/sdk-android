package com.mercadopago.sdk.android.googlepay.data.datasource.google.mapper

import com.mercadopago.sdk.android.googlepay.data.datasource.google.response.GooglePayPaymentDataResponse
import com.mercadopago.sdk.android.googlepay.domain.model.GooglePayCardNetwork
import com.mercadopago.sdk.android.googlepay.domain.model.GooglePayPaymentData
import com.mercadopago.sdk.android.googlepay.domain.model.MPGooglePayCardType

internal fun GooglePayPaymentDataResponse?.toParseResult(): GooglePayPaymentDataParseResult {
    val method = this?.paymentMethodData
    val payload = method?.tokenizationData?.token?.takeIf { it.isNotBlank() }
    val googleNetwork = method?.info?.cardNetwork
    val network = GooglePayCardNetwork.fromGoogleNetwork(googleNetwork)
    return when {
        payload == null || googleNetwork == null -> GooglePayPaymentDataParseResult.Malformed
        network == null -> GooglePayPaymentDataParseResult.UnsupportedNetwork
        else -> GooglePayPaymentDataParseResult.Parsed(
            GooglePayPaymentData(
                payload = payload,
                network = network,
                cardType = method.info.cardFundingSource.toCardType(),
                cardDescription = method.description?.takeIf { it.isNotBlank() },
            ),
        )
    }
}

private fun String?.toCardType(): MPGooglePayCardType =
    when (this) {
        "CREDIT" -> MPGooglePayCardType.CREDIT_CARD
        "DEBIT" -> MPGooglePayCardType.DEBIT_CARD
        "PREPAID" -> MPGooglePayCardType.PREPAID_CARD
        else -> MPGooglePayCardType.UNKNOWN
    }
