package com.mercadopago.sdk.android.googlepay.di

import android.app.Application
import android.content.Context
import android.content.pm.ApplicationInfo
import com.google.gson.Gson
import com.mercadopago.sdk.android.core.di.CoreKoinFactory
import com.mercadopago.sdk.android.di.MercadoPagoSdkModulesProvider
import com.mercadopago.sdk.android.googlepay.analytics.GooglePayErrorObservability
import com.mercadopago.sdk.android.googlepay.analytics.GooglePayTracker
import com.mercadopago.sdk.android.googlepay.data.datasource.google.mapper.GooglePayPaymentDataParser
import com.mercadopago.sdk.android.googlepay.data.remote.service.GooglePayTokenizeService
import com.mercadopago.sdk.android.googlepay.data.remote.service.GooglePayWalletsService
import com.mercadopago.sdk.android.googlepay.domain.repository.GooglePayClientRepository
import com.mercadopago.sdk.android.googlepay.domain.repository.GooglePayTokenizeRepository
import com.mercadopago.sdk.android.googlepay.domain.repository.GooglePayWalletsRepository
import com.mercadopago.sdk.android.googlepay.domain.usecase.BuildGooglePayPurchaseUseCase
import com.mercadopago.sdk.android.googlepay.domain.usecase.GetGooglePayAvailabilityUseCase
import com.mercadopago.sdk.android.googlepay.domain.usecase.GetGooglePayButtonPaymentMethodsUseCase
import com.mercadopago.sdk.android.googlepay.domain.usecase.LoadGooglePayPaymentDataUseCase
import com.mercadopago.sdk.android.googlepay.domain.usecase.TokenizeGooglePayUseCase
import com.mercadopago.sdk.android.googlepay.presentation.button.GooglePayButtonViewModel
import com.mercadopago.sdk.android.initializer.MercadoPagoSDK
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkObject
import io.mockk.mockkStatic
import io.mockk.unmockkAll
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertNotNull
import org.junit.Before
import org.junit.Test
import org.koin.android.ext.koin.androidContext
import org.koin.core.annotation.KoinExperimentalAPI
import org.koin.dsl.koinApplication
import org.koin.dsl.module
import org.koin.test.check.checkModules
import org.koin.test.verify.verify

@OptIn(ExperimentalCoroutinesApi::class)
internal class GooglePayModulesProviderTest {
    @Before
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @After
    fun tearDown() {
        unmockkAll()
        Dispatchers.resetMain()
    }

    @OptIn(KoinExperimentalAPI::class)
    @Test
    fun `when google pay modules are loaded with the SDK modules Then every definition resolves`() {
        mockkObject(MercadoPagoSDK.Companion)
        mockkStatic(ApplicationInfo::class)
        mockkObject(CoreKoinFactory)
        val context = mockk<Application>()
        every { context.applicationInfo } returns mockk(relaxed = true)
        every { context.applicationContext } returns context
        every { MercadoPagoSDK.getInstance() } returns mockk<MercadoPagoSDK>(relaxed = true)
        every { CoreKoinFactory.setKoinModules(any(), any()) } returns mockk()
        val sdkModules = MercadoPagoSdkModulesProvider(publicKey = "public_key", context = context)

        val module = module {
            includes(GooglePayModulesProvider().provideModules())
            includes(sdkModules.provideModules())
        }
        val koin = koinApplication {
            androidContext(context)
            modules(module)
        }

        module.verify(
            extraTypes = listOf(
                Gson::class,
                Context::class,
                Function0::class,
                CoroutineScope::class,
                BuildGooglePayPurchaseUseCase::class,
                GooglePayPaymentDataParser::class,
                Boolean::class,
                GooglePayErrorObservability::class,
            ),
        )
        assertNotNull(koin.koin.get<GooglePayWalletsService>())
        assertNotNull(koin.koin.get<GooglePayTokenizeService>())
        assertNotNull(koin.koin.get<GooglePayWalletsRepository>())
        assertNotNull(koin.koin.get<GooglePayTokenizeRepository>())
        assertNotNull(koin.koin.get<GooglePayClientRepository>())
        assertNotNull(koin.koin.get<GetGooglePayAvailabilityUseCase>())
        assertNotNull(koin.koin.get<TokenizeGooglePayUseCase>())
        assertNotNull(koin.koin.get<LoadGooglePayPaymentDataUseCase>())
        assertNotNull(koin.koin.get<GetGooglePayButtonPaymentMethodsUseCase>())
        assertNotNull(koin.koin.get<GooglePayButtonViewModel>())
        assertNotNull(koin.koin.get<GooglePayTracker>())
        koin.checkModules()
    }
}
