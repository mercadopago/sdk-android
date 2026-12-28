package com.mercadopago.sdk.android.googlepay.data.remote.mapper

import com.mercadopago.sdk.android.googlepay.data.remote.response.GooglePayWalletResponse
import com.mercadopago.sdk.android.googlepay.domain.model.GooglePayCardNetwork

private const val GOOGLE_PAY_WALLET_CODE = "google_pay"

internal fun List<GooglePayWalletResponse?>.toGooglePayNetworks(): Set<GooglePayCardNetwork>? =
    firstOrNull { it?.code == GOOGLE_PAY_WALLET_CODE }?.let { wallet ->
        wallet.supportedPaymentMethods
            .orEmpty()
            .mapNotNullTo(mutableSetOf()) { GooglePayCardNetwork.fromPaymentMethodId(it?.id) }
    }
