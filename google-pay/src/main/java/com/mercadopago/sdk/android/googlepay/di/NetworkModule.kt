package com.mercadopago.sdk.android.googlepay.di

import com.mercadopago.sdk.android.core.BuildConfig
import com.mercadopago.sdk.android.googlepay.data.remote.service.GooglePayTokenizeService
import com.mercadopago.sdk.android.googlepay.data.remote.service.GooglePayWalletsService
import okhttp3.OkHttpClient
import org.koin.core.module.Module
import org.koin.core.qualifier.named
import org.koin.dsl.module
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

internal val googlePayRetrofit = named("googlePay")

internal fun provideNetworkModule(
    baseUrl: String = BuildConfig.MERCADO_PAGO_API_URL,
): Module =
    module {
        single(googlePayRetrofit) {
            Retrofit
                .Builder()
                .baseUrl(baseUrl)
                .client(OkHttpClient())
                .addConverterFactory(GsonConverterFactory.create())
                .build()
        }
        single { get<Retrofit>(googlePayRetrofit).create(GooglePayWalletsService::class.java) }
        single { get<Retrofit>(googlePayRetrofit).create(GooglePayTokenizeService::class.java) }
    }
