package com.mercadopago.sdk.android.coremethods.data.repository

import com.mercadopago.sdk.android.coremethods.data.datasource.remote.CoreMethodsCoreDataSourceImpl
import com.mercadopago.sdk.android.coremethods.data.datasource.remote.CoreMethodsRemoteDataSourceImpl
import com.mercadopago.sdk.android.coremethods.data.datasource.remote.FeatureFlagRemoteDataSourceImpl
import com.mercadopago.sdk.android.coremethods.data.remote.response.InstallmentsResponse
import com.mercadopago.sdk.android.coremethods.data.remote.service.CoreMethodsService
import com.mercadopago.sdk.android.coremethods.di.MercadoPagoCoreProviderImpl
import com.mercadopago.sdk.android.coremethods.di.PublicKeyScopedInstance
import com.mercadopago.sdk.android.coremethods.domain.model.Installment
import com.mercadopago.sdk.android.coremethods.domain.model.ResultError
import com.mercadopago.sdk.android.coremethods.domain.model.params.GetInstallmentParams
import com.mercadopago.sdk.android.coremethods.domain.utils.Result
import com.mercadopago.sdk.common.InternalMercadoPagoApi
import com.mercadopago.sdk.common.model.MPResult
import com.mercadopago.sdk.common.model.MPResultError
import com.mercadopago.sdk.core.MercadoPagoCore
import com.mercadopago.sdk.core.coremethods.domain.model.InstallmentIssuer
import com.mercadopago.sdk.featureflags.FeatureFlag
import com.mercadopago.sdk.featureflags.FeatureFlags
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import retrofit2.Response
import java.math.BigDecimal
import kotlin.test.Test
import kotlin.test.assertEquals
import com.mercadopago.sdk.core.coremethods.domain.model.Installment as CoreInstallment

@OptIn(InternalMercadoPagoApi::class, ExperimentalCoroutinesApi::class)
internal class CoreMethodsRepositoryInstallmentsTest {
    private val coreMethodsService = mockk<CoreMethodsService>()
    private val mercadoPagoCore = mockk<MercadoPagoCore>()
    private val featureFlags = mockk<FeatureFlags>()

    private val repository = CoreMethodsRepositoryImpl(
        dataSource = CoreMethodsRemoteDataSourceImpl(coreMethodsService),
        coreMethodsCoreDataSource = CoreMethodsCoreDataSourceImpl(
            mercadoPagoCoreProvider = MercadoPagoCoreProviderImpl(
                mercadoPagoCore = PublicKeyScopedInstance(
                    publicKey = { "TEST-public-key" },
                    create = { mercadoPagoCore },
                    close = MercadoPagoCore::close,
                ),
            ),
        ),
        featureFlagRepository = FeatureFlagRepositoryImpl(
            featureFlagRemoteDataSource = FeatureFlagRemoteDataSourceImpl(
                featureFlags = PublicKeyScopedInstance(
                    publicKey = { "TEST-public-key" },
                    create = { featureFlags },
                    close = FeatureFlags::close,
                ),
            ),
            coroutineScope = CoroutineScope(UnconfinedTestDispatcher()),
        ),
    )

    private val aggregatorParams =
        GetInstallmentParams(bin = 50314332, processingMode = "aggregator", amount = BigDecimal("100.00"))
    private val coreInstallment =
        CoreInstallment(
            paymentMethodId = "master",
            paymentTypeId = "credit_card",
            thumbnail = "",
            issuer = InstallmentIssuer(id = "24", thumbnail = ""),
            processingMode = "aggregator",
            merchantAccountId = "",
            payerCosts = emptyList(),
            agreements = emptyList(),
        )

    private fun givenCoreMethodsFlag(
        isActive: Boolean,
    ) {
        coEvery { featureFlags.isActive(any<FeatureFlag>()) } returns isActive
        coEvery { coreMethodsService.getInstallments(any(), any(), any(), any()) } returns
            Response.success(listOf(InstallmentsResponse(paymentMethodId = "master")))
        coEvery { mercadoPagoCore.getInstallments(bin = "50314332", amount = 100.0) } returns
            MPResult.Success(listOf(coreInstallment))
    }

    @Test
    fun `given the flag is off when installments are read then the legacy path answers`() = runTest {
        givenCoreMethodsFlag(isActive = false)

        assertEquals(
            Result.Success(listOf(Installment(paymentMethodId = "master"))),
            repository.getInstallment(aggregatorParams),
        )
        coVerify(exactly = 0) { mercadoPagoCore.getInstallments(any(), any()) }
    }

    @Test
    fun `given the flag is on when installments are read then the core answers`() = runTest {
        givenCoreMethodsFlag(isActive = true)

        val result = repository.getInstallment(aggregatorParams)

        assertEquals("master", (result as Result.Success).data.single().paymentMethodId)
        coVerify(exactly = 0) { coreMethodsService.getInstallments(any(), any(), any(), any()) }
    }

    @Test
    fun `given the flag is on in gateway mode when installments are read then the core answers too`() = runTest {
        givenCoreMethodsFlag(isActive = true)

        val result = repository.getInstallment(aggregatorParams.copy(processingMode = "gateway"))

        assertEquals("master", (result as Result.Success).data.single().paymentMethodId)
        coVerify(exactly = 0) { coreMethodsService.getInstallments(any(), any(), any(), any()) }
    }

    @Test
    fun `given the flag is on and the core rejects the amount when installments are read then it is validation`() =
        runTest {
            givenCoreMethodsFlag(isActive = true)
            val invalidAmount =
                MPResultError.Validation(message = "The amount must be a number from 0.01 to 10000000000000")
            coEvery { mercadoPagoCore.getInstallments(bin = "50314332", amount = 0.0) } returns
                MPResult.Failure(invalidAmount)

            assertEquals(
                Result.Error(
                    ResultError.Validation(message = "The amount must be a number from 0.01 to 10000000000000"),
                ),
                repository.getInstallment(aggregatorParams.copy(amount = null)),
            )
            coVerify(exactly = 0) { coreMethodsService.getInstallments(any(), any(), any(), any()) }
        }
}
