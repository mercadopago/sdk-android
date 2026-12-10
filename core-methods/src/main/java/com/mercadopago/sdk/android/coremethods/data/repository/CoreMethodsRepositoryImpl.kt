package com.mercadopago.sdk.android.coremethods.data.repository

import com.mercadopago.sdk.android.coremethods.data.datasource.remote.CoreMethodsCoreDataSource
import com.mercadopago.sdk.android.coremethods.data.datasource.remote.CoreMethodsRemoteDataSource
import com.mercadopago.sdk.android.coremethods.data.remote.mappers.isSupportedByCore
import com.mercadopago.sdk.android.coremethods.data.remote.mappers.toRequest
import com.mercadopago.sdk.android.coremethods.domain.model.CardIssuer
import com.mercadopago.sdk.android.coremethods.domain.model.CardToken
import com.mercadopago.sdk.android.coremethods.domain.model.IdentificationType
import com.mercadopago.sdk.android.coremethods.domain.model.Installment
import com.mercadopago.sdk.android.coremethods.domain.model.PaymentMethod
import com.mercadopago.sdk.android.coremethods.domain.model.ResultError
import com.mercadopago.sdk.android.coremethods.domain.model.SdkFeatureFlag
import com.mercadopago.sdk.android.coremethods.domain.model.params.GenerateCardTokenParams
import com.mercadopago.sdk.android.coremethods.domain.model.params.GetCardIssuersParams
import com.mercadopago.sdk.android.coremethods.domain.model.params.GetInstallmentParams
import com.mercadopago.sdk.android.coremethods.domain.model.params.GetPaymentMethodsParams
import com.mercadopago.sdk.android.coremethods.domain.repository.CoreMethodsRepository
import com.mercadopago.sdk.android.coremethods.domain.repository.FeatureFlagRepository
import com.mercadopago.sdk.android.coremethods.domain.utils.Result

internal class CoreMethodsRepositoryImpl(
    private val dataSource: CoreMethodsRemoteDataSource,
    private val coreMethodsCoreDataSource: CoreMethodsCoreDataSource,
    private val featureFlagRepository: FeatureFlagRepository,
) : CoreMethodsRepository {
    override suspend fun generateCardToken(
        params: GenerateCardTokenParams,
    ): Result<CardToken, ResultError> {
        return if (featureFlagRepository.isActive(SdkFeatureFlag.CORE_METHODS) && params.isSupportedByCore()) {
            coreMethodsCoreDataSource.generateCardToken(params)
        } else {
            dataSource.generateCardToken(params.toRequest())
        }
    }

    override suspend fun getInstallment(
        params: GetInstallmentParams,
    ): Result<List<Installment>, ResultError> {
        return if (featureFlagRepository.isActive(SdkFeatureFlag.CORE_METHODS)) {
            coreMethodsCoreDataSource.getInstallments(
                bin = params.bin?.toString().orEmpty(),
                amount = params.amount?.toDouble() ?: 0.0,
            )
        } else {
            dataSource.getInstallments(params.toRequest())
        }
    }

    override suspend fun getIdentificationTypes(): Result<List<IdentificationType>, ResultError> {
        return if (featureFlagRepository.isActive(SdkFeatureFlag.CORE_METHODS)) {
            coreMethodsCoreDataSource.getIdentificationTypes()
        } else {
            dataSource.getIdentificationTypes()
        }
    }

    override suspend fun getCardIssuers(
        params: GetCardIssuersParams,
    ): Result<List<CardIssuer>, ResultError> {
        return if (featureFlagRepository.isActive(SdkFeatureFlag.CORE_METHODS)) {
            coreMethodsCoreDataSource.getCardIssuers(
                bin = params.bin?.toString().orEmpty(),
                paymentMethodId = params.paymentMethodId.orEmpty(),
            )
        } else {
            dataSource.getCardIssuers(params.toRequest())
        }
    }

    override suspend fun getPaymentMethods(
        params: GetPaymentMethodsParams,
    ): Result<List<PaymentMethod>, ResultError> {
        return if (featureFlagRepository.isActive(SdkFeatureFlag.CORE_METHODS)) {
            coreMethodsCoreDataSource.getPaymentMethods(bin = params.bin?.toString().orEmpty())
        } else {
            dataSource.getPaymentMethods(params.toRequest())
        }
    }
}
