package com.mercadopago.sdk.android.googlepay.domain.usecase

import com.mercadopago.sdk.android.googlepay.domain.model.GooglePayAvailability
import com.mercadopago.sdk.android.googlepay.domain.model.GooglePayCardNetwork
import com.mercadopago.sdk.android.googlepay.domain.model.GooglePayEnvironment
import com.mercadopago.sdk.android.googlepay.domain.model.GooglePayReadyToPayResult
import com.mercadopago.sdk.android.googlepay.domain.model.GooglePayWalletsResult
import com.mercadopago.sdk.android.googlepay.domain.model.MPGooglePayErrorCode
import com.mercadopago.sdk.android.googlepay.domain.repository.GooglePayClientRepository
import com.mercadopago.sdk.android.googlepay.domain.repository.GooglePayWalletsRepository
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

internal class GetGooglePayAvailabilityUseCaseTest {
    private val walletsRepository = mockk<GooglePayWalletsRepository>()
    private val clientRepository = mockk<GooglePayClientRepository>()
    private val useCase = GetGooglePayAvailabilityUseCase(walletsRepository, clientRepository)
    private val networks = setOf(GooglePayCardNetwork.VISA, GooglePayCardNetwork.MASTER)

    @Before
    fun setUp() {
        every { clientRepository.isGooglePlayServicesAvailable() } returns true
        coEvery { walletsRepository.getWallets(PUBLIC_KEY) } returns GooglePayWalletsResult.Success(networks)
    }

    private suspend fun availability() = useCase(GooglePayEnvironment.TEST, PUBLIC_KEY)

    private fun readyToPay(
        result: GooglePayReadyToPayResult,
    ) {
        coEvery { clientRepository.isReadyToPay(GooglePayEnvironment.TEST, networks) } returns result
    }

    @Test
    fun `when the seller has networks and google is ready Then google pay is available with the networks`() =
        runTest {
            readyToPay(GooglePayReadyToPayResult.Ready)

            assertEquals(GooglePayAvailability.Available(networks), availability())
        }

    @Test
    fun `when google play services is missing Then it is unavailable without calling the wallets`() = runTest {
        every { clientRepository.isGooglePlayServicesAvailable() } returns false

        assertEquals(
            GooglePayAvailability.Unavailable(MPGooglePayErrorCode.GOOGLE_PLAY_SERVICES_UNAVAILABLE),
            availability(),
        )
        coVerify(exactly = 0) { walletsRepository.getWallets(PUBLIC_KEY) }
    }

    @Test
    fun `when the wallets fail Then it is unavailable with the wallets code`() = runTest {
        coEvery {
            walletsRepository.getWallets(PUBLIC_KEY)
        } returns GooglePayWalletsResult.Failure(MPGooglePayErrorCode.WALLET_NOT_ENABLED)

        assertEquals(GooglePayAvailability.Unavailable(MPGooglePayErrorCode.WALLET_NOT_ENABLED), availability())
        coVerify(exactly = 0) { clientRepository.isReadyToPay(any(), any()) }
    }

    @Test
    fun `when the seller has no supported network Then it is unavailable without asking google`() = runTest {
        coEvery { walletsRepository.getWallets(PUBLIC_KEY) } returns GooglePayWalletsResult.Success(emptySet())

        assertEquals(GooglePayAvailability.Unavailable(MPGooglePayErrorCode.NO_SUPPORTED_NETWORKS), availability())
        coVerify(exactly = 0) { clientRepository.isReadyToPay(any(), any()) }
    }

    @Test
    fun `when the buyer has no eligible card Then it is unavailable`() = runTest {
        readyToPay(GooglePayReadyToPayResult.NotReady)

        assertEquals(
            GooglePayAvailability.Unavailable(MPGooglePayErrorCode.NO_ELIGIBLE_PAYMENT_METHOD),
            availability(),
        )
    }

    @Test
    fun `when google fails on is ready to pay Then it is unavailable`() = runTest {
        readyToPay(GooglePayReadyToPayResult.Failed)

        assertEquals(GooglePayAvailability.Unavailable(MPGooglePayErrorCode.IS_READY_TO_PAY_FAILED), availability())
    }

    private companion object {
        const val PUBLIC_KEY = "TEST-PUBLIC-KEY"
    }
}
