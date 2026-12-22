package com.mercadopago.sdk.android.googlepay

import com.mercadopago.sdk.android.googlepay.analytics.GooglePayTracker
import com.mercadopago.sdk.android.googlepay.data.datasource.google.mapper.GooglePayPaymentDataParseResult
import com.mercadopago.sdk.android.googlepay.data.datasource.google.mapper.GooglePayPaymentDataParser
import com.mercadopago.sdk.android.googlepay.di.GooglePayModulesProvider
import com.mercadopago.sdk.android.googlepay.domain.model.GooglePayAvailability
import com.mercadopago.sdk.android.googlepay.domain.model.GooglePayEnvironment
import com.mercadopago.sdk.android.googlepay.domain.model.GooglePayPurchaseResult
import com.mercadopago.sdk.android.googlepay.domain.model.GooglePayRequest
import com.mercadopago.sdk.android.googlepay.domain.model.GooglePaySdkConfiguration
import com.mercadopago.sdk.android.googlepay.domain.model.GooglePaySession
import com.mercadopago.sdk.android.googlepay.domain.model.GooglePaySheetResult
import com.mercadopago.sdk.android.googlepay.domain.model.MPGooglePayError
import com.mercadopago.sdk.android.googlepay.domain.model.MPGooglePayErrorCode
import com.mercadopago.sdk.android.googlepay.domain.model.MPGooglePayResult
import com.mercadopago.sdk.android.googlepay.domain.model.MPGooglePayType
import com.mercadopago.sdk.android.googlepay.domain.usecase.BuildGooglePayPurchaseUseCase
import com.mercadopago.sdk.android.googlepay.domain.usecase.GetGooglePayAvailabilityUseCase
import com.mercadopago.sdk.android.googlepay.domain.usecase.TokenizeGooglePayUseCase
import com.mercadopago.sdk.android.initializer.MercadoPagoSDK
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

internal class MPGooglePay(
    private val sdkConfiguration: () -> GooglePaySdkConfiguration?,
    private val getAvailability: () -> GetGooglePayAvailabilityUseCase,
    private val tokenize: () -> TokenizeGooglePayUseCase,
    private val tracker: () -> GooglePayTracker,
    private val buildPurchase: BuildGooglePayPurchaseUseCase = BuildGooglePayPurchaseUseCase(),
    private val parser: GooglePayPaymentDataParser = GooglePayPaymentDataParser(),
    private val scope: CoroutineScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate),
) {
    private var availabilityJob: Job? = null
    private var pendingPrepare: (() -> Unit)? = null
    private var prepareCount = 0
    private var tokenizing = false

    private val mutableReadySession = MutableStateFlow<GooglePaySession?>(null)

    val readySession: StateFlow<GooglePaySession?> = mutableReadySession.asStateFlow()

    var session: GooglePaySession? = null
        private set(value) {
            field = value
            if (value == null) mutableReadySession.value = null
        }

    var payment: GooglePaySession? = null
        private set

    fun prepare(
        request: GooglePayRequest,
        callback: (MPGooglePayResult<*>) -> Unit,
    ) {
        if (payment != null) {
            pendingPrepare = { start(request, callback) }
        } else {
            start(request, callback)
        }
    }

    fun startPayment(): GooglePaySession? {
        if (payment != null) return null
        val current = session?.takeIf { it.networks.isNotEmpty() }
        if (current != null) payment = current
        return current
    }

    fun onSheetResult(
        result: GooglePaySheetResult,
    ) {
        val current = payment?.takeIf { !tokenizing } ?: return
        when (result) {
            is GooglePaySheetResult.Paid -> current.onPaymentData(result.paymentDataJson)
            GooglePaySheetResult.Cancelled -> current.finish(MPGooglePayResult.Cancelled)
            is GooglePaySheetResult.Failed -> current.finish(error(result.code, SHEET_MESSAGE))
        }
    }

    private fun start(
        request: GooglePayRequest,
        callback: (MPGooglePayResult<*>) -> Unit,
    ) {
        prepareCount++
        availabilityJob?.cancel()
        session = null
        val configuration = sdkConfiguration()
        if (configuration == null) {
            callback(error(MPGooglePayErrorCode.SDK_NOT_INITIALIZED, SDK_MESSAGE))
            return
        }
        val environment = GooglePayEnvironment.fromPublicKey(configuration.publicKey)
        tracker().trackInitialize(request, environment)
        val transaction = when (val type = request.type) {
            is MPGooglePayType.Token -> type.transaction
        }
        when (
            val result = buildPurchase(
                transaction = transaction,
                country = configuration.countryCode,
                merchant = request.merchant,
                environment = environment,
            )
        ) {
            is GooglePayPurchaseResult.Invalid -> callback.deliver(MPGooglePayResult.Error(result.error))
            is GooglePayPurchaseResult.Valid -> checkAvailability(
                GooglePaySession(request, configuration.publicKey, environment, result.purchase, callback),
            )
        }
    }

    private fun checkAvailability(
        current: GooglePaySession,
    ) {
        session = current
        availabilityJob = scope.launch {
            val availability = getAvailability()(current.environment)
            if (session !== current) return@launch
            when (availability) {
                is GooglePayAvailability.Available -> {
                    current.networks = availability.networks
                    mutableReadySession.value = current
                    tracker().trackAvailability(current.environment, availability.networks, current.purchase)
                    current.callback(MPGooglePayResult.Ready)
                }
                is GooglePayAvailability.Unavailable -> {
                    session = null
                    current.callback.deliver(error(availability.code, UNAVAILABLE_MESSAGE))
                }
            }
        }
    }

    private fun GooglePaySession.onPaymentData(
        paymentDataJson: String,
    ) {
        when (val parsed = parser.parse(paymentDataJson)) {
            GooglePayPaymentDataParseResult.Malformed ->
                finish(error(MPGooglePayErrorCode.GOOGLE_PAY_ERROR, DATA_MESSAGE))
            GooglePayPaymentDataParseResult.UnsupportedNetwork ->
                finish(error(MPGooglePayErrorCode.UNSUPPORTED_CARD_NETWORK, NETWORK_MESSAGE))
            is GooglePayPaymentDataParseResult.Parsed -> {
                tokenizing = true
                scope.launch {
                    val result = tokenize()(
                        paymentData = parsed.data,
                        environment = environment,
                        siteId = purchase.siteId,
                        publicKey = publicKey,
                        testStatus = request.testStatus,
                    )
                    finish(result)
                }
            }
        }
    }

    private fun GooglePaySession.finish(
        result: MPGooglePayResult<*>,
    ) {
        payment = null
        tokenizing = false
        if (result is MPGooglePayResult.Success && session === this) session = null
        val next = pendingPrepare
        pendingPrepare = null
        val countBeforeDelivery = prepareCount
        callback.deliver(result)
        if (prepareCount == countBeforeDelivery) next?.invoke()
    }

    private fun ((MPGooglePayResult<*>) -> Unit).deliver(
        result: MPGooglePayResult<*>,
    ) {
        tracker().trackResult(result)
        invoke(result)
    }

    private fun error(
        code: MPGooglePayErrorCode,
        message: String,
    ) = MPGooglePayResult.Error(MPGooglePayError(code, message))

    companion object {
        private const val SDK_MESSAGE = "MercadoPagoSDK.initialize must be called before prepare"
        private const val UNAVAILABLE_MESSAGE = "Google Pay is not available"
        private const val DATA_MESSAGE = "Google Pay returned an invalid payment data"
        private const val NETWORK_MESSAGE = "Card network without Mercado Pago mapping"
        private const val SHEET_MESSAGE = "Google Pay sheet failed"

        internal val koin by lazy { GooglePayModulesProvider().koinApp }

        private val sharedInstance by lazy {
            MPGooglePay(
                sdkConfiguration = ::readSdkConfiguration,
                getAvailability = { koin.get() },
                tokenize = { koin.get() },
                tracker = { koin.get() },
            )
        }

        fun getInstance(): MPGooglePay = sharedInstance

        private fun readSdkConfiguration(): GooglePaySdkConfiguration? {
            val publicKey = MercadoPagoSDK.publicKey
            val countryCode = MercadoPagoSDK.countryCode
            return if (publicKey != null && countryCode != null) {
                GooglePaySdkConfiguration(publicKey, countryCode)
            } else {
                null
            }
        }
    }
}
