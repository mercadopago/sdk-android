package com.mercadopago.sdk.android.googlepay.data.datasource.google.mapper

import com.google.android.gms.common.api.CommonStatusCodes
import com.google.android.gms.common.api.Status
import com.google.android.gms.wallet.PaymentData
import com.google.android.gms.wallet.contract.ApiTaskResult
import com.mercadopago.sdk.android.googlepay.domain.model.GooglePaySheetResult
import com.mercadopago.sdk.android.googlepay.domain.model.MPGooglePayErrorCode
import io.mockk.every
import io.mockk.mockk
import org.junit.Assert.assertEquals
import org.junit.Test

internal class GooglePaySheetResultMapperTest {
    private val paymentData = mockk<PaymentData> { every { toJson() } returns PAYMENT_DATA_JSON }

    private fun result(
        statusCode: Int,
        data: PaymentData? = null,
    ) = ApiTaskResult(data, Status(statusCode)).toSheetResult()

    @Test
    fun `when the sheet succeeds with payment data Then it is paid with the Google JSON`() {
        assertEquals(
            GooglePaySheetResult.Paid(PAYMENT_DATA_JSON),
            result(CommonStatusCodes.SUCCESS, paymentData),
        )
    }

    @Test
    fun `when the sheet succeeds without payment data Then it is a Google Pay error`() {
        assertEquals(
            GooglePaySheetResult.Failed(MPGooglePayErrorCode.GOOGLE_PAY_ERROR),
            result(CommonStatusCodes.SUCCESS),
        )
    }

    @Test
    fun `when the buyer closes the sheet Then it is cancelled`() {
        assertEquals(GooglePaySheetResult.Cancelled, result(CommonStatusCodes.CANCELED))
    }

    @Test
    fun `when Google fails Then the error code follows the Google status`() {
        assertEquals(
            GooglePaySheetResult.Failed(MPGooglePayErrorCode.GOOGLE_PAY_DEVELOPER_ERROR),
            result(CommonStatusCodes.DEVELOPER_ERROR),
        )
        assertEquals(
            GooglePaySheetResult.Failed(MPGooglePayErrorCode.GOOGLE_PAY_INTERNAL_ERROR),
            result(CommonStatusCodes.INTERNAL_ERROR),
        )
        assertEquals(
            GooglePaySheetResult.Failed(MPGooglePayErrorCode.GOOGLE_PAY_ERROR),
            result(CommonStatusCodes.NETWORK_ERROR),
        )
    }

    private companion object {
        const val PAYMENT_DATA_JSON = "{\"apiVersion\":2}"
    }
}
