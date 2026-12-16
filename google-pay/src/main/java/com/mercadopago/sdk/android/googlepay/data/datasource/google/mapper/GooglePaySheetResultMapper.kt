package com.mercadopago.sdk.android.googlepay.data.datasource.google.mapper

import com.google.android.gms.common.api.CommonStatusCodes
import com.google.android.gms.wallet.PaymentData
import com.google.android.gms.wallet.contract.ApiTaskResult
import com.mercadopago.sdk.android.googlepay.domain.model.GooglePaySheetResult
import com.mercadopago.sdk.android.googlepay.domain.model.MPGooglePayErrorCode

internal fun ApiTaskResult<PaymentData>.toSheetResult(): GooglePaySheetResult {
    val paymentDataJson = result?.toJson()
    return when (status.statusCode) {
        CommonStatusCodes.SUCCESS -> paymentDataJson.toPaidResult()
        CommonStatusCodes.CANCELED -> GooglePaySheetResult.Cancelled
        CommonStatusCodes.DEVELOPER_ERROR -> failed(MPGooglePayErrorCode.GOOGLE_PAY_DEVELOPER_ERROR)
        CommonStatusCodes.INTERNAL_ERROR -> failed(MPGooglePayErrorCode.GOOGLE_PAY_INTERNAL_ERROR)
        else -> failed(MPGooglePayErrorCode.GOOGLE_PAY_ERROR)
    }
}

private fun String?.toPaidResult(): GooglePaySheetResult =
    this?.let { GooglePaySheetResult.Paid(it) } ?: failed(MPGooglePayErrorCode.GOOGLE_PAY_ERROR)

private fun failed(
    code: MPGooglePayErrorCode,
): GooglePaySheetResult = GooglePaySheetResult.Failed(code)
