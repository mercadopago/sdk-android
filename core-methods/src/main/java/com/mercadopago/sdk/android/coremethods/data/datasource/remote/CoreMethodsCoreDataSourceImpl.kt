package com.mercadopago.sdk.android.coremethods.data.datasource.remote

import com.mercadopago.sdk.android.coremethods.data.datasource.mappers.UNKNOWN_ERROR
import com.mercadopago.sdk.android.coremethods.data.remote.mappers.safeCoreCall
import com.mercadopago.sdk.android.coremethods.data.remote.mappers.toModel
import com.mercadopago.sdk.android.coremethods.data.remote.mappers.toResult
import com.mercadopago.sdk.android.coremethods.di.MercadoPagoCoreProvider
import com.mercadopago.sdk.android.coremethods.domain.model.IdentificationType
import com.mercadopago.sdk.android.coremethods.domain.model.PaymentMethod
import com.mercadopago.sdk.android.coremethods.domain.model.ResultError
import com.mercadopago.sdk.android.coremethods.domain.utils.Result
import com.mercadopago.sdk.common.model.MPResult
import com.mercadopago.sdk.common.model.MPResultError
import com.mercadopago.sdk.core.MercadoPagoCore

private val NO_CORE_INSTANCE_ERROR = Result.Error(ResultError.Request(message = UNKNOWN_ERROR, code = UNKNOWN_ERROR))

internal class CoreMethodsCoreDataSourceImpl(
    private val mercadoPagoCoreProvider: MercadoPagoCoreProvider,
) : CoreMethodsCoreDataSource {
    override suspend fun getIdentificationTypes(): Result<List<IdentificationType>, ResultError> =
        coreCall(
            call = { getIdentificationTypes() },
            mapper = { identificationTypes -> identificationTypes.map { it.toModel() } },
        )

    override suspend fun getPaymentMethods(
        bin: String,
    ): Result<List<PaymentMethod>, ResultError> =
        coreCall(
            call = { getPaymentMethods(bin = bin) },
            mapper = { paymentMethods -> paymentMethods.map { it.toModel() } },
        )

    private suspend fun <S, R> coreCall(
        call: suspend MercadoPagoCore.() -> MPResult<S, MPResultError>,
        mapper: (S) -> R,
    ): Result<R, ResultError> {
        val mercadoPagoCore = mercadoPagoCoreProvider.getMercadoPagoCore() ?: return NO_CORE_INSTANCE_ERROR
        return safeCoreCall { mercadoPagoCore.call() }.toResult(mapper)
    }
}
