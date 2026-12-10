package com.mercadopago.sdk.android.coremethods.domain.interactor

import com.mercadopago.sdk.android.core.di.CoreKoinFactory
import com.mercadopago.sdk.android.coremethods.domain.repository.FeatureFlagRepository
import com.mercadopago.sdk.android.initializer.MercadoPagoSDK
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkObject
import io.mockk.unmockkAll
import io.mockk.verify
import org.junit.After
import org.junit.Before
import org.koin.core.Koin
import kotlin.test.Test
import kotlin.test.assertSame

internal class CoreMethodsInstanceTest {
    private val featureFlagRepository = mockk<FeatureFlagRepository>(relaxed = true)
    private val koin = mockk<Koin>(relaxed = true)

    @Before
    fun setup() {
        mockkObject(MercadoPagoSDK.Companion)
        mockkObject(CoreKoinFactory)
        every { MercadoPagoSDK.getInstance() } returns mockk<MercadoPagoSDK>(relaxed = true)
        every { CoreKoinFactory.setKoinModules(any(), any()) } returns koin
        every { koin.get<FeatureFlagRepository>() } returns featureFlagRepository
        CoreMethods.clearInstance()
    }

    @After
    fun tearDown() {
        CoreMethods.clearInstance()
        unmockkAll()
    }

    @Test
    fun `when getInstance is called twice Then it prefetches the feature flags once`() {
        // When
        val first = CoreMethods.getInstance()
        val second = CoreMethods.getInstance()

        // Then
        assertSame(first, second)
        verify(exactly = 1) { featureFlagRepository.prefetch() }
    }
}
