package com.mercadopago.sdk.android.googlepay.data.repository

import com.mercadopago.sdk.android.core.di.RetrofitServiceFactory
import com.mercadopago.sdk.android.googlepay.data.datasource.remote.GooglePayWalletsDataSourceImpl
import com.mercadopago.sdk.android.googlepay.data.remote.service.GooglePayWalletsService
import com.mercadopago.sdk.android.googlepay.domain.model.GooglePayWalletsResult
import com.mercadopago.sdk.android.googlepay.domain.model.MPGooglePayErrorCode
import kotlinx.coroutines.test.runTest
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

internal class GooglePayWalletsRepositoryMalformedBodyTest {
    private val server = MockWebServer()

    @Before
    fun setUp() {
        server.start()
    }

    @After
    fun tearDown() {
        server.shutdown()
    }

    private fun repository(): GooglePayWalletsRepositoryImpl {
        val service = RetrofitServiceFactory(publicKey = null, baseUrl = server.url("/").toString())
            .createService(GooglePayWalletsService::class.java)
        return GooglePayWalletsRepositoryImpl(GooglePayWalletsDataSourceImpl(service))
    }

    @Test
    fun `when 200 body is an object instead of a list Then wallets fetch failed`() = runTest {
        server.enqueue(MockResponse().setBody("""{"message":"x"}"""))

        assertEquals(
            GooglePayWalletsResult.Failure(MPGooglePayErrorCode.WALLETS_FETCH_FAILED),
            repository().getWallets("TEST-PUBLIC-KEY"),
        )
    }

    @Test
    fun `when 200 body is not json Then wallets fetch failed`() = runTest {
        server.enqueue(MockResponse().setBody("not json"))

        assertEquals(
            GooglePayWalletsResult.Failure(MPGooglePayErrorCode.WALLETS_FETCH_FAILED),
            repository().getWallets("TEST-PUBLIC-KEY"),
        )
    }
}
