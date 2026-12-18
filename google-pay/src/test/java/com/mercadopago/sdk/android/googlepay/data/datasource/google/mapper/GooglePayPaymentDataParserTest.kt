package com.mercadopago.sdk.android.googlepay.data.datasource.google.mapper

import com.mercadopago.sdk.android.googlepay.domain.model.GooglePayCardNetwork
import com.mercadopago.sdk.android.googlepay.domain.model.GooglePayPaymentData
import com.mercadopago.sdk.android.googlepay.domain.model.MPGooglePayCardType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

internal class GooglePayPaymentDataParserTest {
    private val parser = GooglePayPaymentDataParser()

    private fun parsed(
        json: String,
    ): GooglePayPaymentData = (parser.parse(json) as GooglePayPaymentDataParseResult.Parsed).data

    @Test
    fun `when the payment data is parsed Then the payload is kept exactly as Google returned it`() {
        val data = parsed(
            aPaymentDataJson(payload = "{\\\"signature\\\":\\\"abc\\\",\\\"protocolVersion\\\":\\\"ECv2\\\"}"),
        )

        assertEquals("""{"signature":"abc","protocolVersion":"ECv2"}""", data.payload)
    }

    @Test
    fun `when the card network is a Google network name Then it is mapped to the Mercado Pago network`() {
        assertEquals(GooglePayCardNetwork.MASTER, parsed(aPaymentDataJson(network = "MASTERCARD")).network)
        assertEquals(GooglePayCardNetwork.VISA, parsed(aPaymentDataJson(network = "VISA")).network)
        assertEquals(GooglePayCardNetwork.AMEX, parsed(aPaymentDataJson(network = "AMEX")).network)
    }

    @Test
    fun `when the funding source is informed Then the card type comes from it`() {
        assertEquals(MPGooglePayCardType.CREDIT_CARD, parsed(aPaymentDataJson(fundingSource = "CREDIT")).cardType)
        assertEquals(MPGooglePayCardType.DEBIT_CARD, parsed(aPaymentDataJson(fundingSource = "DEBIT")).cardType)
        assertEquals(MPGooglePayCardType.PREPAID_CARD, parsed(aPaymentDataJson(fundingSource = "PREPAID")).cardType)
    }

    @Test
    fun `when the funding source is absent or unknown Then the card type is unknown`() {
        assertEquals(MPGooglePayCardType.UNKNOWN, parsed(aPaymentDataJson(fundingSource = null)).cardType)
        assertEquals(MPGooglePayCardType.UNKNOWN, parsed(aPaymentDataJson(fundingSource = "OTHER")).cardType)
    }

    @Test
    fun `when Google informs a description Then it is the card description`() {
        assertEquals("Visa •••• 1111", parsed(aPaymentDataJson(description = "Visa •••• 1111")).cardDescription)
    }

    @Test
    fun `when the description is missing or blank Then it is null`() {
        assertNull(parsed(aPaymentDataJson(description = null)).cardDescription)
        assertNull(parsed(aPaymentDataJson(description = "  ")).cardDescription)
    }

    @Test
    fun `when the network has no Mercado Pago mapping Then it is unsupported`() {
        assertEquals(
            GooglePayPaymentDataParseResult.UnsupportedNetwork,
            parser.parse(aPaymentDataJson(network = "DISCOVER")),
        )
    }

    @Test
    fun `when the network is missing Then it is malformed and not unsupported`() {
        assertEquals(GooglePayPaymentDataParseResult.Malformed, parser.parse(aPaymentDataJson(network = null)))
    }

    @Test
    fun `when the card info is missing Then it is malformed`() {
        assertEquals(
            GooglePayPaymentDataParseResult.Malformed,
            parser.parse("""{"paymentMethodData":{"tokenizationData":{"token":"payload"}}}"""),
        )
    }

    @Test
    fun `when there is no token Then it is malformed`() {
        assertEquals(
            GooglePayPaymentDataParseResult.Malformed,
            parser.parse("""{"paymentMethodData":{"info":{"cardNetwork":"VISA"},"tokenizationData":{}}}"""),
        )
    }

    @Test
    fun `when the token is blank Then it is malformed`() {
        assertEquals(GooglePayPaymentDataParseResult.Malformed, parser.parse(aPaymentDataJson(payload = "")))
    }

    @Test
    fun `when the body is not a payment data object Then it is malformed`() {
        assertEquals(GooglePayPaymentDataParseResult.Malformed, parser.parse("not json"))
        assertEquals(GooglePayPaymentDataParseResult.Malformed, parser.parse("[]"))
        assertEquals(GooglePayPaymentDataParseResult.Malformed, parser.parse("{}"))
        assertEquals(GooglePayPaymentDataParseResult.Malformed, parser.parse(""))
    }
}
