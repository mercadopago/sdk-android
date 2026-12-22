package com.mercadopago.sdk.android.googlepay.data.datasource.google

import android.content.Context
import com.google.android.gms.common.ConnectionResult
import com.google.android.gms.common.GoogleApiAvailability
import com.google.android.gms.tasks.Task
import com.google.android.gms.wallet.IsReadyToPayRequest
import com.google.android.gms.wallet.PaymentData
import com.google.android.gms.wallet.PaymentDataRequest
import com.google.android.gms.wallet.PaymentsClient
import com.google.android.gms.wallet.Wallet
import com.mercadopago.sdk.android.googlepay.data.extensions.await
import com.mercadopago.sdk.android.googlepay.data.extensions.toWalletEnvironment
import com.mercadopago.sdk.android.googlepay.domain.model.GooglePayEnvironment

internal class GooglePayClientDataSourceImpl(
    context: Context,
    private val googleApiAvailability: GoogleApiAvailability = GoogleApiAvailability.getInstance(),
    private val paymentsClient: (GooglePayEnvironment) -> PaymentsClient = {
        createPaymentsClient(context.applicationContext, it)
    },
) : GooglePayClientDataSource {
    private val context: Context = context.applicationContext

    override fun isGooglePlayServicesAvailable(): Boolean =
        googleApiAvailability.isGooglePlayServicesAvailable(context) == ConnectionResult.SUCCESS

    override suspend fun isReadyToPay(
        environment: GooglePayEnvironment,
        requestJson: String,
    ): Boolean = paymentsClient(environment).isReadyToPay(IsReadyToPayRequest.fromJson(requestJson)).await()

    override fun loadPaymentData(
        environment: GooglePayEnvironment,
        requestJson: String,
    ): Task<PaymentData> = paymentsClient(environment).loadPaymentData(PaymentDataRequest.fromJson(requestJson))
}

private fun createPaymentsClient(
    context: Context,
    environment: GooglePayEnvironment,
): PaymentsClient =
    Wallet.getPaymentsClient(
        context,
        Wallet.WalletOptions
            .Builder()
            .setEnvironment(environment.toWalletEnvironment())
            .build(),
    )
