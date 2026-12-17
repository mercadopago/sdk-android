package com.mercadopago.sdk.android.googlepay.data.repository

import com.mercadopago.sdk.android.googlepay.data.datasource.remote.GooglePayTokenizeDataSourceImpl
import com.mercadopago.sdk.android.googlepay.data.remote.SAMPLE_BIN
import com.mercadopago.sdk.android.googlepay.data.remote.SAMPLE_TOKEN_ID
import com.mercadopago.sdk.android.googlepay.data.remote.TOKENIZE_WITHOUT_BIN
import com.mercadopago.sdk.android.googlepay.data.remote.TOKENIZE_WITHOUT_ID
import com.mercadopago.sdk.android.googlepay.data.remote.aTokenizeBody
import com.mercadopago.sdk.android.googlepay.data.remote.aTokenizeError
import com.mercadopago.sdk.android.googlepay.data.remote.aTokenizeResponse
import com.mercadopago.sdk.android.googlepay.data.remote.service.GooglePayTokenizeService
import com.mercadopago.sdk.android.googlepay.domain.model.GooglePayTokenizeParams
import com.mercadopago.sdk.android.googlepay.domain.model.GooglePayTokenizeResult
import com.mercadopago.sdk.android.googlepay.domain.model.MPGooglePayErrorCode
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import io.mockk.unmockkAll
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.test.runTest
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.ResponseBody
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Test
import retrofit2.Response
import java.io.IOException
import java.net.ConnectException
import java.net.SocketTimeoutException
import java.net.UnknownHostException

internal class GooglePayTokenizeRepositoryImplTest {
    private val service = mockk<GooglePayTokenizeService>()
    private val repository = GooglePayTokenizeRepositoryImpl(
        dataSource = GooglePayTokenizeDataSourceImpl(service = service, device = { null }),
    )

    @After
    fun tearDown() = unmockkAll()

    private fun respond(
        response: Response<ResponseBody>,
    ) {
        coEvery { service.tokenize(any(), any(), any()) } returns response
    }

    private fun fail(
        error: Throwable,
    ) {
        coEvery { service.tokenize(any(), any(), any()) } throws error
    }

    private val params = GooglePayTokenizeParams(
        payload = "payload",
        siteId = "MLB",
        publicKey = "TEST-public-key",
        testStatus = null,
    )

    private suspend fun tokenize() = repository.tokenize(params)

    private suspend fun assertFailure(
        expected: MPGooglePayErrorCode,
    ) {
        assertEquals(GooglePayTokenizeResult.Failed(expected), tokenize())
        coVerify(exactly = 1) { service.tokenize(any(), any(), any()) }
    }

    @Test
    fun `when the response has id and bin Then it is tokenized with both`() = runTest {
        respond(aTokenizeResponse())

        assertEquals(GooglePayTokenizeResult.Tokenized(tokenId = SAMPLE_TOKEN_ID, bin = SAMPLE_BIN), tokenize())
    }

    @Test
    fun `when the response has no id Then tokenization failed`() = runTest {
        respond(aTokenizeResponse(TOKENIZE_WITHOUT_ID))

        assertFailure(MPGooglePayErrorCode.TOKENIZATION_FAILED)
    }

    @Test
    fun `when the response has no bin Then tokenization failed`() = runTest {
        respond(aTokenizeResponse(TOKENIZE_WITHOUT_BIN))

        assertFailure(MPGooglePayErrorCode.TOKENIZATION_FAILED)
    }

    @Test
    fun `when id or bin is blank Then tokenization failed`() = runTest {
        respond(aTokenizeBody("{\"id\":\" \",\"bin\":\"$SAMPLE_BIN\"}"))
        assertEquals(GooglePayTokenizeResult.Failed(MPGooglePayErrorCode.TOKENIZATION_FAILED), tokenize())

        respond(aTokenizeBody("{\"id\":\"$SAMPLE_TOKEN_ID\",\"bin\":\"\"}"))
        assertEquals(GooglePayTokenizeResult.Failed(MPGooglePayErrorCode.TOKENIZATION_FAILED), tokenize())
    }

    @Test
    fun `when 200 has no body Then tokenization failed`() = runTest {
        respond(Response.success<ResponseBody>(null))

        assertFailure(MPGooglePayErrorCode.TOKENIZATION_FAILED)
    }

    @Test
    fun `when 200 has an empty body Then tokenization failed and not network error`() = runTest {
        respond(aTokenizeBody(""))

        assertFailure(MPGooglePayErrorCode.TOKENIZATION_FAILED)
    }

    @Test
    fun `when 200 has an html body Then tokenization failed and not network error`() = runTest {
        respond(Response.success("<html>oops</html>".toResponseBody("text/html".toMediaType())))

        assertFailure(MPGooglePayErrorCode.TOKENIZATION_FAILED)
    }

    @Test
    fun `when 200 body is not an object Then tokenization failed`() = runTest {
        respond(aTokenizeBody("[\"not an object\"]"))

        assertFailure(MPGooglePayErrorCode.TOKENIZATION_FAILED)
    }

    @Test
    fun `when the status is a client error Then tokenization failed and the call is not retried`() = runTest {
        listOf(400, 401, 403, 404, 422, 429).forEach { status ->
            respond(aTokenizeError(status))

            assertEquals(
                "status $status",
                GooglePayTokenizeResult.Failed(MPGooglePayErrorCode.TOKENIZATION_FAILED),
                tokenize(),
            )
        }
        coVerify(exactly = 6) { service.tokenize(any(), any(), any()) }
    }

    @Test
    fun `when the status is a server error Then tokenization failed`() = runTest {
        respond(aTokenizeError(500))

        assertFailure(MPGooglePayErrorCode.TOKENIZATION_FAILED)
    }

    @Test
    fun `when the server answers 599 Then network error`() = runTest {
        respond(Response.error(599, "{\"code\":\"other\"}".toResponseBody("application/json".toMediaType())))

        assertFailure(MPGooglePayErrorCode.NETWORK_ERROR)
    }

    @Test
    fun `when a server error body looks like a transport failure Then tokenization failed`() = runTest {
        respond(Response.error(503, "{\"code\":\"TIMEOUT\"}".toResponseBody("application/json".toMediaType())))

        assertFailure(MPGooglePayErrorCode.TOKENIZATION_FAILED)
    }

    @Test
    fun `when the call times out Then network error and the call is not retried`() = runTest {
        fail(SocketTimeoutException())

        assertFailure(MPGooglePayErrorCode.NETWORK_ERROR)
    }

    @Test
    fun `when there is no internet Then network error`() = runTest {
        fail(UnknownHostException())

        assertFailure(MPGooglePayErrorCode.NETWORK_ERROR)
    }

    @Test
    fun `when the connection is refused Then network error`() = runTest {
        fail(ConnectException())

        assertFailure(MPGooglePayErrorCode.NETWORK_ERROR)
    }

    @Test
    fun `when any other IO failure happens Then network error`() = runTest {
        fail(IOException("reset"))

        assertFailure(MPGooglePayErrorCode.NETWORK_ERROR)
    }

    @Test(expected = CancellationException::class)
    fun `when the coroutine is cancelled Then cancellation propagates`() = runTest {
        fail(CancellationException("cancelled"))

        tokenize()
    }
}
