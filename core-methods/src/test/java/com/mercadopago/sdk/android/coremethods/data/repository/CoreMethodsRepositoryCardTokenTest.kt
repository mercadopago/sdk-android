package com.mercadopago.sdk.android.coremethods.data.repository

import com.mercadopago.sdk.android.coremethods.data.datasource.remote.CoreMethodsCoreDataSourceImpl
import com.mercadopago.sdk.android.coremethods.data.datasource.remote.CoreMethodsRemoteDataSourceImpl
import com.mercadopago.sdk.android.coremethods.data.datasource.remote.FeatureFlagRemoteDataSourceImpl
import com.mercadopago.sdk.android.coremethods.data.remote.response.CardTokenResponse
import com.mercadopago.sdk.android.coremethods.data.remote.service.CoreMethodsService
import com.mercadopago.sdk.android.coremethods.di.MercadoPagoCoreProviderImpl
import com.mercadopago.sdk.android.coremethods.di.PublicKeyScopedInstance
import com.mercadopago.sdk.android.coremethods.domain.model.CardToken
import com.mercadopago.sdk.android.coremethods.domain.model.ResultError
import com.mercadopago.sdk.android.coremethods.domain.model.params.BuyerIdentificationParam
import com.mercadopago.sdk.android.coremethods.domain.model.params.GenerateCardTokenParams
import com.mercadopago.sdk.android.coremethods.domain.utils.Result
import com.mercadopago.sdk.common.InternalMercadoPagoApi
import com.mercadopago.sdk.common.model.MPResult
import com.mercadopago.sdk.common.model.MPResultError
import com.mercadopago.sdk.core.MercadoPagoCore
import com.mercadopago.sdk.core.coremethods.domain.model.CardData
import com.mercadopago.sdk.core.coremethods.domain.model.SavedCardData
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
import com.mercadopago.sdk.core.coremethods.domain.model.CardToken as CoreCardToken

@OptIn(InternalMercadoPagoApi::class, ExperimentalCoroutinesApi::class)
internal class CoreMethodsRepositoryCardTokenTest {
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

    private val newCard =
        GenerateCardTokenParams(
            cardNumber = "5031433215406351",
            securityCode = "123",
            expirationMonth = 11,
            expirationYear = 2030,
            buyerIdentification = BuyerIdentificationParam(name = "APRO", number = "12345678909", type = "CPF"),
            securityCodeLength = 3,
        )
    private val savedCard = GenerateCardTokenParams(cardId = "card-1", securityCode = "123", securityCodeLength = 3)
    private val coreCardToken = CoreCardToken(token = "core-token", lastFourDigits = "6351", cardId = "card-1")

    private fun givenCoreMethodsFlag(
        isActive: Boolean,
    ) {
        coEvery { featureFlags.isActive(any<FeatureFlag>()) } returns isActive
        coEvery { coreMethodsService.createToken(any(), any(), any(), any()) } returns
            Response.success(CardTokenResponse(id = "legacy-token"))
        coEvery { mercadoPagoCore.createCardToken(cardData = any<CardData>(), securityCodeLength = 3) } returns
            MPResult.Success(coreCardToken)
        coEvery {
            mercadoPagoCore.createCardToken(savedCardData = any<SavedCardData>(), securityCodeLength = 3)
        } returns
            MPResult.Success(coreCardToken)
    }

    @Test
    fun `given the flag is off when a new card token is created then the legacy path answers`() = runTest {
        givenCoreMethodsFlag(isActive = false)

        assertEquals("legacy-token", (repository.generateCardToken(newCard) as Result.Success).data.token)
        coVerify(
            exactly = 0,
        ) { mercadoPagoCore.createCardToken(cardData = any<CardData>(), securityCodeLength = any()) }
    }

    @Test
    fun `given the flag is on when a new card token is created then the core creates it once`() = runTest {
        givenCoreMethodsFlag(isActive = true)

        assertEquals(
            Result.Success(CardToken(token = "core-token", cardId = "card-1", lastFourDigits = "6351")),
            repository.generateCardToken(newCard),
        )
        coVerify(exactly = 1) { mercadoPagoCore.createCardToken(cardData = any<CardData>(), securityCodeLength = 3) }
        coVerify(exactly = 0) { coreMethodsService.createToken(any(), any(), any(), any()) }
    }

    @Test
    fun `given the flag is on when a saved card token is created with the security code then the core creates it`() =
        runTest {
            givenCoreMethodsFlag(isActive = true)

            assertEquals("core-token", (repository.generateCardToken(savedCard) as Result.Success).data.token)
            coVerify(
                exactly = 1,
            ) { mercadoPagoCore.createCardToken(savedCardData = any<SavedCardData>(), securityCodeLength = 3) }
        }

    @Test
    fun `given the flag is on and a saved card with expiration date when the token is created then legacy answers`() =
        runTest {
            givenCoreMethodsFlag(isActive = true)

            val result = repository.generateCardToken(savedCard.copy(expirationMonth = 11, expirationYear = 2030))

            assertEquals("legacy-token", (result as Result.Success).data.token)
            coVerify(exactly = 0) {
                mercadoPagoCore.createCardToken(savedCardData = any<SavedCardData>(), securityCodeLength = any())
            }
        }

    @Test
    fun `given the flag is on and the core rejects the card when the token is created then it is validation once`() =
        runTest {
            givenCoreMethodsFlag(isActive = true)
            coEvery { mercadoPagoCore.createCardToken(cardData = any<CardData>(), securityCodeLength = 3) } returns
                MPResult.Failure(MPResultError.Validation(message = "The card is expired"))

            assertEquals(
                Result.Error(ResultError.Validation(message = "The card is expired")),
                repository.generateCardToken(newCard),
            )
            coVerify(
                exactly = 1,
            ) { mercadoPagoCore.createCardToken(cardData = any<CardData>(), securityCodeLength = 3) }
            coVerify(exactly = 0) { coreMethodsService.createToken(any(), any(), any(), any()) }
        }
}
