package com.mercadopago.sdk.android.googlepay.data.datasource.google

import com.google.android.gms.tasks.Task
import com.google.android.gms.wallet.PaymentData
import com.mercadopago.sdk.android.googlepay.domain.model.GooglePayEnvironment

internal interface GooglePayClientDataSource {
    fun isGooglePlayServicesAvailable(): Boolean

    suspend fun isReadyToPay(
        environment: GooglePayEnvironment,
        requestJson: String,
    ): Boolean

    fun loadPaymentData(
        environment: GooglePayEnvironment,
        requestJson: String,
    ): Task<PaymentData>
}
