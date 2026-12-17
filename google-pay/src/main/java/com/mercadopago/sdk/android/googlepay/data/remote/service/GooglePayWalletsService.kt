package com.mercadopago.sdk.android.googlepay.data.remote.service

import com.mercadopago.sdk.android.googlepay.data.remote.response.GooglePayWalletResponse
import com.mercadopago.sdk.android.googlepay.data.remote.utils.PRODUCT_ID
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Query

private const val BRICKS_API = "bricks"

internal interface GooglePayWalletsService {
    @GET("$BRICKS_API/wallets")
    suspend fun getWallets(
        @Query("public_key") publicKey: String,
        @Query("product_id") productId: String? = PRODUCT_ID,
    ): Response<List<GooglePayWalletResponse>>
}
