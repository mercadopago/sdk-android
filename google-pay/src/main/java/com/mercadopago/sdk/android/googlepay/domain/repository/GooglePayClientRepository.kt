package com.mercadopago.sdk.android.googlepay.domain.repository

import com.google.android.gms.tasks.Task
import com.google.android.gms.wallet.PaymentData
import com.mercadopago.sdk.android.googlepay.domain.model.GooglePayCardNetwork
import com.mercadopago.sdk.android.googlepay.domain.model.GooglePayEnvironment
import com.mercadopago.sdk.android.googlepay.domain.model.GooglePayPurchase
import com.mercadopago.sdk.android.googlepay.domain.model.GooglePayReadyToPayResult

internal interface GooglePayClientRepository {
    fun isGooglePlayServicesAvailable(): Boolean

    suspend fun isReadyToPay(
        environment: GooglePayEnvironment,
        networks: Set<GooglePayCardNetwork>,
    ): GooglePayReadyToPayResult

    fun buttonPaymentMethods(
        networks: Set<GooglePayCardNetwork>,
    ): String

    fun loadPaymentData(
        environment: GooglePayEnvironment,
        networks: Set<GooglePayCardNetwork>,
        purchase: GooglePayPurchase,
        publicKey: String,
    ): Task<PaymentData>
}
