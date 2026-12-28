package com.mercadopago.sdk.android.analytics.observability.domain.models

import org.junit.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

internal class NativeErrorTest {
    @Test
    fun `catalog derives category criticality module and service target`() {
        assertEquals("input_validation", NativeErrorCode.INPUT_VALIDATION_FAILED.category)
        assertFalse(NativeErrorCode.INPUT_VALIDATION_FAILED.critical)
        assertEquals("service", NativeErrorCode.REQUEST_TIMEOUT.category)
        assertTrue(NativeErrorCode.REQUEST_TIMEOUT.critical)
        assertEquals(NativeErrorModule.CORE_METHODS, NativeErrorOperation.ISSUERS.module)
        assertEquals("issuers", NativeErrorOperation.ISSUERS.serviceTarget)
        assertNull(NativeErrorOperation.CARD_TOKENIZATION.serviceTarget)
        assertEquals(NativeErrorModule.CHECKOUT, NativeErrorOperation.ORDER_SUBMISSION.module)
        assertEquals("orders", NativeErrorOperation.ORDER_SUBMISSION.serviceTarget)
    }

    @Test
    fun `catalog has the google pay module and operations`() {
        assertEquals("google_pay", NativeErrorModule.GOOGLE_PAY.value)
        assertEquals("google_pay_availability", NativeErrorOperation.GOOGLE_PAY_AVAILABILITY.value)
        assertEquals("google_pay_sheet", NativeErrorOperation.GOOGLE_PAY_SHEET.value)
        assertEquals("google_pay_tokenization", NativeErrorOperation.GOOGLE_PAY_TOKENIZATION.value)
        listOf(
            NativeErrorOperation.GOOGLE_PAY_AVAILABILITY,
            NativeErrorOperation.GOOGLE_PAY_SHEET,
            NativeErrorOperation.GOOGLE_PAY_TOKENIZATION,
        ).forEach { assertEquals(NativeErrorModule.GOOGLE_PAY, it.module) }
        assertNull(NativeErrorOperation.GOOGLE_PAY_SHEET.serviceTarget)
        assertEquals("googlepay_tokenize", NativeErrorOperation.GOOGLE_PAY_TOKENIZATION.serviceTarget)
    }

    @Test
    fun `unknown delivery mode fails closed to melidata only`() {
        assertEquals(
            NativeErrorDeliveryMode.MELIDATA_ONLY,
            NativeErrorDeliveryMode.from("unexpected")
        )
    }

    @Test
    fun `delivery policy defaults both modules to dual write`() {
        val policy = NativeErrorDeliveryPolicy()

        assertEquals(
            NativeErrorDeliveryMode.DUAL_WRITE,
            policy.modeFor(NativeErrorModule.CORE_METHODS),
        )
        assertEquals(
            NativeErrorDeliveryMode.DUAL_WRITE,
            policy.modeFor(NativeErrorModule.CHECKOUT),
        )
    }

    @Test
    fun `delivery policy sends google pay only to observability`() {
        assertEquals(
            NativeErrorDeliveryMode.OBSERVABILITY_ONLY,
            NativeErrorDeliveryPolicy().modeFor(NativeErrorModule.GOOGLE_PAY),
        )
    }
}
