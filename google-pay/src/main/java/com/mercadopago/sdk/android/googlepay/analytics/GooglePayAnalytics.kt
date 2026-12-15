package com.mercadopago.sdk.android.googlepay.analytics

import com.google.gson.annotations.SerializedName
import com.mercadopago.sdk.android.analytics.domain.models.EventData
import com.mercadopago.sdk.android.analytics.domain.models.Metric
import com.mercadopago.sdk.android.analytics.domain.models.TrackType
import com.mercadopago.sdk.android.googlepay.domain.model.GooglePayCardNetwork
import com.mercadopago.sdk.android.googlepay.domain.model.GooglePayEnvironment
import com.mercadopago.sdk.android.googlepay.domain.model.GooglePayPurchase
import com.mercadopago.sdk.android.googlepay.domain.model.GooglePayRequest
import com.mercadopago.sdk.android.initializer.analytics.SDK_NATIVE_PATH
import java.math.BigDecimal
import java.util.Locale

private const val GOOGLE_PAY_PATH = "/google_pay"
private const val INITIALIZATION_PATH = "/initialization"
private const val AVAILABILITY_PATH = "/availability"
private const val OPEN_PAYMENT_SHEET_PATH = "/open_payment_sheet"
private const val EXIT_PATH = "/exit"
private const val CORE_METHODS_TOKENIZATION_PATH = "/core_methods/tokenization"
private const val TOKEN_MODE = "token"
private const val GOOGLE_PAY_WALLET = "googlepay"

internal fun metricGooglePayInitialize(
    request: GooglePayRequest,
    environment: GooglePayEnvironment,
    developerMode: Boolean,
) = googlePayMetric(
    path = INITIALIZATION_PATH,
    type = TrackType.VIEW,
    data = GooglePayInitializeData(
        integrationMode = TOKEN_MODE,
        environment = environment.trackValue(),
        hasMerchantId = !request.merchant?.id.isNullOrBlank(),
        hasMerchantName = !request.merchant?.name.isNullOrBlank(),
        hasTestStatus = !request.testStatus.isNullOrBlank(),
        developerMode = developerMode,
    ),
)

internal fun metricGooglePayAvailability(
    environment: GooglePayEnvironment,
    networks: Set<GooglePayCardNetwork>,
    purchase: GooglePayPurchase,
) = googlePayMetric(
    path = AVAILABILITY_PATH,
    type = TrackType.SHOW,
    data = GooglePayAvailabilityData(
        integrationMode = TOKEN_MODE,
        environment = environment.trackValue(),
        supportedNetworks = networks.map { it.paymentMethodId },
        transactionAmount = purchase.totalPrice.toBigDecimal(),
        currencyCode = purchase.currencyCode,
        countryCode = purchase.countryCode,
    ),
)

internal fun metricGooglePayButtonTap() = googlePayMetric(path = OPEN_PAYMENT_SHEET_PATH)

internal fun metricGooglePayExit() = googlePayMetric(path = EXIT_PATH)

internal fun metricGooglePayTokenization() =
    Metric(
        type = TrackType.EVENT,
        path = "$SDK_NATIVE_PATH$CORE_METHODS_TOKENIZATION_PATH",
        data = GooglePayTokenizationData(identityType = null, isSavedCard = false, typeWallet = GOOGLE_PAY_WALLET),
    )

private fun googlePayMetric(
    path: String,
    type: TrackType = TrackType.EVENT,
    data: EventData? = null,
) = Metric(type = type, path = "$SDK_NATIVE_PATH$GOOGLE_PAY_PATH$path", data = data)

private fun GooglePayEnvironment.trackValue(): String = name.lowercase(Locale.ROOT)

internal data class GooglePayInitializeData(
    @SerializedName("integration_mode")
    val integrationMode: String,
    @SerializedName("environment")
    val environment: String,
    @SerializedName("has_merchant_id")
    val hasMerchantId: Boolean,
    @SerializedName("has_merchant_name")
    val hasMerchantName: Boolean,
    @SerializedName("has_test_status")
    val hasTestStatus: Boolean,
    @SerializedName("developer_mode")
    val developerMode: Boolean,
) : EventData

internal data class GooglePayAvailabilityData(
    @SerializedName("integration_mode")
    val integrationMode: String,
    @SerializedName("environment")
    val environment: String,
    @SerializedName("supported_networks")
    val supportedNetworks: List<String>,
    @SerializedName("transaction_amount")
    val transactionAmount: BigDecimal,
    @SerializedName("currency_code")
    val currencyCode: String,
    @SerializedName("country_code")
    val countryCode: String,
) : EventData

internal data class GooglePayTokenizationData(
    @SerializedName("identity_document_type")
    val identityType: String?,
    @SerializedName("is_saved_card")
    val isSavedCard: Boolean,
    @SerializedName("type_wallet")
    val typeWallet: String,
) : EventData
