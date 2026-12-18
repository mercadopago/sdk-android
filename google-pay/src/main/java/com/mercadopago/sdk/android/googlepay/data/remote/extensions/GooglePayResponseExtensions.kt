package com.mercadopago.sdk.android.googlepay.data.remote.extensions

import com.google.gson.Gson
import com.mercadopago.sdk.android.googlepay.data.remote.response.GooglePayWalletsErrorResponse
import com.mercadopago.sdk.android.googlepay.data.remote.response.WALLETS_NOT_FOUND_MESSAGE
import retrofit2.Response
import java.net.HttpURLConnection.HTTP_BAD_REQUEST
import java.net.HttpURLConnection.HTTP_INTERNAL_ERROR
import java.net.HttpURLConnection.HTTP_NOT_FOUND

private const val HTTP_TOO_MANY_REQUESTS = 429

internal fun Response<*>.isClientError(): Boolean {
    val status = code()
    return status in HTTP_BAD_REQUEST until HTTP_INTERNAL_ERROR && status != HTTP_TOO_MANY_REQUESTS
}

internal fun Response<*>.isWalletsNotFound(): Boolean {
    if (code() != HTTP_NOT_FOUND) return false
    val error = runCatching {
        Gson().fromJson(errorBody()?.string(), GooglePayWalletsErrorResponse::class.java)
    }.getOrNull()
    return error?.message?.trim().equals(WALLETS_NOT_FOUND_MESSAGE, ignoreCase = true)
}
