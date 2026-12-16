package com.mercadopago.sdk.android.googlepay.presentation.button

internal sealed interface GooglePayButtonUiState {
    data object Hidden : GooglePayButtonUiState

    data class Ready(val allowedPaymentMethods: String) : GooglePayButtonUiState
}
