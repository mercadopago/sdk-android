package com.mercadopago.sdk.android.coremethods.data.datasource.remote

internal interface FeatureFlagRemoteDataSource {
    suspend fun isActive(
        flagName: String,
    ): Boolean?
}
