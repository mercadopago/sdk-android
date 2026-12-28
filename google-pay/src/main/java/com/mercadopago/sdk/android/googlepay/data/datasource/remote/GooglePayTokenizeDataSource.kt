package com.mercadopago.sdk.android.googlepay.data.datasource.remote

import com.mercadopago.sdk.android.googlepay.domain.model.GooglePayTokenizeParams
import okhttp3.ResponseBody
import retrofit2.Response

internal interface GooglePayTokenizeDataSource {
    suspend fun tokenize(
        params: GooglePayTokenizeParams,
    ): Response<ResponseBody>
}
