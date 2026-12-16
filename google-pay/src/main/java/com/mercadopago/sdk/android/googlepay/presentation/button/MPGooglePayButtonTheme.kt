package com.mercadopago.sdk.android.googlepay.presentation.button

import com.google.pay.button.ButtonTheme

/** Color of the official Google Pay button. */
enum class MPGooglePayButtonTheme {
    /** Dark button, for light backgrounds. */
    DARK,

    /** Light button, for dark backgrounds. */
    LIGHT,
}

internal fun MPGooglePayButtonTheme.toPayButtonTheme(): ButtonTheme =
    when (this) {
        MPGooglePayButtonTheme.DARK -> ButtonTheme.Dark
        MPGooglePayButtonTheme.LIGHT -> ButtonTheme.Light
    }
