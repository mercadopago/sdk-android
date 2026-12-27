package com.mercadopago.sdk.android.googlepay.di

import com.mercadopago.sdk.android.core.di.CoreKoinFactory
import com.mercadopago.sdk.android.core.di.CoreKoinModuleProvider
import com.mercadopago.sdk.android.di.MercadoPagoKoinComponent
import org.koin.core.Koin
import org.koin.core.module.Module

internal class GooglePayModulesProvider : CoreKoinModuleProvider, MercadoPagoKoinComponent {
    override val koinApp: Koin = CoreKoinFactory.setKoinModules(
        koin = getKoin(),
        modules = provideModules(),
    )

    override fun provideModules(): List<Module> =
        listOf(
            provideNetworkModule(),
            provideDataSourceModule(),
            provideRepositoryModule(),
            provideUseCaseModule(),
            provideAnalyticsModule(),
            providePresentationModule(),
        )
}
