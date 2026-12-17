package com.mercadopago.sdk.android.googlepay.data.datasource.remote

import com.mercadopago.sdk.android.core.utils.NETWORK_ERROR_CODE_NO_INTERNET
import com.mercadopago.sdk.android.googlepay.data.remote.response.GooglePayWalletResponse
import com.mercadopago.sdk.android.googlepay.data.remote.service.GooglePayWalletsService
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertFalse
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test
import retrofit2.Response
import java.net.UnknownHostException

internal class GooglePayWalletsDataSourceImplTest {
    private val service = mockk<GooglePayWalletsService>()
    private val dataSource = GooglePayWalletsDataSourceImpl(service)

    @Test
    fun `when the service answers Then the response is returned unchanged`() =
        runTest {
            val wallets = listOf(GooglePayWalletResponse(code = "google_pay", supportedPaymentMethods = null))
            val response = Response.success(wallets)
            coEvery { service.getWallets(PUBLIC_KEY, any()) } returns response

            assertSame(response, dataSource.getWallets(PUBLIC_KEY))
        }

    @Test
    fun `when the transport fails Then the core transport error response is returned`() =
        runTest {
            coEvery { service.getWallets(PUBLIC_KEY, any()) } throws UnknownHostException()

            val response = dataSource.getWallets(PUBLIC_KEY)

            assertFalse(response.isSuccessful)
            assertTrue(response.errorBody()?.string().orEmpty().contains(NETWORK_ERROR_CODE_NO_INTERNET))
        }

    private companion object {
        const val PUBLIC_KEY = "TEST-PUBLIC-KEY"
    }
}
