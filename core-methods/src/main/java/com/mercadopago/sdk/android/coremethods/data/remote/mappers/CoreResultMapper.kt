package com.mercadopago.sdk.android.coremethods.data.remote.mappers

import com.mercadopago.sdk.android.core.utils.NETWORK_ERROR_CODE_NETWORK
import com.mercadopago.sdk.android.core.utils.NETWORK_ERROR_CODE_NO_INTERNET
import com.mercadopago.sdk.android.core.utils.NETWORK_ERROR_CODE_TIMEOUT
import com.mercadopago.sdk.android.coremethods.data.datasource.mappers.EMPTY_BODY_ERROR
import com.mercadopago.sdk.android.coremethods.domain.model.ResultError
import com.mercadopago.sdk.android.coremethods.domain.utils.Result
import com.mercadopago.sdk.common.model.MPResult
import com.mercadopago.sdk.common.model.MPResultError
import com.mercadopago.sdk.common.model.NetworkErrorType
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlin.coroutines.cancellation.CancellationException

private const val EMPTY_BODY_REASON = "EMPTY_BODY"
private const val INVALID_RESPONSE_CODE = "INVALID_RESPONSE"
private const val INVALID_RESPONSE_MESSAGE = "invalid response"

@Suppress("SwallowedException", "TooGenericExceptionCaught")
internal suspend fun <S> safeCoreCall(
    call: suspend () -> MPResult<S, MPResultError>,
): MPResult<S, MPResultError> =
    try {
        call()
    } catch (e: CancellationException) {
        currentCoroutineContext().ensureActive()
        MPResult.Failure(MPResultError.Network(networkErrorType = NetworkErrorType.UNKNOWN))
    } catch (e: Exception) {
        MPResult.Failure(MPResultError.Network(networkErrorType = NetworkErrorType.UNKNOWN))
    }

internal fun <S, R> MPResult<S, MPResultError>.toResult(
    mapper: (S) -> R,
): Result<R, ResultError> =
    when (this) {
        is MPResult.Success -> Result.Success(mapper(data))
        is MPResult.Failure -> Result.Error(error.toResultError())
    }

internal fun MPResultError.toResultError(): ResultError =
    when (this) {
        is MPResultError.Api -> ResultError.Request(message = message, code = code)
        is MPResultError.Network -> networkErrorType.toResultError()
        is MPResultError.InvalidResponse ->
            if (reason == EMPTY_BODY_REASON) {
                EMPTY_BODY_ERROR.error
            } else {
                ResultError.Request(message = INVALID_RESPONSE_MESSAGE, code = INVALID_RESPONSE_CODE)
            }
        is MPResultError.Validation -> ResultError.Validation(message = message)
    }

private fun NetworkErrorType.toResultError(): ResultError.Request =
    when (this) {
        NetworkErrorType.TIMEOUT -> ResultError.Request(message = "timeout", code = NETWORK_ERROR_CODE_TIMEOUT)
        NetworkErrorType.NO_CONNECTION -> ResultError.Request(
            message = "no internet",
            code = NETWORK_ERROR_CODE_NO_INTERNET,
        )
        NetworkErrorType.UNKNOWN -> ResultError.Request(message = "network error", code = NETWORK_ERROR_CODE_NETWORK)
    }
