package com.mercadopago.sdk.android.googlepay.presentation.button

/**
 * Appearance of [MPGooglePayButton].
 *
 * @property type text of the official button. Default: [MPGooglePayButtonType.PAY].
 * @property theme color of the official button. Default: [MPGooglePayButtonTheme.DARK].
 * @property unavailableBehavior what the button does while Google Pay is not ready. Default:
 * [MPGooglePayUnavailableBehavior.GONE].
 */
data class MPGooglePayButtonOptions(
    val type: MPGooglePayButtonType = MPGooglePayButtonType.PAY,
    val theme: MPGooglePayButtonTheme = MPGooglePayButtonTheme.DARK,
    val unavailableBehavior: MPGooglePayUnavailableBehavior = MPGooglePayUnavailableBehavior.GONE,
)
