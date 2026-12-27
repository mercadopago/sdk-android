package com.mercadopago.sdk.android.googlepay.analytics

import com.mercadopago.sdk.android.analytics.observability.domain.classifier.NativeErrorFactory
import com.mercadopago.sdk.android.analytics.observability.domain.models.NativeErrorCode
import com.mercadopago.sdk.android.analytics.observability.domain.models.NativeErrorOperation
import com.mercadopago.sdk.android.googlepay.domain.model.MPGooglePayErrorCode
import org.junit.Assert.assertEquals
import org.junit.Test

internal class GooglePayErrorObservabilityTest {
    private val observability = GooglePayErrorObservability()

    private fun assertClassified(
        operation: NativeErrorOperation,
        expected: NativeErrorCode,
        vararg codes: MPGooglePayErrorCode,
    ) {
        codes.forEach { code ->
            assertEquals(operation, observability.operation(code))
            assertEquals(expected, NativeErrorFactory().from(operation, observability.input(code)).code)
        }
    }

    @Test
    fun `when the error happens before the button Then it is an availability error`() {
        val availability = NativeErrorOperation.GOOGLE_PAY_AVAILABILITY
        assertClassified(
            availability,
            NativeErrorCode.SDK_CONFIGURATION_INVALID,
            MPGooglePayErrorCode.SDK_NOT_INITIALIZED,
            MPGooglePayErrorCode.INVALID_CONFIGURATION,
        )
        assertClassified(
            availability,
            NativeErrorCode.INPUT_VALIDATION_FAILED,
            MPGooglePayErrorCode.GOOGLE_PLAY_SERVICES_UNAVAILABLE,
            MPGooglePayErrorCode.WALLET_NOT_ENABLED,
            MPGooglePayErrorCode.NO_SUPPORTED_NETWORKS,
            MPGooglePayErrorCode.NO_ELIGIBLE_PAYMENT_METHOD,
        )
        assertClassified(
            availability,
            NativeErrorCode.UPSTREAM_REJECTED,
            MPGooglePayErrorCode.WALLETS_FETCH_FAILED,
            MPGooglePayErrorCode.IS_READY_TO_PAY_FAILED,
        )
    }

    @Test
    fun `when the google sheet fails Then it is a sheet error`() {
        val sheet = NativeErrorOperation.GOOGLE_PAY_SHEET
        assertClassified(
            sheet,
            NativeErrorCode.SDK_CONFIGURATION_INVALID,
            MPGooglePayErrorCode.GOOGLE_PAY_DEVELOPER_ERROR,
        )
        assertClassified(
            sheet,
            NativeErrorCode.UPSTREAM_REJECTED,
            MPGooglePayErrorCode.GOOGLE_PAY_INTERNAL_ERROR,
            MPGooglePayErrorCode.GOOGLE_PAY_ERROR,
        )
        assertClassified(
            sheet,
            NativeErrorCode.RESPONSE_CONTRACT_INVALID,
            MPGooglePayErrorCode.UNSUPPORTED_CARD_NETWORK,
        )
    }

    @Test
    fun `when the tokenize fails Then it is a tokenization error`() {
        val tokenization = NativeErrorOperation.GOOGLE_PAY_TOKENIZATION
        assertClassified(
            tokenization,
            NativeErrorCode.UPSTREAM_REJECTED,
            MPGooglePayErrorCode.TOKENIZATION_FAILED,
        )
        assertClassified(
            tokenization,
            NativeErrorCode.CONNECTION_UNAVAILABLE,
            MPGooglePayErrorCode.NETWORK_ERROR,
        )
        assertClassified(
            tokenization,
            NativeErrorCode.OPERATION_FAILED,
            MPGooglePayErrorCode.FLOW_INTERRUPTED,
        )
    }
}
