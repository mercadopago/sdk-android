package com.mercadopago.sdk.android.googlepay.data.remote.response

import com.google.gson.annotations.SerializedName

internal const val WALLETS_NOT_FOUND_MESSAGE = "Wallets not found"

internal data class GooglePayWalletsErrorResponse(
    @SerializedName("message")
    val message: String?,
)
