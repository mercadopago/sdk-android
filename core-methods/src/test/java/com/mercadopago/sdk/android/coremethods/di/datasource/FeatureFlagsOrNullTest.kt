package com.mercadopago.sdk.android.coremethods.di.datasource

import com.mercadopago.sdk.common.InternalMercadoPagoApi
import kotlin.test.Test
import kotlin.test.assertNull

@OptIn(InternalMercadoPagoApi::class)
internal class FeatureFlagsOrNullTest {
    @Test
    fun `given the core builder rejects the public key when the flags are read then it returns null`() {
        assertNull(featureFlagsOrNull(publicKey = " "))
    }
}
