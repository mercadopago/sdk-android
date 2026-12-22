package com.mercadopago.sdk.android.googlepay.domain.repository

import com.mercadopago.sdk.android.googlepay.domain.model.GooglePayTokenizeParams
import com.mercadopago.sdk.android.googlepay.domain.model.GooglePayTokenizeResult

internal interface GooglePayTokenizeRepository {
    suspend fun tokenize(
        params: GooglePayTokenizeParams,
    ): GooglePayTokenizeResult
}
