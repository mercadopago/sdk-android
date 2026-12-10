package com.mercadopago.sdk.android.coremethods.di

import com.mercadopago.sdk.core.MercadoPagoCore
import io.mockk.mockk
import kotlin.test.Test
import kotlin.test.assertNull
import kotlin.test.assertSame

internal class MercadoPagoCoreProviderImplTest {
    private var publicKey: String? = "TEST-public-key"
    private val mercadoPagoCore = mockk<MercadoPagoCore>(relaxed = true)
    private val provider = MercadoPagoCoreProviderImpl(
        mercadoPagoCore = PublicKeyScopedInstance(
            publicKey = { publicKey },
            create = { mercadoPagoCore },
            close = MercadoPagoCore::close,
        ),
    )

    @Test
    fun `given a public key when the core is read then it returns the core of that key`() {
        assertSame(mercadoPagoCore, provider.getMercadoPagoCore())
    }

    @Test
    fun `given no public key when the core is read then it returns null`() {
        publicKey = null

        assertNull(provider.getMercadoPagoCore())
    }
}
