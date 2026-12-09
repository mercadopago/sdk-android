package com.mercadopago.sdk.android.coremethods.data.remote.mappers

import com.mercadopago.sdk.android.coremethods.domain.model.IdentificationType
import kotlin.test.Test
import kotlin.test.assertEquals
import com.mercadopago.sdk.core.coremethods.domain.model.IdentificationType as CoreIdentificationType

internal class CoreIdentificationTypeMapperTest {
    @Test
    fun `given a core identification type when it is mapped then every field matches the legacy model`() {
        val coreIdentificationType =
            CoreIdentificationType(id = "CPF", name = "CPF", type = "number", minLength = 11, maxLength = 11)

        assertEquals(
            IdentificationType(id = "CPF", name = "CPF", type = "number", minLength = 11, maxLength = 11),
            coreIdentificationType.toModel(),
        )
    }

    @Test
    fun `given a core identification type without type when it is mapped then type, mask and placeholder are null`() {
        val identificationType = CoreIdentificationType(
            id = "DNI",
            name = "DNI",
            type = null,
            minLength = 7,
            maxLength = 8,
        ).toModel()

        assertEquals(null, identificationType.type)
        assertEquals(null, identificationType.mask)
        assertEquals(null, identificationType.placeholder)
    }
}
