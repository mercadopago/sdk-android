package com.mercadopago.sdk.android.googlepay.di

import com.mercadopago.sdk.android.googlepay.domain.usecase.GetGooglePayAvailabilityUseCase
import com.mercadopago.sdk.android.googlepay.domain.usecase.GetGooglePayButtonPaymentMethodsUseCase
import com.mercadopago.sdk.android.googlepay.domain.usecase.LoadGooglePayPaymentDataUseCase
import com.mercadopago.sdk.android.googlepay.domain.usecase.TokenizeGooglePayUseCase
import org.koin.core.module.Module
import org.koin.dsl.module

internal fun provideUseCaseModule(): Module =
    module {
        factory { GetGooglePayAvailabilityUseCase(walletsRepository = get(), clientRepository = get()) }
        factory { TokenizeGooglePayUseCase(repository = get()) }
        factory { LoadGooglePayPaymentDataUseCase(clientRepository = get()) }
        factory { GetGooglePayButtonPaymentMethodsUseCase(clientRepository = get()) }
    }
