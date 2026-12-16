package com.mercadopago.sdk.android.googlepay.di

import com.mercadopago.sdk.android.core.di.RetrofitServiceFactory
import com.mercadopago.sdk.android.googlepay.data.remote.service.GooglePayTokenizeService
import com.mercadopago.sdk.android.googlepay.data.remote.service.GooglePayWalletsService
import org.koin.core.module.Module
import org.koin.dsl.module

internal fun provideNetworkModule(): Module =
    module {
        single { get<RetrofitServiceFactory>().createService(GooglePayWalletsService::class.java) }
        single { get<RetrofitServiceFactory>().createService(GooglePayTokenizeService::class.java) }
    }
