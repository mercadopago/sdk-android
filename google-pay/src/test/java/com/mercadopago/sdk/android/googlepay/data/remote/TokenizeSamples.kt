package com.mercadopago.sdk.android.googlepay.data.remote

import okhttp3.MediaType.Companion.toMediaType
import okhttp3.ResponseBody
import okhttp3.ResponseBody.Companion.toResponseBody
import retrofit2.Response

internal const val TOKENIZE_SUCCESS = "tokenize_success.json"
internal const val TOKENIZE_WITHOUT_ID = "tokenize_without_id.json"
internal const val TOKENIZE_WITHOUT_BIN = "tokenize_without_bin.json"
internal const val TOKENIZE_ERROR = "tokenize_error.json"
internal const val SAMPLE_TOKEN_ID = "ff8080814c11e237014c1ff593b57b4d"
internal const val SAMPLE_BIN = "411111"

private val JSON = "application/json".toMediaType()

internal fun loadSample(
    name: String,
): String =
    requireNotNull(Thread.currentThread().contextClassLoader?.getResource("googlepay/$name")) { name }.readText()

internal fun aTokenizeResponse(
    sample: String = TOKENIZE_SUCCESS,
): Response<ResponseBody> = aTokenizeBody(loadSample(sample))

internal fun aTokenizeBody(
    body: String,
): Response<ResponseBody> = Response.success(body.toResponseBody(JSON))

internal fun aTokenizeError(
    status: Int,
): Response<ResponseBody> = Response.error(status, loadSample(TOKENIZE_ERROR).toResponseBody(JSON))
