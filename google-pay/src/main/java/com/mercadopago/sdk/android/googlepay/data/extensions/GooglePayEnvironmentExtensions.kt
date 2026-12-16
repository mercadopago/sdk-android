package com.mercadopago.sdk.android.googlepay.data.extensions

import com.google.android.gms.wallet.WalletConstants
import com.mercadopago.sdk.android.googlepay.domain.model.GooglePayEnvironment

internal fun GooglePayEnvironment.toWalletEnvironment(): Int =
    when (this) {
        GooglePayEnvironment.TEST -> WalletConstants.ENVIRONMENT_TEST
        GooglePayEnvironment.PRODUCTION -> WalletConstants.ENVIRONMENT_PRODUCTION
    }
