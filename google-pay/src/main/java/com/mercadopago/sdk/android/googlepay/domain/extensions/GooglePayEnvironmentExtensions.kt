package com.mercadopago.sdk.android.googlepay.domain.extensions

import com.mercadopago.sdk.android.googlepay.domain.model.GooglePayEnvironment
import com.mercadopago.sdk.android.googlepay.domain.model.MPGooglePayMerchant

private const val INVALID_MERCHANT_ID = "merchant id must have 12 to 18 characters with a production public key"
private const val MISSING_MERCHANT_NAME = "merchant name is required with a production public key"
private const val PRODUCTION_WITH_TEST_KEY = "Production requires a production public key"
private const val SANDBOX_WITH_PRODUCTION_KEY =
    "You are running the Sandbox environment with a production public key, check your configuration"
private val MERCHANT_ID_LENGTH = 12..18

internal fun GooglePayEnvironment.merchantMessage(
    merchant: MPGooglePayMerchant?,
): String? =
    when {
        this == GooglePayEnvironment.TEST -> PRODUCTION_WITH_TEST_KEY.takeIf { merchant != null }
        merchant == null -> SANDBOX_WITH_PRODUCTION_KEY
        merchant.id.isBlank() || merchant.id.length !in MERCHANT_ID_LENGTH -> INVALID_MERCHANT_ID
        merchant.name.isBlank() -> MISSING_MERCHANT_NAME
        else -> null
    }
