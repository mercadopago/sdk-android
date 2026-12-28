package com.mercadopago.sdk.android.googlepay.domain.usecase

import com.mercadopago.sdk.android.googlepay.domain.model.GooglePayCardNetwork
import com.mercadopago.sdk.android.googlepay.domain.model.GooglePayEnvironment
import com.mercadopago.sdk.android.googlepay.domain.model.GooglePayPaymentData
import com.mercadopago.sdk.android.googlepay.domain.model.GooglePayTokenizeParams
import com.mercadopago.sdk.android.googlepay.domain.model.GooglePayTokenizeResult
import com.mercadopago.sdk.android.googlepay.domain.model.MPGooglePayCardType
import com.mercadopago.sdk.android.googlepay.domain.model.MPGooglePayErrorCode
import com.mercadopago.sdk.android.googlepay.domain.model.MPGooglePayResult
import com.mercadopago.sdk.android.googlepay.domain.model.MPGooglePayTestStatus
import com.mercadopago.sdk.android.googlepay.domain.model.MPGooglePayToken
import com.mercadopago.sdk.android.googlepay.domain.repository.GooglePayTokenizeRepository
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

internal class TokenizeGooglePayUseCaseTest {
    private val repository = mockk<GooglePayTokenizeRepository>()
    private val useCase = TokenizeGooglePayUseCase(repository)
    private val paymentData = GooglePayPaymentData(
        payload = PAYLOAD,
        network = GooglePayCardNetwork.MASTER,
        cardType = MPGooglePayCardType.DEBIT_CARD,
        cardDescription = "Mastercard •••• 4444",
    )

    @Before
    fun setUp() {
        coEvery {
            repository.tokenize(any())
        } returns GooglePayTokenizeResult.Tokenized(tokenId = "TOKEN", bin = "555555")
    }

    @Test
    fun `when the payload is tokenized Then the token carries the card data from Google`() = runTest {
        val result = useCase(paymentData, GooglePayEnvironment.PRODUCTION, SITE_ID, PUBLIC_KEY, testStatus = null)

        assertEquals(
            MPGooglePayResult.Success(
                MPGooglePayToken(
                    tokenId = "TOKEN",
                    bin = "555555",
                    paymentMethodId = "master",
                    cardType = MPGooglePayCardType.DEBIT_CARD,
                    cardDescription = "Mastercard •••• 4444",
                ),
            ),
            result,
        )
    }

    @Test
    fun `when tokenize fails Then the error carries the tokenize code`() = runTest {
        coEvery {
            repository.tokenize(any())
        } returns GooglePayTokenizeResult.Failed(MPGooglePayErrorCode.NETWORK_ERROR)

        val result = useCase(paymentData, GooglePayEnvironment.PRODUCTION, SITE_ID, PUBLIC_KEY, testStatus = null)

        assertEquals(MPGooglePayErrorCode.NETWORK_ERROR, (result as MPGooglePayResult.Error).error.code)
    }

    @Test
    fun `when the environment is test Then the test status is sent`() = runTest {
        useCase(
            paymentData,
            GooglePayEnvironment.TEST,
            SITE_ID,
            PUBLIC_KEY,
            testStatus = MPGooglePayTestStatus.APPROVED,
        )

        coVerify { repository.tokenize(params(MPGooglePayTestStatus.APPROVED)) }
    }

    @Test
    fun `when the environment is production Then the test status is not sent`() = runTest {
        useCase(
            paymentData,
            GooglePayEnvironment.PRODUCTION,
            SITE_ID,
            PUBLIC_KEY,
            testStatus = MPGooglePayTestStatus.APPROVED,
        )

        coVerify { repository.tokenize(params(null)) }
    }

    private fun params(
        testStatus: MPGooglePayTestStatus?,
    ) = GooglePayTokenizeParams(
        payload = PAYLOAD,
        siteId = SITE_ID,
        publicKey = PUBLIC_KEY,
        testStatus = testStatus,
    )

    private companion object {
        const val SITE_ID = "MLB"
        const val PUBLIC_KEY = "TEST-public-key"
        const val PAYLOAD = "{\"signature\":\"sig\"}"
    }
}
