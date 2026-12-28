package com.mercadopago.sdk.android.googlepay.domain.model

/**
 * Purchase data shown in the Google Pay sheet.
 *
 * @property totalPrice integer or with 2 decimals, dot separator. Ex. `"100.00"`.
 * @property currencyCode ISO 4217. Ex. `"BRL"`. `null` uses the currency of the SDK country.
 * @property countryCode ISO 3166-1 alpha-2. Ex. `"BR"`. `null` uses the SDK country.
 */
data class MPGooglePayTransaction(
    val totalPrice: String,
    val currencyCode: String? = null,
    val countryCode: String? = null,
)
