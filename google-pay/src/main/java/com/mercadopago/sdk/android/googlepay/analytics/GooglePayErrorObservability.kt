package com.mercadopago.sdk.android.googlepay.analytics

import com.mercadopago.sdk.android.analytics.observability.domain.classifier.NativeErrorEvidenceCode
import com.mercadopago.sdk.android.analytics.observability.domain.classifier.NativeErrorInput
import com.mercadopago.sdk.android.analytics.observability.domain.classifier.NativeErrorResponseState
import com.mercadopago.sdk.android.analytics.observability.domain.classifier.NativeErrorType
import com.mercadopago.sdk.android.analytics.observability.domain.models.NativeErrorOperation
import com.mercadopago.sdk.android.googlepay.domain.model.MPGooglePayErrorCode

internal class GooglePayErrorObservability {
    fun operation(
        code: MPGooglePayErrorCode,
    ): NativeErrorOperation =
        when (code) {
            MPGooglePayErrorCode.SDK_NOT_INITIALIZED,
            MPGooglePayErrorCode.INVALID_CONFIGURATION,
            MPGooglePayErrorCode.GOOGLE_PLAY_SERVICES_UNAVAILABLE,
            MPGooglePayErrorCode.WALLET_NOT_ENABLED,
            MPGooglePayErrorCode.NO_SUPPORTED_NETWORKS,
            MPGooglePayErrorCode.NO_ELIGIBLE_PAYMENT_METHOD,
            MPGooglePayErrorCode.WALLETS_FETCH_FAILED,
            MPGooglePayErrorCode.IS_READY_TO_PAY_FAILED,
            -> NativeErrorOperation.GOOGLE_PAY_AVAILABILITY
            MPGooglePayErrorCode.GOOGLE_PAY_DEVELOPER_ERROR,
            MPGooglePayErrorCode.GOOGLE_PAY_INTERNAL_ERROR,
            MPGooglePayErrorCode.GOOGLE_PAY_ERROR,
            MPGooglePayErrorCode.UNSUPPORTED_CARD_NETWORK,
            -> NativeErrorOperation.GOOGLE_PAY_SHEET
            MPGooglePayErrorCode.TOKENIZATION_FAILED,
            MPGooglePayErrorCode.NETWORK_ERROR,
            MPGooglePayErrorCode.FLOW_INTERRUPTED,
            -> NativeErrorOperation.GOOGLE_PAY_TOKENIZATION
        }

    fun input(
        code: MPGooglePayErrorCode,
    ): NativeErrorInput =
        when (code) {
            MPGooglePayErrorCode.SDK_NOT_INITIALIZED,
            MPGooglePayErrorCode.INVALID_CONFIGURATION,
            -> NativeErrorInput.create(NativeErrorType.VALIDATION, NativeErrorEvidenceCode.CONFIGURATION)
            MPGooglePayErrorCode.GOOGLE_PAY_DEVELOPER_ERROR ->
                NativeErrorInput.create(NativeErrorType.VALIDATION, NativeErrorEvidenceCode.INTEGRATION)
            MPGooglePayErrorCode.GOOGLE_PLAY_SERVICES_UNAVAILABLE,
            MPGooglePayErrorCode.WALLET_NOT_ENABLED,
            MPGooglePayErrorCode.NO_SUPPORTED_NETWORKS,
            MPGooglePayErrorCode.NO_ELIGIBLE_PAYMENT_METHOD,
            -> NativeErrorInput.create(NativeErrorType.VALIDATION)
            MPGooglePayErrorCode.WALLETS_FETCH_FAILED,
            MPGooglePayErrorCode.TOKENIZATION_FAILED,
            -> NativeErrorInput.create(NativeErrorType.REQUEST)
            MPGooglePayErrorCode.IS_READY_TO_PAY_FAILED,
            MPGooglePayErrorCode.GOOGLE_PAY_INTERNAL_ERROR,
            MPGooglePayErrorCode.GOOGLE_PAY_ERROR,
            -> NativeErrorInput.create(NativeErrorType.SERVICE)
            MPGooglePayErrorCode.UNSUPPORTED_CARD_NETWORK ->
                NativeErrorInput.create(
                    type = NativeErrorType.SERVICE,
                    responseState = NativeErrorResponseState.DECODE_FAILURE,
                )
            MPGooglePayErrorCode.NETWORK_ERROR ->
                NativeErrorInput.create(NativeErrorType.REQUEST, NativeErrorEvidenceCode.OFFLINE)
            MPGooglePayErrorCode.FLOW_INTERRUPTED -> NativeErrorInput.create(NativeErrorType.UNKNOWN)
        }
}
