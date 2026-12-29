package com.mercadopago.sdk.android.coremethods.data.datasource.remote

import com.mercadopago.sdk.android.coremethods.di.PublicKeyScopedInstance
import com.mercadopago.sdk.common.InternalMercadoPagoApi
import com.mercadopago.sdk.featureflags.FeatureFlag
import com.mercadopago.sdk.featureflags.FeatureFlags
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlin.coroutines.cancellation.CancellationException

@OptIn(InternalMercadoPagoApi::class)
internal class FeatureFlagRemoteDataSourceImpl(
    private val featureFlags: PublicKeyScopedInstance<FeatureFlags>,
) : FeatureFlagRemoteDataSource {
    @Suppress("SwallowedException", "TooGenericExceptionCaught")
    override suspend fun isActive(
        flagName: String,
    ): Boolean? {
        val featureFlags = featureFlags.get() ?: return null
        return try {
            featureFlags.isActive(FeatureFlag(name = flagName, defaultValue = false))
        } catch (e: CancellationException) {
            currentCoroutineContext().ensureActive()
            null
        } catch (e: Exception) {
            null
        }
    }
}
