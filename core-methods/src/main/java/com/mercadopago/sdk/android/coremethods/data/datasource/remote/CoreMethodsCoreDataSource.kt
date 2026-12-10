package com.mercadopago.sdk.android.coremethods.data.datasource.remote

import com.mercadopago.sdk.android.coremethods.domain.model.CardIssuer
import com.mercadopago.sdk.android.coremethods.domain.model.CardToken
import com.mercadopago.sdk.android.coremethods.domain.model.IdentificationType
import com.mercadopago.sdk.android.coremethods.domain.model.Installment
import com.mercadopago.sdk.android.coremethods.domain.model.PaymentMethod
import com.mercadopago.sdk.android.coremethods.domain.model.ResultError
import com.mercadopago.sdk.android.coremethods.domain.model.params.GenerateCardTokenParams
import com.mercadopago.sdk.android.coremethods.domain.utils.Result

internal interface CoreMethodsCoreDataSource {
    suspend fun getIdentificationTypes(): Result<List<IdentificationType>, ResultError>

    suspend fun generateCardToken(
        params: GenerateCardTokenParams,
    ): Result<CardToken, ResultError>

    suspend fun getInstallments(
        bin: String,
        amount: Double,
    ): Result<List<Installment>, ResultError>

    suspend fun getCardIssuers(
        bin: String,
        paymentMethodId: String,
    ): Result<List<CardIssuer>, ResultError>

    suspend fun getPaymentMethods(
        bin: String,
    ): Result<List<PaymentMethod>, ResultError>
}
