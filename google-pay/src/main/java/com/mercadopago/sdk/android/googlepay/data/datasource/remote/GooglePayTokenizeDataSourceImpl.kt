package com.mercadopago.sdk.android.googlepay.data.datasource.remote

import com.mercadolibre.android.device.sdk.DeviceSDK
import com.mercadolibre.android.device.sdk.domain.Device
import com.mercadopago.sdk.android.core.utils.safeApiCall
import com.mercadopago.sdk.android.googlepay.data.remote.extensions.tokenizeHeaders
import com.mercadopago.sdk.android.googlepay.data.remote.request.GooglePayTokenizePaymentMethodRequest
import com.mercadopago.sdk.android.googlepay.data.remote.request.GooglePayTokenizeRequest
import com.mercadopago.sdk.android.googlepay.data.remote.service.GooglePayTokenizeService
import com.mercadopago.sdk.android.googlepay.domain.model.GooglePayTokenizeParams
import okhttp3.ResponseBody
import retrofit2.Response
import java.util.UUID

private const val GOOGLE_PAY_PAYMENT_METHOD_TYPE = "googlepay"

internal class GooglePayTokenizeDataSourceImpl(
    private val service: GooglePayTokenizeService,
    private val device: () -> Device? = { DeviceSDK.getInstance()?.info },
    private val newId: () -> String = { UUID.randomUUID().toString() },
) : GooglePayTokenizeDataSource {
    override suspend fun tokenize(
        params: GooglePayTokenizeParams,
    ): Response<ResponseBody> {
        val body = GooglePayTokenizeRequest(
            paymentMethod = GooglePayTokenizePaymentMethodRequest(
                type = GOOGLE_PAY_PAYMENT_METHOD_TYPE,
                paymentData = params.payload,
            ),
            transactionIdentifier = newId(),
            device = device(),
        )
        val headers = params.tokenizeHeaders(requestId = newId())
        return safeApiCall {
            service.tokenize(
                body = body,
                headers = headers,
                publicKey = params.publicKey,
            )
        }
    }
}
