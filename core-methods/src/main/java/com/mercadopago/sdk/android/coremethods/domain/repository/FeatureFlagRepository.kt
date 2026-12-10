package com.mercadopago.sdk.android.coremethods.domain.repository

import com.mercadopago.sdk.android.coremethods.domain.model.SdkFeatureFlag

internal interface FeatureFlagRepository {
    fun prefetch()

    suspend fun isActive(
        sdkFeatureFlag: SdkFeatureFlag,
    ): Boolean
}
