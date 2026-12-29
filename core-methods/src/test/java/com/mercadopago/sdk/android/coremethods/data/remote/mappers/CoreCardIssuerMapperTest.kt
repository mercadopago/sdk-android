package com.mercadopago.sdk.android.coremethods.data.remote.mappers

import com.mercadopago.sdk.android.coremethods.domain.model.CardIssuer
import kotlin.test.Test
import kotlin.test.assertEquals
import com.mercadopago.sdk.core.coremethods.domain.model.CardIssuer as CoreCardIssuer

internal class CoreCardIssuerMapperTest {
    @Test
    fun `given a core card issuer when it is mapped then the fields match the legacy model without the name`() {
        val coreCardIssuer =
            CoreCardIssuer(
                id = "24",
                name = "Mastercard",
                merchantAccountId = "",
                processingMode = "aggregator",
                status = "active",
                thumbnail = "https://example.com/24.gif",
            )

        assertEquals(
            CardIssuer(
                id = "24",
                merchantAccountId = "",
                processingMode = "aggregator",
                status = "active",
                thumbnail = "https://example.com/24.gif",
            ),
            coreCardIssuer.toModel(),
        )
    }
}
