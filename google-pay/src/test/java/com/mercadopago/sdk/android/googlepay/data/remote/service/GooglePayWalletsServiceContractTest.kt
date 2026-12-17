package com.mercadopago.sdk.android.googlepay.data.remote.service

import com.mercadopago.sdk.android.core.utils.PublicKeyStore
import com.mercadopago.sdk.android.googlepay.data.remote.utils.PRODUCT_ID
import com.mercadopago.sdk.android.googlepay.di.provideNetworkModule
import kotlinx.coroutines.runBlocking
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.koin.dsl.koinApplication
import java.io.IOException

internal class GooglePayWalletsServiceContractTest {
    private val server = MockWebServer()

    @Before
    fun setUp() {
        server.start()
    }

    @After
    fun tearDown() {
        PublicKeyStore.publicKey = null
        server.shutdown()
    }

    private fun service(): GooglePayWalletsService {
        val baseUrl = server.url("/").toString()
        return koinApplication {
            modules(provideNetworkModule(baseUrl))
        }.koin.get()
    }

    @Test
    fun `when wallets is requested Then public key and product id travel only in the query`() {
        server.enqueue(MockResponse().setBody("[]"))

        runBlocking { service().getWallets(publicKey = PUBLIC_KEY, productId = "PRODUCT") }

        val request = server.takeRequest()
        assertEquals("GET", request.method)
        assertEquals("/bricks/wallets", request.requestUrl?.encodedPath)
        assertEquals(PUBLIC_KEY, request.requestUrl?.queryParameter("public_key"))
        assertEquals("PRODUCT", request.requestUrl?.queryParameter("product_id"))
        assertEquals(setOf("product_id", "public_key"), request.requestUrl?.queryParameterNames)
        assertFalse(request.headers.names().any { it.contains("key", true) || it.contains("product", true) })
        assertNull(request.getHeader("X-Public-Key"))
        assertNull(request.getHeader("X-Product-Id"))
    }

    @Test
    fun `when the key store has another key Then the session public key is sent`() {
        PublicKeyStore.publicKey = "TEST-OTHER-KEY"
        server.enqueue(MockResponse().setBody("[]"))

        runBlocking { service().getWallets(PUBLIC_KEY) }

        assertEquals(listOf(PUBLIC_KEY), server.takeRequest().requestUrl?.queryParameterValues("public_key"))
    }

    @Test
    fun `when no product id is given Then the SDK product id is sent`() {
        server.enqueue(MockResponse().setBody("[]"))

        runBlocking { service().getWallets(PUBLIC_KEY) }

        assertEquals(PRODUCT_ID, server.takeRequest().requestUrl?.queryParameter("product_id"))
    }

    @Test
    fun `when body has snake case fields Then it is parsed into the response`() {
        server.enqueue(
            MockResponse().setBody(
                """[{"code":"google_pay","supported_payment_methods":[{"id":"visa"},{"id":"master"}]}]""",
            ),
        )

        val response = runBlocking { service().getWallets(PUBLIC_KEY, "P") }

        val wallet = response.body().orEmpty().single()
        assertEquals("google_pay", wallet.code)
        assertEquals(listOf("visa", "master"), wallet.supportedPaymentMethods?.map { it?.id })
    }

    @Test
    fun `when status is an error Then the response is not successful and keeps the status and body`() {
        server.enqueue(MockResponse().setResponseCode(404).setBody("""{"message":"Wallets not found"}"""))

        val response = runBlocking { service().getWallets(PUBLIC_KEY, "P") }

        assertFalse(response.isSuccessful)
        assertEquals(404, response.code())
        assertTrue(response.errorBody()?.string().orEmpty().contains("Wallets not found"))
    }

    @Test
    fun `when body is not the expected json Then parsing throws a non network exception`() {
        server.enqueue(MockResponse().setBody("""{"not":"a list"}"""))

        val failure = runCatching { runBlocking { service().getWallets(PUBLIC_KEY, "P") } }.exceptionOrNull()

        assertNotNull(failure)
        assertFalse(failure is IOException)
    }

    private companion object {
        const val PUBLIC_KEY = "TEST-PUBLIC-KEY"
    }
}
