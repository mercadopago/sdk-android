package com.mercadopago.sdk.android.coremethods.data.repository

import com.mercadopago.sdk.android.coremethods.data.datasource.remote.CoreMethodsCoreDataSourceImpl
import com.mercadopago.sdk.android.coremethods.data.datasource.remote.CoreMethodsRemoteDataSourceImpl
import com.mercadopago.sdk.android.coremethods.data.datasource.remote.FeatureFlagRemoteDataSourceImpl
import com.mercadopago.sdk.android.coremethods.data.remote.response.PaymentMethodResponse
import com.mercadopago.sdk.android.coremethods.data.remote.service.CoreMethodsService
import com.mercadopago.sdk.android.coremethods.di.MercadoPagoCoreProviderImpl
import com.mercadopago.sdk.android.coremethods.di.PublicKeyScopedInstance
import com.mercadopago.sdk.android.coremethods.domain.model.PaymentMethod
import com.mercadopago.sdk.android.coremethods.domain.model.ResultError
import com.mercadopago.sdk.android.coremethods.domain.model.params.GetPaymentMethodsParams
import com.mercadopago.sdk.android.coremethods.domain.utils.Result
import com.mercadopago.sdk.common.InternalMercadoPagoApi
import com.mercadopago.sdk.common.model.MPResult
import com.mercadopago.sdk.common.model.MPResultError
import com.mercadopago.sdk.core.MercadoPagoCore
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
import kotlin.test.Test
import kotlin.test.assertEquals
import com.mercadopago.sdk.core.coremethods.domain.model.PaymentMethod as CorePaymentMethod

@OptIn(InternalMercadoPagoApi::class, ExperimentalCoroutinesApi::class)
internal class CoreMethodsRepositoryPaymentMethodsTest {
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

    private val params = GetPaymentMethodsParams(bin = 50314332)
    private val corePaymentMethod =
        CorePaymentMethod(
            id = "master",
            paymentTypeId = "credit_card",
            status = "active",
            processingMode = "aggregator",
            merchantAccountId = "",
            siteId = "MLB",
            thumbnail = null,
            card = null,
            issuer = null,
            additionalInfoNeeded = emptyList(),
        )

    private fun givenCoreMethodsFlag(
        isActive: Boolean,
    ) {
        coEvery { featureFlags.isActive(any<FeatureFlag>()) } returns isActive
        coEvery { coreMethodsService.getPaymentMethods(any(), bin = 50314332) } returns
            Response.success(listOf(PaymentMethodResponse(id = "master")))
        coEvery { mercadoPagoCore.getPaymentMethods(bin = "50314332") } returns
            MPResult.Success(listOf(corePaymentMethod))
    }

    @Test
    fun `given the flag is off when payment methods are read then the legacy path answers`() = runTest {
        givenCoreMethodsFlag(isActive = false)

        assertEquals(Result.Success(listOf(PaymentMethod(id = "master"))), repository.getPaymentMethods(params))
        coVerify(exactly = 0) { mercadoPagoCore.getPaymentMethods(any()) }
    }

    @Test
    fun `given the flag is on when payment methods are read then the core answers with the BIN as text`() = runTest {
        givenCoreMethodsFlag(isActive = true)

        val result = repository.getPaymentMethods(params)

        assertEquals("master", (result as Result.Success).data.single().id)
        coVerify(exactly = 0) { coreMethodsService.getPaymentMethods(any(), any()) }
    }

    @Test
    fun `given the flag is on and the core rejects the BIN when payment methods are read then it is validation`() =
        runTest {
            givenCoreMethodsFlag(isActive = true)
            coEvery { mercadoPagoCore.getPaymentMethods(bin = "") } returns
                MPResult.Failure(MPResultError.Validation(message = "The BIN must have from 6 to 8 digits"))

            assertEquals(
                Result.Error(ResultError.Validation(message = "The BIN must have from 6 to 8 digits")),
                repository.getPaymentMethods(GetPaymentMethodsParams(bin = null)),
            )
            coVerify(exactly = 0) { coreMethodsService.getPaymentMethods(any(), any()) }
        }
}
