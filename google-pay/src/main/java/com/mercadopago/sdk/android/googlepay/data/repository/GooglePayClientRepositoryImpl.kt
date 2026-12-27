package com.mercadopago.sdk.android.googlepay.data.repository

import com.google.android.gms.common.api.ApiException
import com.google.android.gms.tasks.Task
import com.google.android.gms.wallet.PaymentData
import com.mercadopago.sdk.android.googlepay.data.datasource.google.GooglePayClientDataSource
import com.mercadopago.sdk.android.googlepay.data.datasource.google.GooglePayRequestFactory
import com.mercadopago.sdk.android.googlepay.domain.model.GooglePayCardNetwork
import com.mercadopago.sdk.android.googlepay.domain.model.GooglePayEnvironment
import com.mercadopago.sdk.android.googlepay.domain.model.GooglePayPurchase
import com.mercadopago.sdk.android.googlepay.domain.model.GooglePayReadyToPayResult
import com.mercadopago.sdk.android.googlepay.domain.repository.GooglePayClientRepository

internal class GooglePayClientRepositoryImpl(
    private val dataSource: GooglePayClientDataSource,
    private val requestFactory: GooglePayRequestFactory,
) : GooglePayClientRepository {
    override fun isGooglePlayServicesAvailable(): Boolean = dataSource.isGooglePlayServicesAvailable()

    override suspend fun isReadyToPay(
        environment: GooglePayEnvironment,
        networks: Set<GooglePayCardNetwork>,
    ): GooglePayReadyToPayResult =
        try {
            val ready = dataSource.isReadyToPay(environment, requestFactory.isReadyToPayRequest(networks))
            if (ready) GooglePayReadyToPayResult.Ready else GooglePayReadyToPayResult.NotReady
        } catch (ignored: ApiException) {
            GooglePayReadyToPayResult.Failed
        }

    override fun buttonPaymentMethods(
        networks: Set<GooglePayCardNetwork>,
    ): String = requestFactory.allowedPaymentMethods(networks)

    override fun loadPaymentData(
        environment: GooglePayEnvironment,
        networks: Set<GooglePayCardNetwork>,
        purchase: GooglePayPurchase,
        publicKey: String,
    ): Task<PaymentData> {
        val request = requestFactory.paymentDataRequest(networks, purchase, publicKey)
        return dataSource.loadPaymentData(environment, request)
    }
}
