package com.mercadopago.sdk.android.googlepay.di

import com.mercadopago.sdk.android.googlepay.data.datasource.google.GooglePayClientDataSource
import com.mercadopago.sdk.android.googlepay.data.datasource.google.GooglePayClientDataSourceImpl
import com.mercadopago.sdk.android.googlepay.data.datasource.remote.GooglePayTokenizeDataSource
import com.mercadopago.sdk.android.googlepay.data.datasource.remote.GooglePayTokenizeDataSourceImpl
import com.mercadopago.sdk.android.googlepay.data.datasource.remote.GooglePayWalletsDataSource
import com.mercadopago.sdk.android.googlepay.data.datasource.remote.GooglePayWalletsDataSourceImpl
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.Module
import org.koin.dsl.module

internal fun provideDataSourceModule(): Module =
    module {
        single<GooglePayClientDataSource> { GooglePayClientDataSourceImpl(androidContext()) }
        single<GooglePayWalletsDataSource> { GooglePayWalletsDataSourceImpl(service = get()) }
        single<GooglePayTokenizeDataSource> { GooglePayTokenizeDataSourceImpl(service = get()) }
    }
