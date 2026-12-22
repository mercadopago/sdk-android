package com.mercadopago.sdk.android.googlepay.presentation.button

import com.google.pay.button.ButtonTheme
import com.google.pay.button.ButtonType
import org.junit.Assert.assertEquals
import org.junit.Test

internal class MPGooglePayButtonOptionsTest {
    @Test
    fun `when no option is informed Then the button is pay, dark and gone while not ready`() {
        assertEquals(
            MPGooglePayButtonOptions(
                type = MPGooglePayButtonType.PAY,
                theme = MPGooglePayButtonTheme.DARK,
                unavailableBehavior = MPGooglePayUnavailableBehavior.GONE,
            ),
            MPGooglePayButtonOptions(),
        )
    }

    @Test
    fun `when the theme is chosen Then it maps to the Google button theme`() {
        assertEquals(ButtonTheme.Dark, MPGooglePayButtonTheme.DARK.toPayButtonTheme())
        assertEquals(ButtonTheme.Light, MPGooglePayButtonTheme.LIGHT.toPayButtonTheme())
    }

    @Test
    fun `when the type is chosen Then it maps to the Google button type`() {
        assertEquals(
            listOf(
                ButtonType.Buy,
                ButtonType.Pay,
                ButtonType.Checkout,
                ButtonType.Order,
                ButtonType.Book,
                ButtonType.Donate,
                ButtonType.Subscribe,
                ButtonType.Plain,
            ),
            MPGooglePayButtonType.entries.map { it.toPayButtonType() },
        )
    }
}
