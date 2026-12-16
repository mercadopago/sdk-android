package com.mercadopago.sdk.android.googlepay.data.remote.mapper

import com.mercadopago.sdk.android.googlepay.data.remote.extensions.isClientError
import com.mercadopago.sdk.android.googlepay.data.remote.extensions.isWalletsNotFound
import com.mercadopago.sdk.android.googlepay.data.remote.response.GooglePayWalletResponse
import com.mercadopago.sdk.android.googlepay.domain.model.GooglePayWalletsResult
import com.mercadopago.sdk.android.googlepay.domain.model.MPGooglePayErrorCode
import retrofit2.Response

internal fun Response<List<GooglePayWalletResponse>>.toWalletsResult(): GooglePayWalletsResult {
    val wallets = body()
    val networks = wallets?.toGooglePayNetworks()
    return when {
        isSuccessful && networks != null -> GooglePayWalletsResult.Success(networks)
        isSuccessful && wallets != null -> GooglePayWalletsResult.Failure(MPGooglePayErrorCode.WALLET_NOT_ENABLED)
        isWalletsNotFound() -> GooglePayWalletsResult.Failure(MPGooglePayErrorCode.WALLET_NOT_ENABLED)
        isClientError() -> GooglePayWalletsResult.Failure(MPGooglePayErrorCode.INVALID_CONFIGURATION)
        else -> GooglePayWalletsResult.Failure(MPGooglePayErrorCode.WALLETS_FETCH_FAILED)
    }
}
