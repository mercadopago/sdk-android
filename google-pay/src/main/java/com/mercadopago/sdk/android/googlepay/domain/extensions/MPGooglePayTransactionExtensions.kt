package com.mercadopago.sdk.android.googlepay.domain.extensions

import com.mercadopago.sdk.android.googlepay.domain.model.GooglePaySite
import com.mercadopago.sdk.android.googlepay.domain.model.MPGooglePayTransaction
import java.util.Currency

private const val INVALID_PRICE = "totalPrice must be an integer or have 2 decimals"
private const val MISSING_CURRENCY = "currencyCode is required for this country"
private const val INVALID_CURRENCY = "currencyCode must be an ISO 4217 code"
private const val CURRENCY_MISMATCH = "currencyCode does not match the SDK country"
private const val INVALID_COUNTRY = "countryCode must be an ISO 3166-1 alpha-2 code"
private const val COUNTRY_MISMATCH = "countryCode does not match the SDK country"
private val PRICE_REGEX = Regex("""\d+(\.\d{2})?""")
private val ISO_CURRENCY_CODES: Set<String> by lazy {
    Currency.getAvailableCurrencies().mapTo(mutableSetOf()) { it.currencyCode }
}
private val COUNTRY_REGEX = Regex("[A-Z]{2}")

internal fun MPGooglePayTransaction.currencyOrDefault(
    site: GooglePaySite,
): String? = currencyCode ?: site.currencyCode

internal fun MPGooglePayTransaction.validationMessage(
    site: GooglePaySite,
): String? {
    val message = priceMessage() ?: currencyMessage(site)
    return message ?: countryMessage(site)
}

private fun MPGooglePayTransaction.priceMessage(): String? {
    val valid = PRICE_REGEX.matches(totalPrice)
    return INVALID_PRICE.takeUnless { valid }
}

private fun MPGooglePayTransaction.currencyMessage(
    site: GooglePaySite,
): String? {
    val informed = currencyCode
    return when {
        currencyOrDefault(site) == null -> MISSING_CURRENCY
        informed == null -> null
        informed !in ISO_CURRENCY_CODES -> INVALID_CURRENCY
        site.currencyCode != null && informed != site.currencyCode -> CURRENCY_MISMATCH
        else -> null
    }
}

private fun MPGooglePayTransaction.countryMessage(
    site: GooglePaySite,
): String? {
    val informed = countryCode
    return when {
        informed == null -> null
        !COUNTRY_REGEX.matches(informed) -> INVALID_COUNTRY
        informed != site.countryCode -> COUNTRY_MISMATCH
        else -> null
    }
}
