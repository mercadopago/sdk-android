package com.mercadopago.sdk.android.coremethods.data.datasource.remote

import com.mercadopago.sdk.android.coremethods.di.PublicKeyScopedInstance
import com.mercadopago.sdk.common.InternalMercadoPagoApi
import com.mercadopago.sdk.featureflags.FeatureFlag
import com.mercadopago.sdk.featureflags.FeatureFlags
import io.mockk.coEvery
import io.mockk.mockk
import io.mockk.slot
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull
import kotlin.test.assertTrue

@OptIn(InternalMercadoPagoApi::class)
internal class FeatureFlagRemoteDataSourceImplTest {
    private val featureFlags = mockk<FeatureFlags>(relaxed = true)
    private var publicKey: String? = "TEST-public-key"
    private val dataSource = FeatureFlagRemoteDataSourceImpl(
        featureFlags = PublicKeyScopedInstance(
            publicKey = { publicKey },
            create = { featureFlags },
            close = FeatureFlags::close,
        ),
    )

    @Test
    fun `given a public key when isActive is called then it asks the core with the name and false default`() = runTest {
        val featureFlag = slot<FeatureFlag>()
        coEvery { featureFlags.isActive(capture(featureFlag)) } returns true

        assertTrue(dataSource.isActive(flagName = "sdk_core_methods") == true)
        assertEquals("sdk_core_methods", featureFlag.captured.name)
        assertEquals(false, featureFlag.captured.defaultValue)
    }

    @Test
    fun `given no public key when isActive is called then it returns null`() = runTest {
        publicKey = null

        assertNull(dataSource.isActive(flagName = "sdk_core_methods"))
    }

    @Test
    fun `given the core fails with an error when isActive is called then it returns null`() = runTest {
        coEvery { featureFlags.isActive(any<FeatureFlag>()) } throws IllegalStateException("closed")

        assertNull(dataSource.isActive(flagName = "sdk_core_methods"))
    }

    @Test
    fun `given the core instance is closed during the query when isActive is called then it returns null`() = runTest {
        coEvery { featureFlags.isActive(any<FeatureFlag>()) } throws CancellationException("closed")

        assertNull(dataSource.isActive(flagName = "sdk_core_methods"))
    }

    @Test
    fun `given the caller is cancelled during the query when isActive is called then the cancellation is rethrown`() =
        runTest {
            coEvery { featureFlags.isActive(any<FeatureFlag>()) } coAnswers { awaitCancellation() }
            val query = async(
                start = CoroutineStart.UNDISPATCHED,
            ) { dataSource.isActive(flagName = "sdk_core_methods") }

            query.cancel()

            assertFailsWith<CancellationException> { query.await() }
        }
}
