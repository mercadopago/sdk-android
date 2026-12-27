package com.mercadopago.sdk.android.googlepay.domain.extensions

import com.mercadopago.sdk.android.googlepay.domain.model.GooglePayAvailability
import com.mercadopago.sdk.android.googlepay.domain.model.GooglePayCardNetwork
import com.mercadopago.sdk.android.googlepay.domain.model.GooglePayReadyToPayResult
import com.mercadopago.sdk.android.googlepay.domain.model.MPGooglePayErrorCode

internal fun GooglePayReadyToPayResult.toAvailability(
    networks: Set<GooglePayCardNetwork>,
): GooglePayAvailability =
    when (this) {
        GooglePayReadyToPayResult.Ready -> GooglePayAvailability.Available(networks)
        GooglePayReadyToPayResult.NotReady ->
            GooglePayAvailability.Unavailable(MPGooglePayErrorCode.NO_ELIGIBLE_PAYMENT_METHOD)
        GooglePayReadyToPayResult.Failed ->
            GooglePayAvailability.Unavailable(MPGooglePayErrorCode.IS_READY_TO_PAY_FAILED)
    }
