package com.mercadopago.sdk.android.coremethods.di.repository

import com.mercadopago.sdk.android.coremethods.data.repository.CoreMethodsRepositoryImpl
import com.mercadopago.sdk.android.coremethods.data.repository.FeatureFlagRepositoryImpl
import com.mercadopago.sdk.android.coremethods.domain.repository.CoreMethodsRepository
import com.mercadopago.sdk.android.coremethods.domain.repository.FeatureFlagRepository
import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import org.koin.core.module.Module
import org.koin.dsl.module

private val prefetchExceptionHandler = CoroutineExceptionHandler { _, _ -> }

internal fun provideRepositoryModule(): Module =
    module {
        factory<CoreMethodsRepository> {
            CoreMethodsRepositoryImpl(
                dataSource = get(),
                coreMethodsCoreDataSource = get(),
                featureFlagRepository = get(),
            )
        }
        single<FeatureFlagRepository> {
            FeatureFlagRepositoryImpl(
                featureFlagRemoteDataSource = get(),
                coroutineScope = CoroutineScope(SupervisorJob() + Dispatchers.IO + prefetchExceptionHandler),
            )
        }
    }
