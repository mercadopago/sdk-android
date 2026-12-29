package com.mercadopago.sdk.android.coremethods.di.services

import com.google.gson.Gson
import com.mercadolibre.android.device.sdk.DeviceSDK
import com.mercadolibre.android.device.sdk.domain.Device
import com.mercadopago.sdk.android.core.di.RetrofitServiceFactory
import com.mercadopago.sdk.android.core.utils.PublicKeyStore
import com.mercadopago.sdk.android.coremethods.data.remote.service.CoreMethodsService
import com.mercadopago.sdk.android.coremethods.data.remote.utils.PRODUCT_ID
import com.mercadopago.sdk.android.coremethods.di.MercadoPagoCoreProvider
import com.mercadopago.sdk.android.coremethods.di.MercadoPagoCoreProviderImpl
import com.mercadopago.sdk.android.coremethods.di.PublicKeyScopedInstance
import com.mercadopago.sdk.core.MercadoPagoCore
import org.koin.core.module.Module
import org.koin.dsl.module

internal fun provideNetworkModule(): Module =
    module {
        single { get<RetrofitServiceFactory>().createService(CoreMethodsService::class.java) }
        single<MercadoPagoCoreProvider> {
            MercadoPagoCoreProviderImpl(
                mercadoPagoCore = PublicKeyScopedInstance(
                    publicKey = { PublicKeyStore.publicKey },
                    create = ::createMercadoPagoCoreOrNull,
                    close = MercadoPagoCore::close,
                ),
            )
        }
    }

@Suppress("SwallowedException")
private fun createMercadoPagoCoreOrNull(
    publicKey: String,
): MercadoPagoCore? =
    try {
        MercadoPagoCore.Builder(publicKey = publicKey, productId = PRODUCT_ID)
            .deviceInfoProvider { DeviceSDK.getInstance()?.info.toDeviceInfo() }
            .build()
    } catch (e: IllegalArgumentException) {
        null
    }

private val deviceInfoGson = Gson()

internal fun Device?.toDeviceInfo(): String? = this?.let(deviceInfoGson::toJson)
