package com.mercadopago.sdk.android.googlepay.data.repository

import com.google.gson.JsonSyntaxException
import com.mercadopago.sdk.android.googlepay.data.datasource.remote.GooglePayWalletsDataSourceImpl
import com.mercadopago.sdk.android.googlepay.data.remote.response.GooglePaySupportedPaymentMethodResponse
import com.mercadopago.sdk.android.googlepay.data.remote.response.GooglePayWalletResponse
import com.mercadopago.sdk.android.googlepay.data.remote.service.GooglePayWalletsService
import com.mercadopago.sdk.android.googlepay.domain.model.GooglePayCardNetwork
import com.mercadopago.sdk.android.googlepay.domain.model.GooglePayWalletsResult
import com.mercadopago.sdk.android.googlepay.domain.model.MPGooglePayErrorCode
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import io.mockk.unmockkAll
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.test.runTest
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Test
import retrofit2.Response
import java.net.SocketTimeoutException

internal class GooglePayWalletsRepositoryImplTest {
    private val service = mockk<GooglePayWalletsService>()
    private val repository = GooglePayWalletsRepositoryImpl(
        dataSource = GooglePayWalletsDataSourceImpl(service = service),
    )

    @After
    fun tearDown() = unmockkAll()

    private fun respond(
        response: Response<List<GooglePayWalletResponse>>,
    ) {
        coEvery { service.getWallets(any(), any()) } returns response
    }

    private fun wallet(
        code: String?,
        vararg ids: String?,
    ) =
        GooglePayWalletResponse(code, ids.map { GooglePaySupportedPaymentMethodResponse(it) })

    private fun error(
        status: Int,
        body: String = "{}",
    ) =
        Response.error<List<GooglePayWalletResponse>>(status, body.toResponseBody("application/json".toMediaType()))

    private suspend fun fetch() = repository.getWallets("TEST-PUBLIC-KEY")

    private fun assertFailure(
        expected: MPGooglePayErrorCode,
        result: GooglePayWalletsResult,
    ) {
        assertEquals(GooglePayWalletsResult.Failure(expected), result)
    }

    @Test
    fun `when google pay is listed Then the known networks are returned`() = runTest {
        respond(Response.success(listOf(wallet("google_pay", "visa", "master", "amex"))))

        val result = fetch()

        assertEquals(
            GooglePayWalletsResult.Success(
                setOf(GooglePayCardNetwork.VISA, GooglePayCardNetwork.MASTER, GooglePayCardNetwork.AMEX),
            ),
            result,
        )
        coVerify(exactly = 1) { service.getWallets(any(), any()) }
    }

    @Test
    fun `when a network id is unknown or null Then it is ignored`() = runTest {
        respond(Response.success(listOf(wallet("google_pay", "visa", "elo", null, "hipercard"))))

        assertEquals(GooglePayWalletsResult.Success(setOf(GooglePayCardNetwork.VISA)), fetch())
    }

    @Test
    fun `when google pay lists only unknown networks Then success is empty`() = runTest {
        respond(Response.success(listOf(wallet("google_pay", "elo"))))

        assertEquals(GooglePayWalletsResult.Success(emptySet<GooglePayCardNetwork>()), fetch())
    }

    @Test
    fun `when google pay has no payment methods Then success is empty`() = runTest {
        respond(Response.success(listOf(GooglePayWalletResponse("google_pay", null))))

        assertEquals(GooglePayWalletsResult.Success(emptySet<GooglePayCardNetwork>()), fetch())
    }

    @Test
    fun `when other wallets are listed and google pay is not Then wallet not enabled`() = runTest {
        respond(Response.success(listOf(wallet("apple_pay", "visa"), wallet(null, "visa"))))

        assertFailure(MPGooglePayErrorCode.WALLET_NOT_ENABLED, fetch())
    }

    @Test
    fun `when the list is empty Then wallet not enabled`() = runTest {
        respond(Response.success(emptyList()))

        assertFailure(MPGooglePayErrorCode.WALLET_NOT_ENABLED, fetch())
    }

    @Test
    fun `when google pay is repeated Then the first one wins`() = runTest {
        respond(Response.success(listOf(wallet("google_pay", "visa"), wallet("google_pay", "amex"))))

        assertEquals(GooglePayWalletsResult.Success(setOf(GooglePayCardNetwork.VISA)), fetch())
    }

    @Test
    fun `when status is 404 with wallets not found Then wallet not enabled`() = runTest {
        respond(error(404, """{"message":"Wallets not found","error":"not_found","status":404}"""))

        assertFailure(MPGooglePayErrorCode.WALLET_NOT_ENABLED, fetch())
    }

    @Test
    fun `when status is another 404 Then invalid configuration`() = runTest {
        respond(error(404, """{"message":"Route not found"}"""))

        assertFailure(MPGooglePayErrorCode.INVALID_CONFIGURATION, fetch())
    }

    @Test
    fun `when 404 is JSON and the phrase is in another field Then invalid configuration`() = runTest {
        respond(error(404, """{"message":"Route not found","cause":"Wallets not found"}"""))

        assertFailure(MPGooglePayErrorCode.INVALID_CONFIGURATION, fetch())
    }

    @Test
    fun `when 404 is JSON and message only contains the phrase Then invalid configuration`() = runTest {
        respond(error(404, """{"message":"Wallets not found for route"}"""))

        assertFailure(MPGooglePayErrorCode.INVALID_CONFIGURATION, fetch())
    }

    @Test
    fun `when 404 is JSON with padded matching message Then wallet not enabled`() = runTest {
        respond(error(404, """{"message":"  Wallets not found "}"""))

        assertFailure(MPGooglePayErrorCode.WALLET_NOT_ENABLED, fetch())
    }

    @Test
    fun `when status is another 4xx Then invalid configuration`() = runTest {
        listOf(400, 401, 403, 409, 422).forEach { status ->
            respond(error(status))

            assertFailure(MPGooglePayErrorCode.INVALID_CONFIGURATION, fetch())
        }
    }

    @Test
    fun `when status is 429 or 5xx Then wallets fetch failed`() = runTest {
        listOf(429, 500, 502, 503, 504).forEach { status ->
            respond(error(status))

            assertFailure(MPGooglePayErrorCode.WALLETS_FETCH_FAILED, fetch())
        }
    }

    @Test
    fun `when 200 has no body Then wallets fetch failed`() = runTest {
        respond(Response.success<List<GooglePayWalletResponse>>(null))

        assertFailure(MPGooglePayErrorCode.WALLETS_FETCH_FAILED, fetch())
    }

    @Test
    fun `when the network fails Then wallets fetch failed`() = runTest {
        coEvery { service.getWallets(any(), any()) } throws SocketTimeoutException("timeout")

        assertFailure(MPGooglePayErrorCode.WALLETS_FETCH_FAILED, fetch())
    }

    @Test
    fun `when parsing fails Then wallets fetch failed`() = runTest {
        coEvery { service.getWallets(any(), any()) } throws JsonSyntaxException("bad json")

        assertFailure(MPGooglePayErrorCode.WALLETS_FETCH_FAILED, fetch())
    }

    @Test(expected = CancellationException::class)
    fun `when the coroutine is cancelled Then cancellation is not swallowed`() = runTest {
        coEvery { service.getWallets(any(), any()) } throws CancellationException("cancelled")

        fetch()
    }
}
