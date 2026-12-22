package com.mercadopago.sdk.android.googlepay.domain.usecase

import com.mercadopago.sdk.android.googlepay.domain.model.GooglePayEnvironment
import com.mercadopago.sdk.android.googlepay.domain.model.GooglePayPaymentData
import com.mercadopago.sdk.android.googlepay.domain.model.GooglePayTokenizeParams
import com.mercadopago.sdk.android.googlepay.domain.model.GooglePayTokenizeResult
import com.mercadopago.sdk.android.googlepay.domain.model.MPGooglePayError
import com.mercadopago.sdk.android.googlepay.domain.model.MPGooglePayResult
import com.mercadopago.sdk.android.googlepay.domain.model.MPGooglePayTestStatus
import com.mercadopago.sdk.android.googlepay.domain.model.MPGooglePayToken
import com.mercadopago.sdk.android.googlepay.domain.repository.GooglePayTokenizeRepository

internal class TokenizeGooglePayUseCase(
    private val repository: GooglePayTokenizeRepository,
) {
    suspend operator fun invoke(
        paymentData: GooglePayPaymentData,
        environment: GooglePayEnvironment,
        siteId: String,
        publicKey: String,
        testStatus: MPGooglePayTestStatus?,
    ): MPGooglePayResult<MPGooglePayToken> {
        val params = GooglePayTokenizeParams(
            payload = paymentData.payload,
            siteId = siteId,
            publicKey = publicKey,
            testStatus = testStatus?.takeIf { environment == GooglePayEnvironment.TEST },
        )
        return when (val result = repository.tokenize(params)) {
            is GooglePayTokenizeResult.Tokenized -> MPGooglePayResult.Success(
                MPGooglePayToken(
                    tokenId = result.tokenId,
                    bin = result.bin,
                    paymentMethodId = paymentData.network.paymentMethodId,
                    cardType = paymentData.cardType,
                    cardDescription = paymentData.cardDescription,
                ),
            )
            is GooglePayTokenizeResult.Failed -> MPGooglePayResult.Error(
                MPGooglePayError(code = result.code, message = TOKENIZE_FAILED_MESSAGE),
            )
        }
    }

    private companion object {
        const val TOKENIZE_FAILED_MESSAGE = "Google Pay tokenize failed"
    }
}
