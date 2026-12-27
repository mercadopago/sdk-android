package com.mercadopago.sdk.android.googlepay.di

import com.mercadopago.sdk.android.core.utils.isDebugApp
import com.mercadopago.sdk.android.googlepay.analytics.GooglePayTracker
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.Module
import org.koin.dsl.module

internal fun provideAnalyticsModule(): Module =
    module {
        single { GooglePayTracker(developerMode = isDebugApp(androidContext())) }
    }
