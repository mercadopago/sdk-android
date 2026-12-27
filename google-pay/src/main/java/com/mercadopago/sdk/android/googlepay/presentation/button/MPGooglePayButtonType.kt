package com.mercadopago.sdk.android.googlepay.presentation.button

import com.google.pay.button.ButtonType

/** Text of the official Google Pay button, translated by Google to the language of the device. */
enum class MPGooglePayButtonType {
    /** "Buy with Google Pay". */
    BUY,

    /** "Pay with Google Pay". */
    PAY,

    /** "Checkout with Google Pay". */
    CHECKOUT,

    /** "Order with Google Pay". */
    ORDER,

    /** "Book with Google Pay". */
    BOOK,

    /** "Donate with Google Pay". */
    DONATE,

    /** "Subscribe with Google Pay". */
    SUBSCRIBE,

    /** Google Pay logo only. */
    PLAIN,
}

internal fun MPGooglePayButtonType.toPayButtonType(): ButtonType =
    when (this) {
        MPGooglePayButtonType.BUY -> ButtonType.Buy
        MPGooglePayButtonType.PAY -> ButtonType.Pay
        MPGooglePayButtonType.CHECKOUT -> ButtonType.Checkout
        MPGooglePayButtonType.ORDER -> ButtonType.Order
        MPGooglePayButtonType.BOOK -> ButtonType.Book
        MPGooglePayButtonType.DONATE -> ButtonType.Donate
        MPGooglePayButtonType.SUBSCRIBE -> ButtonType.Subscribe
        MPGooglePayButtonType.PLAIN -> ButtonType.Plain
    }
