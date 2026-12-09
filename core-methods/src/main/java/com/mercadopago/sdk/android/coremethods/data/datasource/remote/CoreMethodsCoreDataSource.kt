package com.mercadopago.sdk.android.coremethods.data.datasource.remote

import com.mercadopago.sdk.android.coremethods.domain.model.IdentificationType
import com.mercadopago.sdk.android.coremethods.domain.model.PaymentMethod
import com.mercadopago.sdk.android.coremethods.domain.model.ResultError
import com.mercadopago.sdk.android.coremethods.domain.utils.Result

internal interface CoreMethodsCoreDataSource {
    suspend fun getIdentificationTypes(): Result<List<IdentificationType>, ResultError>

    suspend fun getPaymentMethods(
        bin: String,
    ): Result<List<PaymentMethod>, ResultError>
}
