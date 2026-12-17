package com.mercadopago.sdk.android.googlepay.domain.repository

import com.mercadopago.sdk.android.googlepay.domain.model.GooglePayWalletsResult

internal interface GooglePayWalletsRepository {
    suspend fun getWallets(
        publicKey: String,
    ): GooglePayWalletsResult
}
