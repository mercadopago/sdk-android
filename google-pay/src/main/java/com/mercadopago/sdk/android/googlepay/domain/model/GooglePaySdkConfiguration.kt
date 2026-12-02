package com.mercadopago.sdk.android.googlepay.domain.model

import com.mercadopago.sdk.android.domain.model.CountryCode

internal data class GooglePaySdkConfiguration(
    val publicKey: String,
    val countryCode: CountryCode,
)
