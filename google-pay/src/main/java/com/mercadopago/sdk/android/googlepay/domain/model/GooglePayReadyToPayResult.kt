package com.mercadopago.sdk.android.googlepay.domain.model

internal sealed interface GooglePayReadyToPayResult {
    data object Ready : GooglePayReadyToPayResult

    data object NotReady : GooglePayReadyToPayResult

    data object Failed : GooglePayReadyToPayResult
}
