package com.mercadopago.sdk.android.googlepay.data.remote.service

import com.mercadopago.sdk.android.googlepay.data.remote.request.GooglePayTokenizeRequest
import com.mercadopago.sdk.android.googlepay.data.remote.utils.PRODUCT_ID
import okhttp3.ResponseBody
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.HeaderMap
import retrofit2.http.Headers
import retrofit2.http.POST
import retrofit2.http.Query

private const val PCI_API = "platforms/pci"
private const val GOOGLE_PAY = "googlepay"
private const val VERSION = "v1"

internal interface GooglePayTokenizeService {
    @Headers("X-Product-Id: $PRODUCT_ID")
    @POST("$PCI_API/$GOOGLE_PAY/$VERSION/tokenize")
    suspend fun tokenize(
        @Body body: GooglePayTokenizeRequest,
        @HeaderMap headers: Map<String, String>,
        @Query("public_key") publicKey: String,
    ): Response<ResponseBody>
}
