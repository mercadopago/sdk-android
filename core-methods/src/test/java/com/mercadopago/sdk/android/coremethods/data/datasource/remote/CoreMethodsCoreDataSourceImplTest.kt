package com.mercadopago.sdk.android.coremethods.data.datasource.remote

import com.mercadopago.sdk.android.coremethods.di.MercadoPagoCoreProvider
import com.mercadopago.sdk.android.coremethods.domain.model.IdentificationType
import com.mercadopago.sdk.android.coremethods.domain.model.ResultError
import com.mercadopago.sdk.android.coremethods.domain.utils.Result
import com.mercadopago.sdk.common.model.MPResult
import com.mercadopago.sdk.common.model.MPResultError
import com.mercadopago.sdk.core.MercadoPagoCore
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import com.mercadopago.sdk.core.coremethods.domain.model.IdentificationType as CoreIdentificationType

internal class CoreMethodsCoreDataSourceImplTest {
    private val mercadoPagoCore = mockk<MercadoPagoCore>()
    private val mercadoPagoCoreProvider = mockk<MercadoPagoCoreProvider> {
        every { getMercadoPagoCore() } returns mercadoPagoCore
    }
    private val dataSource = CoreMethodsCoreDataSourceImpl(mercadoPagoCoreProvider = mercadoPagoCoreProvider)

    @Test
    fun `given the core returns identification types when they are read then they are SDK models`() = runTest {
        val coreIdentificationType =
            CoreIdentificationType(id = "CPF", name = "CPF", type = "number", minLength = 11, maxLength = 11)
        coEvery { mercadoPagoCore.getIdentificationTypes() } returns MPResult.Success(listOf(coreIdentificationType))

        assertEquals(
            Result.Success(
                listOf(IdentificationType(id = "CPF", name = "CPF", type = "number", minLength = 11, maxLength = 11)),
            ),
            dataSource.getIdentificationTypes(),
        )
    }

    @Test
    fun `given the core fails when identification types are read then the error is the SDK error`() = runTest {
        coEvery { mercadoPagoCore.getIdentificationTypes() } returns
            MPResult.Failure(MPResultError.Api(httpStatus = 401, code = "unauthorized", message = "invalid public key"))

        assertEquals(
            Result.Error(ResultError.Request(message = "invalid public key", code = "unauthorized")),
            dataSource.getIdentificationTypes(),
        )
    }

    @Test
    fun `given there is no core instance when identification types are read then it returns an unknown error`() =
        runTest {
            every { mercadoPagoCoreProvider.getMercadoPagoCore() } returns null

            assertEquals(
                Result.Error(ResultError.Request(message = "UNKNOWN_ERROR", code = "UNKNOWN_ERROR")),
                dataSource.getIdentificationTypes(),
            )
        }
}
