package com.mercadopago.sdk.android.googlepay.di

import com.mercadopago.sdk.android.googlepay.data.datasource.google.GooglePayRequestFactory
import com.mercadopago.sdk.android.googlepay.data.repository.GooglePayClientRepositoryImpl
import com.mercadopago.sdk.android.googlepay.data.repository.GooglePayTokenizeRepositoryImpl
import com.mercadopago.sdk.android.googlepay.data.repository.GooglePayWalletsRepositoryImpl
import com.mercadopago.sdk.android.googlepay.domain.repository.GooglePayClientRepository
import com.mercadopago.sdk.android.googlepay.domain.repository.GooglePayTokenizeRepository
import com.mercadopago.sdk.android.googlepay.domain.repository.GooglePayWalletsRepository
import org.koin.core.module.Module
import org.koin.dsl.module

internal fun provideRepositoryModule(): Module =
    module {
        single<GooglePayWalletsRepository> { GooglePayWalletsRepositoryImpl(dataSource = get()) }
        single<GooglePayTokenizeRepository> { GooglePayTokenizeRepositoryImpl(dataSource = get()) }
        single<GooglePayClientRepository> {
            GooglePayClientRepositoryImpl(dataSource = get(), requestFactory = GooglePayRequestFactory())
        }
    }
