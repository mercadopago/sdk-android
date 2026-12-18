package com.mercadopago.sdk.android.googlepay.data.remote.extensions

import com.mercadopago.sdk.android.googlepay.domain.model.GooglePayTokenizeParams

internal const val REQUEST_ID_HEADER = "X-Request-Id"
internal const val CALLER_SITE_ID_HEADER = "X-Caller-SiteId"
internal const val PUBLIC_KEY_HEADER = "X-Public-Key"
internal const val TEST_STATUS_HEADER = "X-Test-Status"

internal fun GooglePayTokenizeParams.tokenizeHeaders(
    requestId: String,
): Map<String, String> =
    buildMap {
        put(REQUEST_ID_HEADER, requestId)
        put(CALLER_SITE_ID_HEADER, siteId)
        put(PUBLIC_KEY_HEADER, publicKey)
        testStatus?.let { put(TEST_STATUS_HEADER, it.code) }
    }
