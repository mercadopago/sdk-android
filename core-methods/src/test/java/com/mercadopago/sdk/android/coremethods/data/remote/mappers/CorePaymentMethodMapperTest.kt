package com.mercadopago.sdk.android.coremethods.data.remote.mappers

import com.mercadopago.sdk.android.coremethods.domain.model.CardModel
import com.mercadopago.sdk.android.coremethods.domain.model.Issuer
import com.mercadopago.sdk.android.coremethods.domain.model.LengthModel
import com.mercadopago.sdk.android.coremethods.domain.model.PaymentMethod
import com.mercadopago.sdk.android.coremethods.domain.model.SecurityCodeModel
import com.mercadopago.sdk.core.coremethods.domain.model.CardInfo
import com.mercadopago.sdk.core.coremethods.domain.model.CardLength
import com.mercadopago.sdk.core.coremethods.domain.model.PaymentMethodIssuer
import com.mercadopago.sdk.core.coremethods.domain.model.SecurityCode
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import com.mercadopago.sdk.core.coremethods.domain.model.PaymentMethod as CorePaymentMethod

internal class CorePaymentMethodMapperTest {
    private val corePaymentMethod =
        CorePaymentMethod(
            id = "master",
            paymentTypeId = "credit_card",
            status = "active",
            processingMode = "aggregator",
            merchantAccountId = "",
            siteId = "MLB",
            thumbnail = "https://example.com/master.gif",
            card =
                CardInfo(
                    bin = 50314332,
                    length = CardLength(min = 16, max = 16),
                    validation = "standard",
                    securityCode = SecurityCode(mode = "mandatory", location = "back", length = 3),
                ),
            issuer = PaymentMethodIssuer(id = 24L),
            additionalInfoNeeded = listOf("cardholder_name", "issuer_id"),
        )

    @Test
    fun `given a core payment method when it is mapped then the fields the SDK reads match the legacy model`() {
        assertEquals(
            PaymentMethod(
                issuer = Issuer(id = "24"),
                merchantAccountId = "",
                id = "master",
                paymentTypeId = "credit_card",
                card =
                    CardModel(
                        bin = 50314332,
                        length = LengthModel(min = 16, max = 16),
                        validation = "standard",
                        securityCode = SecurityCodeModel(mode = "mandatory", location = "back", length = 3),
                    ),
                thumbnail = "https://example.com/master.gif",
                siteId = "MLB",
                processingMode = "aggregator",
                additionalInfoNeeded = listOf("cardholder_name", "issuer_id"),
                status = "active",
            ),
            corePaymentMethod.toModel(),
        )
    }

    @Test
    fun `given an issuer id larger than an int when it is mapped then the id keeps every digit`() {
        val paymentMethod = corePaymentMethod.copy(issuer = PaymentMethodIssuer(id = 3_000_000_000L)).toModel()

        assertEquals("3000000000", paymentMethod.issuer?.id)
    }

    @Test
    fun `given the core has no issuer id or no card when it is mapped then issuer and card are null`() {
        val paymentMethod = corePaymentMethod.copy(issuer = PaymentMethodIssuer(id = null), card = null).toModel()

        assertNull(paymentMethod.issuer)
        assertNull(paymentMethod.card)
    }

    @Test
    fun `given the fields the core does not bring when it is mapped then they are null`() {
        val paymentMethod = corePaymentMethod.toModel()

        assertNull(paymentMethod.financialInstitution)
        assertNull(paymentMethod.payerCost)
        assertNull(paymentMethod.totalFinancialCost)
        assertNull(paymentMethod.minAccreditationDays)
        assertNull(paymentMethod.maxAccreditationDays)
        assertNull(paymentMethod.accreditationTime)
        assertNull(paymentMethod.bins)
        assertNull(paymentMethod.marketplace)
        assertNull(paymentMethod.deferredCapture)
        assertNull(paymentMethod.agreements)
        assertNull(paymentMethod.labels)
    }
}
