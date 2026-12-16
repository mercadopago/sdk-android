package com.mercadopago.sdk.android.googlepay.presentation.button

/** What [MPGooglePayButton] does while Google Pay is not ready to pay. */
enum class MPGooglePayUnavailableBehavior {
    /** The button takes no space. */
    GONE,

    /**
     * The button keeps an empty space with at least the minimum height of the Google Pay guidelines, so the layout
     * moves less when it shows up.
     */
    INVISIBLE,
}
