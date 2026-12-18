package com.mercadopago.sdk.android.googlepay.data.extensions

import com.google.android.gms.wallet.WalletConstants
import com.mercadopago.sdk.android.googlepay.domain.model.GooglePayEnvironment
import org.junit.Assert.assertEquals
import org.junit.Test

internal class GooglePayEnvironmentExtensionsTest {
    @Test
    fun `when the environment is test Then the wallet environment is test`() {
        assertEquals(WalletConstants.ENVIRONMENT_TEST, GooglePayEnvironment.TEST.toWalletEnvironment())
    }

    @Test
    fun `when the environment is production Then the wallet environment is production`() {
        assertEquals(WalletConstants.ENVIRONMENT_PRODUCTION, GooglePayEnvironment.PRODUCTION.toWalletEnvironment())
    }
}
