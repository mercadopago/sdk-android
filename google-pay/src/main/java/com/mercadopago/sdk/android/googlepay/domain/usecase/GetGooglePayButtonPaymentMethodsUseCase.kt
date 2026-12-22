package com.mercadopago.sdk.android.googlepay.domain.usecase

import com.mercadopago.sdk.android.googlepay.domain.model.GooglePaySession
import com.mercadopago.sdk.android.googlepay.domain.repository.GooglePayClientRepository

internal class GetGooglePayButtonPaymentMethodsUseCase(
    private val clientRepository: GooglePayClientRepository,
) {
    operator fun invoke(
        session: GooglePaySession,
    ): String = clientRepository.buttonPaymentMethods(session.networks)
}
