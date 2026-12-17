package com.mercadopago.sdk.android.googlepay.data.datasource.remote

import com.mercadopago.sdk.android.core.utils.safeApiCall
import com.mercadopago.sdk.android.googlepay.data.remote.response.GooglePayWalletResponse
import com.mercadopago.sdk.android.googlepay.data.remote.service.GooglePayWalletsService
import retrofit2.Response

internal class GooglePayWalletsDataSourceImpl(
    private val service: GooglePayWalletsService,
) : GooglePayWalletsDataSource {
    override suspend fun getWallets(
        publicKey: String,
    ): Response<List<GooglePayWalletResponse>> = safeApiCall { service.getWallets(publicKey) }
}
