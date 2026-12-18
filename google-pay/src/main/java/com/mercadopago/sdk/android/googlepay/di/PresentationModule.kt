package com.mercadopago.sdk.android.googlepay.di

import com.mercadopago.sdk.android.googlepay.MPGooglePay
import com.mercadopago.sdk.android.googlepay.presentation.button.GooglePayButtonViewModel
import org.koin.androidx.viewmodel.dsl.viewModel
import org.koin.core.module.Module
import org.koin.dsl.module

internal fun providePresentationModule(): Module =
    module {
        single { MPGooglePay.getInstance() }
        viewModel {
            GooglePayButtonViewModel(
                googlePay = get(),
                loadPaymentData = get(),
                getButtonPaymentMethods = get(),
                tracker = get(),
            )
        }
    }
