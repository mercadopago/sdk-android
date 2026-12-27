package com.mercadopago.sdk.android.googlepay.data.datasource.google.mapper

internal fun aPaymentDataJson(
    payload: String = "{\\\"signature\\\":\\\"sig\\\",\\\"protocolVersion\\\":\\\"ECv2\\\"}",
    network: String? = "VISA",
    fundingSource: String? = "CREDIT",
    description: String? = "Visa •••• 1111",
): String {
    val info = listOfNotNull(
        network?.let { "\"cardNetwork\":\"$it\"" },
        "\"cardDetails\":\"1111\"",
        fundingSource?.let { "\"cardFundingSource\":\"$it\"" },
    ).joinToString(",")
    val descriptionField = description?.let { "\"description\":\"$it\"," }.orEmpty()
    return """{"apiVersion":2,"apiVersionMinor":0,"paymentMethodData":{"type":"CARD",$descriptionField""" +
        """"info":{$info},"tokenizationData":{"type":"PAYMENT_GATEWAY","token":"$payload"}}}"""
}
