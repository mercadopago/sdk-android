package com.mercadopago.sdk.android.googlepay.data.datasource.remote

import com.mercadolibre.android.device.sdk.domain.Device
import com.mercadopago.sdk.android.core.utils.NETWORK_ERROR_CODE_NO_INTERNET
import com.mercadopago.sdk.android.googlepay.data.remote.aTokenizeResponse
import com.mercadopago.sdk.android.googlepay.data.remote.request.GooglePayTokenizeRequest
import com.mercadopago.sdk.android.googlepay.data.remote.service.GooglePayTokenizeService
import com.mercadopago.sdk.android.googlepay.domain.model.GooglePayTokenizeParams
import com.mercadopago.sdk.android.googlepay.domain.model.MPGooglePayTestStatus
import io.mockk.coEvery
import io.mockk.mockk
import io.mockk.slot
import io.mockk.unmockkAll
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test
import java.net.UnknownHostException
import java.util.UUID

internal class GooglePayTokenizeDataSourceImplTest {
    private val service = mockk<GooglePayTokenizeService>()
    private val device = Device()

    @After
    fun tearDown() = unmockkAll()

    private fun dataSource(
        newId: () -> String = SequentialIds(),
    ) = GooglePayTokenizeDataSourceImpl(service = service, device = { device }, newId = newId)

    private fun params(
        testStatus: MPGooglePayTestStatus? = null,
    ) = GooglePayTokenizeParams(
        payload = PAYLOAD,
        siteId = SITE_ID,
        publicKey = PUBLIC_KEY,
        testStatus = testStatus,
    )

    @Test
    fun `when tokenize is called Then the site id and the public key are sent`() =
        runTest {
            coEvery {
                service.tokenize(
                    any(),
                    match { it["X-Caller-SiteId"] == SITE_ID && it["X-Public-Key"] == PUBLIC_KEY },
                    PUBLIC_KEY,
                )
            } returns aTokenizeResponse()

            assertTrue(dataSource().tokenize(params()).isSuccessful)
        }

    @Test
    fun `when tokenize is called Then the payload, the device and the test status are sent`() =
        runTest {
            val body = slot<GooglePayTokenizeRequest>()
            coEvery {
                service.tokenize(capture(body), match { it["X-Test-Status"] == "APRO" }, any())
            } returns aTokenizeResponse()

            dataSource().tokenize(params(testStatus = MPGooglePayTestStatus.APPROVED))

            assertEquals("googlepay", body.captured.paymentMethod.type)
            assertEquals(PAYLOAD, body.captured.paymentMethod.paymentData)
            assertSame(device, body.captured.device)
        }

    @Test
    fun `when tokenize is called twice Then each call has a new transaction identifier and request id`() =
        runTest {
            val bodies = mutableListOf<GooglePayTokenizeRequest>()
            val headers = mutableListOf<Map<String, String>>()
            coEvery {
                service.tokenize(capture(bodies), capture(headers), any())
            } returns aTokenizeResponse()
            val dataSource = dataSource()

            dataSource.tokenize(params())
            dataSource.tokenize(params())

            assertEquals(listOf("id-1", "id-3"), bodies.map { it.transactionIdentifier })
            assertEquals(listOf("id-2", "id-4"), headers.map { it["X-Request-Id"] })
        }

    @Test
    fun `when no id generator is given Then the identifiers are random UUIDs`() =
        runTest {
            val bodies = mutableListOf<GooglePayTokenizeRequest>()
            coEvery {
                service.tokenize(capture(bodies), any(), any())
            } returns aTokenizeResponse()
            val dataSource = GooglePayTokenizeDataSourceImpl(service = service, device = { device })

            dataSource.tokenize(params())
            dataSource.tokenize(params())

            val ids = bodies.map { UUID.fromString(it.transactionIdentifier).toString() }
            assertNotEquals(ids[0], ids[1])
        }

    @Test
    fun `when the service answers Then the response is returned unchanged`() =
        runTest {
            val response = aTokenizeResponse()
            coEvery { service.tokenize(any(), any(), any()) } returns response

            assertSame(response, dataSource().tokenize(params()))
        }

    @Test
    fun `when the transport fails Then the core transport error response is returned`() =
        runTest {
            coEvery { service.tokenize(any(), any(), any()) } throws UnknownHostException()

            val response = dataSource().tokenize(params())

            assertFalse(response.isSuccessful)
            assertTrue(response.errorBody()?.string().orEmpty().contains(NETWORK_ERROR_CODE_NO_INTERNET))
        }

    private class SequentialIds : () -> String {
        private var count = 0

        override fun invoke(): String = "id-${++count}"
    }

    private companion object {
        const val SITE_ID = "MLB"
        const val PUBLIC_KEY = "TEST-public-key"
        const val PAYLOAD = "{\"signature\":\"sig\",\"protocolVersion\":\"ECv2\"}"
    }
}
