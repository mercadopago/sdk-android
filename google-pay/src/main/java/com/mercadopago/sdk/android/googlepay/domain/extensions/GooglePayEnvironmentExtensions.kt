package com.mercadopago.sdk.android.googlepay.domain.extensions

import com.mercadopago.sdk.android.googlepay.domain.model.GooglePayEnvironment
import com.mercadopago.sdk.android.googlepay.domain.model.MPGooglePayMerchant

private const val MISSING_MERCHANT = "merchant is required with a production public key"
private const val INVALID_MERCHANT_ID = "merchant id must have 12 to 18 characters with a production public key"
private const val MISSING_MERCHANT_NAME = "merchant name is required with a production public key"
private val MERCHANT_ID_LENGTH = 12..18

internal fun GooglePayEnvironment.merchantMessage(
    merchant: MPGooglePayMerchant?,
): String? =
    when {
        this != GooglePayEnvironment.PRODUCTION -> null
        merchant == null -> MISSING_MERCHANT
        merchant.id.isBlank() || merchant.id.length !in MERCHANT_ID_LENGTH -> INVALID_MERCHANT_ID
        merchant.name.isBlank() -> MISSING_MERCHANT_NAME
        else -> null
    }
