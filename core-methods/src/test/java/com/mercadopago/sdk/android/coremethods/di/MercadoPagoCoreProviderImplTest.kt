package com.mercadopago.sdk.android.coremethods.di

import com.mercadopago.sdk.core.MercadoPagoCore
import io.mockk.mockk
import io.mockk.verify
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull
import kotlin.test.assertSame

internal class MercadoPagoCoreProviderImplTest {
    private val createdPublicKeys = mutableListOf<String>()
    private val createdCores = mutableListOf<MercadoPagoCore>()
    private var publicKey: String? = "TEST-public-key"

    private val provider = MercadoPagoCoreProviderImpl(
        publicKey = { publicKey },
        createMercadoPagoCore = { publicKey ->
            createdPublicKeys += publicKey
            mockk<MercadoPagoCore>(relaxed = true).also { createdCores += it }
        },
    )

    @Test
    fun `given the same public key when the core is read twice then it reuses the instance`() {
        val first = provider.getMercadoPagoCore()
        val second = provider.getMercadoPagoCore()

        assertSame(first, second)
        assertEquals(listOf("TEST-public-key"), createdPublicKeys)
    }

    @Test
    fun `given a new public key when the core is read then it closes the old core and creates a new one`() {
        val first = provider.getMercadoPagoCore()
        publicKey = "TEST-other-public-key"

        val second = provider.getMercadoPagoCore()

        assertSame(createdCores[1], second)
        assertEquals(listOf("TEST-public-key", "TEST-other-public-key"), createdPublicKeys)
        verify(exactly = 1) { requireNotNull(first).close() }
    }

    @Test
    fun `given no public key when the core is read then it returns null without creating an instance`() {
        listOf(null, "", " ").forEach { missingPublicKey ->
            publicKey = missingPublicKey

            assertNull(provider.getMercadoPagoCore())
        }
        assertEquals(emptyList(), createdPublicKeys)
    }

    @Test
    fun `given the core cannot be built when the core is read then it returns null`() {
        val failingProvider = MercadoPagoCoreProviderImpl(
            publicKey = { "TEST-public-key" },
            createMercadoPagoCore = { throw IllegalArgumentException("The product id must not be blank") },
        )

        assertNull(failingProvider.getMercadoPagoCore())
    }

    @Test
    fun `given the key changes back when the core is read then each change gets its own instance`() {
        val first = provider.getMercadoPagoCore()
        publicKey = "TEST-other-public-key"
        provider.getMercadoPagoCore()
        publicKey = "TEST-public-key"

        val third = provider.getMercadoPagoCore()

        assertEquals(3, createdCores.size)
        assertSame(createdCores[2], third)
        verify(exactly = 1) { requireNotNull(first).close() }
        verify(exactly = 1) { createdCores[1].close() }
    }

    @Test
    fun `given the new core fails with an unexpected error when the key changes then the old core stays open`() {
        var failCreation = false
        val failingProvider = MercadoPagoCoreProviderImpl(
            publicKey = { publicKey },
            createMercadoPagoCore = {
                check(!failCreation) { "unexpected" }
                mockk<MercadoPagoCore>(relaxed = true).also { createdCores += it }
            },
        )
        val first = failingProvider.getMercadoPagoCore()
        publicKey = "TEST-other-public-key"
        failCreation = true

        assertFailsWith<IllegalStateException> { failingProvider.getMercadoPagoCore() }

        verify(exactly = 0) { requireNotNull(first).close() }
        publicKey = "TEST-public-key"
        assertSame(first, failingProvider.getMercadoPagoCore())
    }
}
