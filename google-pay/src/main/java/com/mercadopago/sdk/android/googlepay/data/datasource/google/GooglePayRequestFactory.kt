package com.mercadopago.sdk.android.googlepay.data.datasource.google

import com.google.gson.JsonArray
import com.google.gson.JsonObject
import com.mercadopago.sdk.android.googlepay.domain.model.GooglePayCardNetwork
import com.mercadopago.sdk.android.googlepay.domain.model.GooglePayPurchase

private const val API_VERSION = 2
private const val API_VERSION_MINOR = 0
private const val CARD = "CARD"
private const val CRYPTOGRAM_3DS = "CRYPTOGRAM_3DS"
private const val PAYMENT_GATEWAY = "PAYMENT_GATEWAY"
private const val GATEWAY = "mercadopago"
private const val TOTAL_PRICE_FINAL = "FINAL"

internal class GooglePayRequestFactory {
    fun isReadyToPayRequest(
        networks: Set<GooglePayCardNetwork>,
    ): String =
        baseRequest()
            .apply { add("allowedPaymentMethods", JsonArray().apply { add(cardPaymentMethod(networks)) }) }
            .toString()

    fun allowedPaymentMethods(
        networks: Set<GooglePayCardNetwork>,
    ): String = JsonArray().apply { add(cardPaymentMethod(networks)) }.toString()

    fun paymentDataRequest(
        networks: Set<GooglePayCardNetwork>,
        purchase: GooglePayPurchase,
        publicKey: String,
    ): String =
        baseRequest().apply {
            val paymentMethod = cardPaymentMethod(networks).apply {
                add("tokenizationSpecification", tokenizationSpecification(publicKey))
            }
            add("allowedPaymentMethods", JsonArray().apply { add(paymentMethod) })
            merchantInfo(purchase)?.let { add("merchantInfo", it) }
            add("transactionInfo", transactionInfo(purchase))
        }.toString()

    private fun baseRequest() =
        JsonObject().apply {
            addProperty("apiVersion", API_VERSION)
            addProperty("apiVersionMinor", API_VERSION_MINOR)
        }

    private fun cardPaymentMethod(
        networks: Set<GooglePayCardNetwork>,
    ) = JsonObject().apply {
        addProperty("type", CARD)
        add(
            "parameters",
            JsonObject().apply {
                add("allowedAuthMethods", JsonArray().apply { add(CRYPTOGRAM_3DS) })
                add("allowedCardNetworks", JsonArray().apply { networks.sorted().forEach { add(it.googleNetwork) } })
                addProperty("allowCreditCards", true)
                addProperty("allowPrepaidCards", true)
            },
        )
    }

    private fun tokenizationSpecification(
        publicKey: String,
    ) = JsonObject().apply {
        addProperty("type", PAYMENT_GATEWAY)
        add(
            "parameters",
            JsonObject().apply {
                addProperty("gateway", GATEWAY)
                addProperty("gatewayMerchantId", publicKey)
            },
        )
    }

    private fun merchantInfo(
        purchase: GooglePayPurchase,
    ): JsonObject? =
        if (purchase.merchantId == null && purchase.merchantName == null) {
            null
        } else {
            JsonObject().apply {
                purchase.merchantId?.let { addProperty("merchantId", it) }
                purchase.merchantName?.let { addProperty("merchantName", it) }
            }
        }

    private fun transactionInfo(
        purchase: GooglePayPurchase,
    ) = JsonObject().apply {
        addProperty("totalPriceStatus", TOTAL_PRICE_FINAL)
        addProperty("totalPrice", purchase.totalPrice)
        addProperty("currencyCode", purchase.currencyCode)
        addProperty("countryCode", purchase.countryCode)
    }
}
