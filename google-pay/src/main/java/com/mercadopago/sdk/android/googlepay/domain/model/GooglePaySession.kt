package com.mercadopago.sdk.android.googlepay.domain.model

internal class GooglePaySession(
    val request: GooglePayRequest,
    val publicKey: String,
    val environment: GooglePayEnvironment,
    val purchase: GooglePayPurchase,
    val callback: (MPGooglePayResult<*>) -> Unit,
) {
    var networks: Set<GooglePayCardNetwork> = emptySet()
}
