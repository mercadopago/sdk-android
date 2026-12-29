package com.mercadopago.sdk.android.coremethods.data.repository

import com.mercadopago.sdk.android.coremethods.data.datasource.remote.FeatureFlagRemoteDataSourceImpl
import com.mercadopago.sdk.android.coremethods.di.PublicKeyScopedInstance
import com.mercadopago.sdk.android.coremethods.domain.model.SdkFeatureFlag
import com.mercadopago.sdk.common.InternalMercadoPagoApi
import com.mercadopago.sdk.featureflags.FeatureFlag
import com.mercadopago.sdk.featureflags.FeatureFlags
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import kotlin.coroutines.cancellation.CancellationException
import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

@OptIn(InternalMercadoPagoApi::class, ExperimentalCoroutinesApi::class)
internal class FeatureFlagRepositoryImplTest {
    private val featureFlags = mockk<FeatureFlags>(relaxed = true)
    private val builtPublicKeys = mutableListOf<String>()
    private var publicKey: String? = "TEST-public-key"

    private val repository = FeatureFlagRepositoryImpl(
        featureFlagRemoteDataSource = FeatureFlagRemoteDataSourceImpl(
            featureFlags = PublicKeyScopedInstance(
                publicKey = { publicKey },
                create = { publicKey -> featureFlags.also { builtPublicKeys += publicKey } },
                close = FeatureFlags::close,
            ),
        ),
        coroutineScope = CoroutineScope(UnconfinedTestDispatcher()),
    )

    @Test
    fun `given a public key when prefetch is called then it reads every catalog flag from the core`() {
        repository.prefetch()

        SdkFeatureFlag.entries.forEach { sdkFeatureFlag ->
            coVerify(exactly = 1) {
                featureFlags.isActive(match<FeatureFlag> { it.name == sdkFeatureFlag.flagName })
            }
        }
    }

    @Test
    fun `given the core value when isActive is called then it returns it`() = runTest {
        coEvery { featureFlags.isActive(any<FeatureFlag>()) } returns true

        assertTrue(repository.isActive(SdkFeatureFlag.CORE_METHODS))
    }

    @Test
    fun `given no public key when the repository is used then it returns false without calling the core`() =
        runTest {
            publicKey = null

            repository.prefetch()

            assertFalse(repository.isActive(SdkFeatureFlag.CORE_METHODS))
            assertTrue(builtPublicKeys.isEmpty())
            coVerify(exactly = 0) { featureFlags.isActive(any<FeatureFlag>()) }
        }

    @Test
    fun `given the core query is cancelled while the caller is active when isActive is called then it is false`() =
        runTest {
            coEvery { featureFlags.isActive(any<FeatureFlag>()) } throws CancellationException("closed")

            assertFalse(repository.isActive(SdkFeatureFlag.CORE_METHODS))
        }
}
