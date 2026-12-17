package com.mercadopago.sdk.android.googlepay.data.repository

import com.google.gson.JsonParseException
import com.mercadopago.sdk.android.googlepay.data.datasource.remote.GooglePayWalletsDataSource
import com.mercadopago.sdk.android.googlepay.data.remote.mapper.toWalletsResult
import com.mercadopago.sdk.android.googlepay.domain.model.GooglePayWalletsResult
import com.mercadopago.sdk.android.googlepay.domain.model.MPGooglePayErrorCode
import com.mercadopago.sdk.android.googlepay.domain.repository.GooglePayWalletsRepository
import kotlinx.coroutines.CancellationException

internal class GooglePayWalletsRepositoryImpl(
    private val dataSource: GooglePayWalletsDataSource,
) : GooglePayWalletsRepository {
    override suspend fun getWallets(
        publicKey: String,
    ): GooglePayWalletsResult =
        try {
            dataSource.getWallets(publicKey).toWalletsResult()
        } catch (e: CancellationException) {
            throw e
        } catch (ignored: IllegalStateException) {
            fetchFailed()
        } catch (ignored: JsonParseException) {
            fetchFailed()
        }

    private fun fetchFailed() = GooglePayWalletsResult.Failure(MPGooglePayErrorCode.WALLETS_FETCH_FAILED)
}
