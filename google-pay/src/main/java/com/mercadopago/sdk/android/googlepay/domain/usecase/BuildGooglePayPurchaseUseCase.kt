package com.mercadopago.sdk.android.googlepay.domain.usecase

import com.mercadopago.sdk.android.domain.model.CountryCode
import com.mercadopago.sdk.android.googlepay.domain.extensions.currencyOrDefault
import com.mercadopago.sdk.android.googlepay.domain.extensions.merchantMessage
import com.mercadopago.sdk.android.googlepay.domain.extensions.validationMessage
import com.mercadopago.sdk.android.googlepay.domain.model.GooglePayEnvironment
import com.mercadopago.sdk.android.googlepay.domain.model.GooglePayPurchase
import com.mercadopago.sdk.android.googlepay.domain.model.GooglePayPurchaseResult
import com.mercadopago.sdk.android.googlepay.domain.model.GooglePaySite
import com.mercadopago.sdk.android.googlepay.domain.model.MPGooglePayError
import com.mercadopago.sdk.android.googlepay.domain.model.MPGooglePayErrorCode
import com.mercadopago.sdk.android.googlepay.domain.model.MPGooglePayMerchant
import com.mercadopago.sdk.android.googlepay.domain.model.MPGooglePayTransaction

internal class BuildGooglePayPurchaseUseCase {
    operator fun invoke(
        transaction: MPGooglePayTransaction,
        country: CountryCode,
        merchant: MPGooglePayMerchant?,
        environment: GooglePayEnvironment,
    ): GooglePayPurchaseResult {
        val site = GooglePaySite.fromCountry(country)
        val currency = transaction.currencyOrDefault(site)
        val message = transaction.validationMessage(site) ?: environment.merchantMessage(merchant)
        return if (message != null || currency == null) {
            GooglePayPurchaseResult.Invalid(
                MPGooglePayError(
                    code = MPGooglePayErrorCode.INVALID_CONFIGURATION,
                    message = message.orEmpty(),
                ),
            )
        } else {
            GooglePayPurchaseResult.Valid(
                GooglePayPurchase(
                    totalPrice = transaction.totalPrice,
                    currencyCode = currency,
                    countryCode = site.countryCode,
                    siteId = site.siteId,
                    merchantId = merchant?.id?.takeIf { it.isNotBlank() },
                    merchantName = merchant?.name?.takeIf { it.isNotBlank() },
                ),
            )
        }
    }
}
