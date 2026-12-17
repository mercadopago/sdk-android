package com.mercadopago.sdk.android.googlepay.data.datasource.remote

import com.mercadopago.sdk.android.googlepay.data.remote.response.GooglePayWalletResponse
import retrofit2.Response

internal interface GooglePayWalletsDataSource {
    suspend fun getWallets(
        publicKey: String,
    ): Response<List<GooglePayWalletResponse>>
}
