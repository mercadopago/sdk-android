package com.mercadopago.sdk.android.coremethods.data.remote.mappers

import com.mercadopago.sdk.android.coremethods.domain.model.ResultError
import com.mercadopago.sdk.android.coremethods.domain.utils.Result
import com.mercadopago.sdk.common.model.MPResult
import com.mercadopago.sdk.common.model.MPResultError
import com.mercadopago.sdk.common.model.NetworkErrorType
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

internal class CoreResultMapperTest {
    @Test
    fun `given an api error when it is mapped then it is a request error with the code and message of the body`() {
        val error = MPResultError.Api(httpStatus = 400, code = "bad_request", message = "invalid parameter")

        assertEquals(ResultError.Request(message = "invalid parameter", code = "bad_request"), error.toResultError())
    }

    @Test
    fun `given an api error without body when it is mapped then it keeps UNKNOWN_ERROR as today`() {
        val error = MPResultError.Api(httpStatus = 500, code = "UNKNOWN_ERROR", message = "UNKNOWN_ERROR")

        assertEquals(ResultError.Request(message = "UNKNOWN_ERROR", code = "UNKNOWN_ERROR"), error.toResultError())
    }

    @Test
    fun `given each network error when it is mapped then it has the legacy transport code`() {
        mapOf(
            NetworkErrorType.TIMEOUT to ResultError.Request(message = "timeout", code = "TIMEOUT"),
            NetworkErrorType.NO_CONNECTION to ResultError.Request(message = "no internet", code = "NO_INTERNET"),
            NetworkErrorType.UNKNOWN to ResultError.Request(message = "network error", code = "NETWORK"),
        ).forEach { (networkErrorType, resultError) ->
            assertEquals(resultError, MPResultError.Network(networkErrorType = networkErrorType).toResultError())
        }
    }

    @Test
    fun `given an empty body when it is mapped then it is the legacy empty body error`() {
        val error = MPResultError.InvalidResponse(httpStatus = 200, reason = "EMPTY_BODY")

        assertEquals(ResultError.Request(message = "empty body", code = "200"), error.toResultError())
    }

    @Test
    fun `given a body the core rejects when it is mapped then it is an invalid response error`() {
        listOf("DECODING_FAILED", "INCOMPLETE_CARD_INFO").forEach { reason ->
            val error = MPResultError.InvalidResponse(httpStatus = 200, reason = reason, fieldPath = "[0].min_length")

            assertEquals(
                ResultError.Request(message = "invalid response", code = "INVALID_RESPONSE"),
                error.toResultError(),
            )
        }
    }

    @Test
    fun `given a validation error when it is mapped then it is a validation error with the same message`() {
        val error = MPResultError.Validation(message = "The BIN must have from 6 to 8 digits")

        assertEquals(ResultError.Validation(message = "The BIN must have from 6 to 8 digits"), error.toResultError())
    }

    @Test
    fun `given a success when it is mapped then the data goes through the mapper`() {
        val result = MPResult.Success(listOf(1, 2)).toResult { numbers -> numbers.sum() }

        assertEquals(Result.Success(3), result)
    }

    @Test
    fun `given an unexpected error in the core call when it runs then it is a network failure`() = runTest {
        val result = safeCoreCall<Int> { error("closed") }

        assertEquals(MPResult.Failure(MPResultError.Network(networkErrorType = NetworkErrorType.UNKNOWN)), result)
    }

    @Test
    fun `given the core call is cancelled while the caller is active when it runs then it is a network failure`() =
        runTest {
            val result = safeCoreCall<Int> { throw CancellationException("closed") }

            assertEquals(MPResult.Failure(MPResultError.Network(networkErrorType = NetworkErrorType.UNKNOWN)), result)
        }

    @Test
    fun `given the caller is cancelled during the core call when it runs then the cancellation is rethrown`() =
        runTest {
            val call = async(start = CoroutineStart.UNDISPATCHED) { safeCoreCall<Int> { awaitCancellation() } }

            call.cancel()

            assertFailsWith<CancellationException> { call.await() }
        }
}
