package com.mercadopago.sdk.android.googlepay.data.datasource.google

import com.google.gson.Gson
import com.mercadopago.sdk.android.googlepay.data.datasource.google.request.GooglePayCardParameters
import com.mercadopago.sdk.android.googlepay.data.datasource.google.request.GooglePayGatewayParameters
import com.mercadopago.sdk.android.googlepay.data.datasource.google.request.GooglePayIsReadyToPayRequest
import com.mercadopago.sdk.android.googlepay.data.datasource.google.request.GooglePayMerchantInfo
import com.mercadopago.sdk.android.googlepay.data.datasource.google.request.GooglePayPaymentDataRequest
import com.mercadopago.sdk.android.googlepay.data.datasource.google.request.GooglePayPaymentMethod
import com.mercadopago.sdk.android.googlepay.data.datasource.google.request.GooglePayTokenizationSpecification
import com.mercadopago.sdk.android.googlepay.data.datasource.google.request.GooglePayTransactionInfo
import com.mercadopago.sdk.android.googlepay.domain.model.GooglePayCardNetwork
import com.mercadopago.sdk.android.googlepay.domain.model.GooglePayPurchase

private const val API_VERSION = 2
private const val API_VERSION_MINOR = 0
private const val CARD = "CARD"
private const val CRYPTOGRAM_3DS = "CRYPTOGRAM_3DS"
private const val PAYMENT_GATEWAY = "PAYMENT_GATEWAY"
private const val GATEWAY = "mercadopago"
private const val TOTAL_PRICE_FINAL = "FINAL"

internal class GooglePayRequestFactory(
    private val gson: Gson = Gson(),
) {
    fun isReadyToPayRequest(
        networks: Set<GooglePayCardNetwork>,
    ): String =
        gson.toJson(
            GooglePayIsReadyToPayRequest(
                apiVersion = API_VERSION,
                apiVersionMinor = API_VERSION_MINOR,
                allowedPaymentMethods = listOf(cardPaymentMethod(networks, tokenization = null)),
            ),
        )

    fun allowedPaymentMethods(
        networks: Set<GooglePayCardNetwork>,
    ): String = gson.toJson(listOf(cardPaymentMethod(networks, tokenization = null)))

    fun paymentDataRequest(
        networks: Set<GooglePayCardNetwork>,
        purchase: GooglePayPurchase,
        publicKey: String,
    ): String =
        gson.toJson(
            GooglePayPaymentDataRequest(
                apiVersion = API_VERSION,
                apiVersionMinor = API_VERSION_MINOR,
                allowedPaymentMethods = listOf(cardPaymentMethod(networks, tokenization(publicKey))),
                merchantInfo = purchase.merchantInfo(),
                transactionInfo = GooglePayTransactionInfo(
                    totalPriceStatus = TOTAL_PRICE_FINAL,
                    totalPrice = purchase.totalPrice,
                    currencyCode = purchase.currencyCode,
                    countryCode = purchase.countryCode,
                ),
            ),
        )

    private fun cardPaymentMethod(
        networks: Set<GooglePayCardNetwork>,
        tokenization: GooglePayTokenizationSpecification?,
    ) = GooglePayPaymentMethod(
        type = CARD,
        parameters = GooglePayCardParameters(
            allowedAuthMethods = listOf(CRYPTOGRAM_3DS),
            allowedCardNetworks = networks.sorted().map { it.googleNetwork },
            allowCreditCards = true,
            allowPrepaidCards = true,
        ),
        tokenizationSpecification = tokenization,
    )

    private fun tokenization(
        publicKey: String,
    ) = GooglePayTokenizationSpecification(
        type = PAYMENT_GATEWAY,
        parameters = GooglePayGatewayParameters(gateway = GATEWAY, gatewayMerchantId = publicKey),
    )

    private fun GooglePayPurchase.merchantInfo(): GooglePayMerchantInfo? =
        if (merchantId == null && merchantName == null) {
            null
        } else {
            GooglePayMerchantInfo(merchantId = merchantId, merchantName = merchantName)
        }
}
