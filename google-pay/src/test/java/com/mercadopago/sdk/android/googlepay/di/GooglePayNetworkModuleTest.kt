package com.mercadopago.sdk.android.googlepay.di

import com.mercadopago.sdk.android.googlepay.data.remote.request.GooglePayTokenizePaymentMethodRequest
import com.mercadopago.sdk.android.googlepay.data.remote.request.GooglePayTokenizeRequest
import com.mercadopago.sdk.android.googlepay.data.remote.service.GooglePayTokenizeService
import com.mercadopago.sdk.android.googlepay.data.remote.service.GooglePayWalletsService
import com.mercadopago.sdk.android.googlepay.data.remote.utils.PRODUCT_ID
import kotlinx.coroutines.runBlocking
import okhttp3.OkHttpClient
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.koin.core.Koin
import org.koin.dsl.koinApplication
import retrofit2.Retrofit

internal class GooglePayNetworkModuleTest {
    private val server = MockWebServer()

    @Before
    fun setUp() {
        server.start()
    }

    @After
    fun tearDown() {
        server.shutdown()
    }

    private fun koin(): Koin {
        val baseUrl = server.url("/").toString()
        return koinApplication {
            modules(provideNetworkModule(baseUrl))
        }.koin
    }

    @Test
    fun `when the module is loaded Then wallets and tokenize services are provided`() {
        val koin = koin()

        assertNotNull(koin.get<GooglePayWalletsService>())
        assertNotNull(koin.get<GooglePayTokenizeService>())
    }

    @Test
    fun `when the module is loaded Then the client has no interceptor that logs the body or reads the key store`() {
        val client = koin().get<Retrofit>(googlePayRetrofit).callFactory() as OkHttpClient

        assertTrue(client.interceptors.isEmpty())
        assertTrue(client.networkInterceptors.isEmpty())
    }

    @Test
    fun `when tokenize is called Then the session public key goes in the query and in the header`() {
        server.enqueue(MockResponse().setBody("{}"))

        runBlocking {
            koin().get<GooglePayTokenizeService>().tokenize(
                body = GooglePayTokenizeRequest(
                    paymentMethod = GooglePayTokenizePaymentMethodRequest(type = "googlepay", paymentData = "ECV2"),
                    transactionIdentifier = "TRANSACTION",
                    device = null,
                ),
                publicKey = PUBLIC_KEY,
                headers = mapOf(
                    "X-Request-Id" to "REQUEST-ID",
                    "X-Caller-SiteId" to "MLB",
                    "X-Public-Key" to PUBLIC_KEY,
                ),
            )
        }

        val request = server.takeRequest()
        assertEquals("POST", request.method)
        assertEquals("/platforms/pci/googlepay/v1/tokenize", request.requestUrl?.encodedPath)
        assertEquals(PUBLIC_KEY, request.requestUrl?.queryParameter("public_key"))
        assertEquals(PRODUCT_ID, request.getHeader("X-Product-Id"))
        assertEquals("REQUEST-ID", request.getHeader("X-Request-Id"))
        assertEquals(PUBLIC_KEY, request.getHeader("X-Public-Key"))
        assertEquals("MLB", request.getHeader("X-Caller-SiteId"))
    }

    private companion object {
        const val PUBLIC_KEY = "TEST-PUBLIC-KEY"
    }
}
