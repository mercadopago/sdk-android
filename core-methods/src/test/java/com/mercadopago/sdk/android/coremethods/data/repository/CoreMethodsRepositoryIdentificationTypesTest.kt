package com.mercadopago.sdk.android.coremethods.data.repository

import com.mercadopago.sdk.android.coremethods.data.datasource.remote.CoreMethodsCoreDataSourceImpl
import com.mercadopago.sdk.android.coremethods.data.datasource.remote.CoreMethodsRemoteDataSourceImpl
import com.mercadopago.sdk.android.coremethods.data.datasource.remote.FeatureFlagRemoteDataSourceImpl
import com.mercadopago.sdk.android.coremethods.data.remote.response.IdentificationTypesResponse
import com.mercadopago.sdk.android.coremethods.data.remote.service.CoreMethodsService
import com.mercadopago.sdk.android.coremethods.di.MercadoPagoCoreProviderImpl
import com.mercadopago.sdk.android.coremethods.di.PublicKeyScopedInstance
import com.mercadopago.sdk.android.coremethods.domain.model.IdentificationType
import com.mercadopago.sdk.android.coremethods.domain.model.ResultError
import com.mercadopago.sdk.android.coremethods.domain.utils.Result
import com.mercadopago.sdk.common.InternalMercadoPagoApi
import com.mercadopago.sdk.common.model.MPResult
import com.mercadopago.sdk.common.model.MPResultError
import com.mercadopago.sdk.common.model.NetworkErrorType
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
import com.mercadopago.sdk.core.coremethods.domain.model.IdentificationType as CoreIdentificationType

@OptIn(InternalMercadoPagoApi::class, ExperimentalCoroutinesApi::class)
internal class CoreMethodsRepositoryIdentificationTypesTest {
    private val coreMethodsService = mockk<CoreMethodsService>()
    private val mercadoPagoCore = mockk<MercadoPagoCore>()
    private val featureFlags = mockk<FeatureFlags>()
    private var mercadoPagoCoreOrNull: MercadoPagoCore? = mercadoPagoCore

    private val repository = CoreMethodsRepositoryImpl(
        dataSource = CoreMethodsRemoteDataSourceImpl(coreMethodsService),
        coreMethodsCoreDataSource = CoreMethodsCoreDataSourceImpl(
            mercadoPagoCoreProvider = MercadoPagoCoreProviderImpl(
                mercadoPagoCore = PublicKeyScopedInstance(
                    publicKey = { "TEST-public-key" },
                    create = { mercadoPagoCoreOrNull },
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

    private val legacyIdentificationType =
        IdentificationTypesResponse(id = "CPF", name = "CPF", type = "number", minLength = 11, maxLength = 11)
    private val coreIdentificationType =
        CoreIdentificationType(id = "CPF", name = "CPF", type = "number", minLength = 11, maxLength = 11)
    private val identificationType =
        IdentificationType(id = "CPF", name = "CPF", type = "number", minLength = 11, maxLength = 11)

    private fun givenCoreMethodsFlag(
        isActive: Boolean,
    ) {
        coEvery { featureFlags.isActive(any<FeatureFlag>()) } returns isActive
        coEvery { coreMethodsService.getIdentificationTypes() } returns
            Response.success(listOf(legacyIdentificationType))
        coEvery { mercadoPagoCore.getIdentificationTypes() } returns MPResult.Success(listOf(coreIdentificationType))
    }

    @Test
    fun `given the flag is off when identification types are read then the legacy path answers`() = runTest {
        givenCoreMethodsFlag(isActive = false)

        assertEquals(Result.Success(listOf(identificationType)), repository.getIdentificationTypes())
        coVerify(exactly = 0) { mercadoPagoCore.getIdentificationTypes() }
    }

    @Test
    fun `given the flag is on when identification types are read then the core answers the same data`() = runTest {
        givenCoreMethodsFlag(isActive = true)

        assertEquals(Result.Success(listOf(identificationType)), repository.getIdentificationTypes())
        coVerify(exactly = 0) { coreMethodsService.getIdentificationTypes() }
    }

    @Test
    fun `given the flag is on and the core fails when identification types are read then the error is returned once`() =
        runTest {
            givenCoreMethodsFlag(isActive = true)
            coEvery { mercadoPagoCore.getIdentificationTypes() } returns
                MPResult.Failure(MPResultError.Network(networkErrorType = NetworkErrorType.TIMEOUT))

            assertEquals(
                Result.Error(ResultError.Request(message = "timeout", code = "TIMEOUT")),
                repository.getIdentificationTypes(),
            )
            coVerify(exactly = 1) { mercadoPagoCore.getIdentificationTypes() }
            coVerify(exactly = 0) { coreMethodsService.getIdentificationTypes() }
        }

    @Test
    fun `given the flag is on and there is no core instance when identification types are read then it is an error`() =
        runTest {
            givenCoreMethodsFlag(isActive = true)
            mercadoPagoCoreOrNull = null

            assertEquals(
                Result.Error(ResultError.Request(message = "UNKNOWN_ERROR", code = "UNKNOWN_ERROR")),
                repository.getIdentificationTypes(),
            )
            coVerify(exactly = 0) { coreMethodsService.getIdentificationTypes() }
        }
}
