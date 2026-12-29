package com.mercadopago.sdk.android.coremethods.di.datasource

import com.mercadopago.sdk.android.core.utils.PublicKeyStore
import com.mercadopago.sdk.android.coremethods.data.datasource.remote.CoreMethodsCoreDataSource
import com.mercadopago.sdk.android.coremethods.data.datasource.remote.CoreMethodsCoreDataSourceImpl
import com.mercadopago.sdk.android.coremethods.data.datasource.remote.CoreMethodsRemoteDataSource
import com.mercadopago.sdk.android.coremethods.data.datasource.remote.CoreMethodsRemoteDataSourceImpl
import com.mercadopago.sdk.android.coremethods.data.datasource.remote.FeatureFlagRemoteDataSource
import com.mercadopago.sdk.android.coremethods.data.datasource.remote.FeatureFlagRemoteDataSourceImpl
import com.mercadopago.sdk.android.coremethods.di.PublicKeyScopedInstance
import com.mercadopago.sdk.common.InternalMercadoPagoApi
import com.mercadopago.sdk.featureflags.FeatureFlags
import org.koin.core.module.Module
import org.koin.dsl.module

@OptIn(InternalMercadoPagoApi::class)
internal fun provideDataSourceModule(): Module =
    module {
        factory<CoreMethodsRemoteDataSource> {
            CoreMethodsRemoteDataSourceImpl(get())
        }
        factory<CoreMethodsCoreDataSource> {
            CoreMethodsCoreDataSourceImpl(mercadoPagoCoreProvider = get())
        }
        single<FeatureFlagRemoteDataSource> {
            FeatureFlagRemoteDataSourceImpl(
                featureFlags = PublicKeyScopedInstance(
                    publicKey = { PublicKeyStore.publicKey },
                    create = ::featureFlagsOrNull,
                    close = FeatureFlags::close,
                ),
            )
        }
    }

@OptIn(InternalMercadoPagoApi::class)
@Suppress("SwallowedException")
internal fun featureFlagsOrNull(
    publicKey: String,
): FeatureFlags? =
    try {
        FeatureFlags.Builder(publicKey).build()
    } catch (e: IllegalArgumentException) {
        null
    }
