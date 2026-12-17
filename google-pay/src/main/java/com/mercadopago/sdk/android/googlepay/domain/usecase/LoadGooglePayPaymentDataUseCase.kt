package com.mercadopago.sdk.android.googlepay.domain.usecase

import com.google.android.gms.tasks.Task
import com.google.android.gms.wallet.PaymentData
import com.mercadopago.sdk.android.googlepay.domain.model.GooglePaySession
import com.mercadopago.sdk.android.googlepay.domain.repository.GooglePayClientRepository

internal class LoadGooglePayPaymentDataUseCase(
    private val clientRepository: GooglePayClientRepository,
) {
    operator fun invoke(
        session: GooglePaySession,
    ): Task<PaymentData> =
        clientRepository.loadPaymentData(
            environment = session.environment,
            networks = session.networks,
            purchase = session.purchase,
            publicKey = session.publicKey,
        )
}
