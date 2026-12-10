package com.mercadopago.sdk.android.coremethods.data.repository

import com.mercadopago.sdk.android.coremethods.data.datasource.remote.CoreMethodsCoreDataSourceImpl
import com.mercadopago.sdk.android.coremethods.data.datasource.remote.CoreMethodsRemoteDataSourceImpl
import com.mercadopago.sdk.android.coremethods.data.datasource.remote.FeatureFlagRemoteDataSourceImpl
import com.mercadopago.sdk.android.coremethods.data.remote.response.CardIssuerResponse
import com.mercadopago.sdk.android.coremethods.data.remote.service.CoreMethodsService
import com.mercadopago.sdk.android.coremethods.di.MercadoPagoCoreProviderImpl
import com.mercadopago.sdk.android.coremethods.di.PublicKeyScopedInstance
import com.mercadopago.sdk.android.coremethods.domain.model.CardIssuer
import com.mercadopago.sdk.android.coremethods.domain.model.ResultError
import com.mercadopago.sdk.android.coremethods.domain.model.params.GetCardIssuersParams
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
import com.mercadopago.sdk.core.coremethods.domain.model.CardIssuer as CoreCardIssuer

@OptIn(InternalMercadoPagoApi::class, ExperimentalCoroutinesApi::class)
internal class CoreMethodsRepositoryCardIssuersTest {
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

    private val params = GetCardIssuersParams(bin = 50314332, paymentMethodId = "master")
    private val coreCardIssuer =
        CoreCardIssuer(
            id = "24",
            name = "Mastercard",
            merchantAccountId = "",
            processingMode = "aggregator",
            status = "active",
            thumbnail = "",
        )

    private fun givenCoreMethodsFlag(
        isActive: Boolean,
    ) {
        coEvery { featureFlags.isActive(any<FeatureFlag>()) } returns isActive
        coEvery { coreMethodsService.getCardIssuers(any(), bin = 50314332, paymentMethodId = "master") } returns
            Response.success(listOf(CardIssuerResponse(id = "24")))
        coEvery { mercadoPagoCore.getCardIssuers(bin = "50314332", paymentMethodId = "master") } returns
            MPResult.Success(listOf(coreCardIssuer))
    }

    @Test
    fun `given the flag is off when card issuers are read then the legacy path answers`() = runTest {
        givenCoreMethodsFlag(isActive = false)

        assertEquals(Result.Success(listOf(CardIssuer(id = "24"))), repository.getCardIssuers(params))
        coVerify(exactly = 0) { mercadoPagoCore.getCardIssuers(any(), any()) }
    }

    @Test
    fun `given the flag is on when card issuers are read then the core answers with the BIN as text`() = runTest {
        givenCoreMethodsFlag(isActive = true)

        val result = repository.getCardIssuers(params)

        assertEquals("24", (result as Result.Success).data.single().id)
        coVerify(exactly = 0) { coreMethodsService.getCardIssuers(any(), any(), any()) }
    }

    @Test
    fun `given the flag is on and the core rejects the input when card issuers are read then it is validation`() =
        runTest {
            givenCoreMethodsFlag(isActive = true)
            coEvery { mercadoPagoCore.getCardIssuers(bin = "50314332", paymentMethodId = "") } returns
                MPResult.Failure(MPResultError.Validation(message = "The payment method id must not be blank"))

            assertEquals(
                Result.Error(ResultError.Validation(message = "The payment method id must not be blank")),
                repository.getCardIssuers(GetCardIssuersParams(bin = 50314332, paymentMethodId = null)),
            )
            coVerify(exactly = 0) { coreMethodsService.getCardIssuers(any(), any(), any()) }
        }
}
