package com.mercadopago.sdk.android.coremethods.data.repository

import com.mercadopago.sdk.android.coremethods.data.datasource.remote.FeatureFlagRemoteDataSource
import com.mercadopago.sdk.android.coremethods.domain.model.SdkFeatureFlag
import com.mercadopago.sdk.android.coremethods.domain.repository.FeatureFlagRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

internal class FeatureFlagRepositoryImpl(
    private val featureFlagRemoteDataSource: FeatureFlagRemoteDataSource,
    private val coroutineScope: CoroutineScope,
) : FeatureFlagRepository {
    override fun prefetch() {
        coroutineScope.launch {
            SdkFeatureFlag.entries.forEach { isActive(it) }
        }
    }

    override suspend fun isActive(
        sdkFeatureFlag: SdkFeatureFlag,
    ): Boolean = featureFlagRemoteDataSource.isActive(flagName = sdkFeatureFlag.flagName) ?: false
}
