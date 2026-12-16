package com.mercadopago.sdk.android.googlepay.data.remote.mapper

import com.google.gson.Gson
import com.mercadopago.sdk.android.googlepay.data.remote.response.GooglePayTokenizeResponse
import com.mercadopago.sdk.android.googlepay.domain.model.GooglePayTokenizeResult
import com.mercadopago.sdk.android.googlepay.domain.model.MPGooglePayErrorCode
import okhttp3.ResponseBody
import retrofit2.Response

private const val TRANSPORT_FAILURE_STATUS = 599

internal fun Response<ResponseBody>.toTokenizeResult(): GooglePayTokenizeResult {
    val token = if (isSuccessful) body()?.toTokenizeResponse() else null
    val id = token?.id
    val bin = token?.bin
    return when {
        !id.isNullOrBlank() && !bin.isNullOrBlank() -> GooglePayTokenizeResult.Tokenized(tokenId = id, bin = bin)
        code() == TRANSPORT_FAILURE_STATUS -> GooglePayTokenizeResult.Failed(MPGooglePayErrorCode.NETWORK_ERROR)
        else -> GooglePayTokenizeResult.Failed(MPGooglePayErrorCode.TOKENIZATION_FAILED)
    }
}

private fun ResponseBody.toTokenizeResponse(): GooglePayTokenizeResponse? =
    use { body ->
        runCatching { Gson().fromJson(body.charStream(), GooglePayTokenizeResponse::class.java) }.getOrNull()
    }
