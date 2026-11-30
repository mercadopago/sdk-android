package com.mercadopago.sdk.android.googlepay.data.repository

import com.mercadopago.sdk.android.googlepay.data.datasource.remote.GooglePayTokenizeDataSource
import com.mercadopago.sdk.android.googlepay.data.remote.mapper.toTokenizeResult
import com.mercadopago.sdk.android.googlepay.domain.model.GooglePayTokenizeParams
import com.mercadopago.sdk.android.googlepay.domain.model.GooglePayTokenizeResult
import com.mercadopago.sdk.android.googlepay.domain.repository.GooglePayTokenizeRepository

internal class GooglePayTokenizeRepositoryImpl(
    private val dataSource: GooglePayTokenizeDataSource,
) : GooglePayTokenizeRepository {
    override suspend fun tokenize(
        params: GooglePayTokenizeParams,
    ): GooglePayTokenizeResult = dataSource.tokenize(params).toTokenizeResult()
}
