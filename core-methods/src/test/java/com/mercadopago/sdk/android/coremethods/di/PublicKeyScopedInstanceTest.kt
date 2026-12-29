package com.mercadopago.sdk.android.coremethods.di

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertSame
import kotlin.test.assertTrue

internal class PublicKeyScopedInstanceTest {
    private var publicKey: String? = "TEST-public-key"
    private var create: (String) -> Resource? = { publicKey -> Resource(publicKey) }
    private val created = mutableListOf<Resource>()
    private var createCalls = 0

    private val instance = PublicKeyScopedInstance(
        publicKey = { publicKey },
        create = { publicKey ->
            createCalls++
            create(publicKey)?.also { created += it }
        },
        close = Resource::close,
    )

    @Test
    fun `given the same public key when get is called twice then it reuses the instance`() {
        val first = instance.get()
        val second = instance.get()

        assertSame(first, second)
        assertEquals(1, created.size)
    }

    @Test
    fun `given a new public key when get is called then it creates a new instance and closes the old one`() {
        val first = requireNotNull(instance.get())
        publicKey = "TEST-other-public-key"

        val second = requireNotNull(instance.get())

        assertEquals("TEST-other-public-key", second.publicKey)
        assertTrue(first.closed)
        assertFalse(second.closed)
    }

    @Test
    fun `given no public key when get is called then it returns null without creating an instance`() {
        listOf(null, "", " ").forEach { missingPublicKey ->
            publicKey = missingPublicKey

            assertNull(instance.get())
        }
        assertTrue(created.isEmpty())
    }

    @Test
    fun `given the instance cannot be created when get is called then it returns null and closes the old one`() {
        val first = requireNotNull(instance.get())
        publicKey = "TEST-other-public-key"
        create = { null }

        assertNull(instance.get())
        assertTrue(first.closed)
    }

    @Test
    fun `given the instance cannot be created when get is called again with the same key then it does not retry`() {
        create = { null }

        assertNull(instance.get())
        assertNull(instance.get())
        assertEquals(1, createCalls)

        publicKey = "TEST-other-public-key"
        create = { publicKey -> Resource(publicKey) }
        assertEquals("TEST-other-public-key", instance.get()?.publicKey)
        assertEquals(2, createCalls)
    }

    @Test
    fun `given the creation fails with an error when the key changes then the old instance stays open`() {
        val first = requireNotNull(instance.get())
        publicKey = "TEST-other-public-key"
        create = { error("unexpected") }

        assertFailsWith<IllegalStateException> { instance.get() }

        assertFalse(first.closed)
        publicKey = "TEST-public-key"
        assertSame(first, instance.get())
    }

    @Test
    fun `given the key changes back when get is called then each change gets its own instance`() {
        val first = requireNotNull(instance.get())
        publicKey = "TEST-other-public-key"
        val second = requireNotNull(instance.get())
        publicKey = "TEST-public-key"

        val third = requireNotNull(instance.get())

        assertEquals(3, created.size)
        assertTrue(first.closed)
        assertTrue(second.closed)
        assertFalse(third.closed)
    }

    private class Resource(val publicKey: String) {
        var closed = false
            private set

        fun close() {
            closed = true
        }
    }
}
