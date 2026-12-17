package com.mercadopago.sdk.android.example.presentation.googlepay

import androidx.activity.compose.BackHandler
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.mercadopago.sdk.android.googlepay.domain.model.MPGooglePayEnvironment
import com.mercadopago.sdk.android.googlepay.domain.model.MPGooglePayErrorType
import com.mercadopago.sdk.android.googlepay.domain.model.MPGooglePayResult
import com.mercadopago.sdk.android.googlepay.domain.model.MPGooglePayToken
import com.mercadopago.sdk.android.googlepay.domain.model.MPGooglePayTransaction
import com.mercadopago.sdk.android.googlepay.domain.model.MPGooglePayType
import com.mercadopago.sdk.android.googlepay.googlePay
import com.mercadopago.sdk.android.initializer.MercadoPagoSDK
import kotlin.math.absoluteValue

/**
 * Demo store checkout with Google Pay, replicating the flow approved for the web: item, summary, payment and the
 * approved receipt as a separate screen.
 */
@Composable
internal fun GooglePayStoreFlowScreen(
    modifier: Modifier = Modifier,
) {
    var step by rememberSaveable { mutableStateOf(GooglePayStoreStep.ITEM) }
    var quantity by rememberSaveable { mutableStateOf(MIN_STORE_QUANTITY) }
    var orderNumber by rememberSaveable { mutableStateOf<String?>(null) }
    var cardBrand by rememberSaveable { mutableStateOf<String?>(null) }
    val order = GooglePayStoreOrder(quantity = quantity)

    BackHandler(enabled = orderNumber == null && step != GooglePayStoreStep.ITEM) {
        step = GooglePayStoreStep.entries[step.ordinal - 1]
    }

    val number = orderNumber
    if (number != null) {
        GooglePayStoreApprovedScreen(
            receipt = GooglePayStoreReceipt(orderNumber = number, cardBrand = cardBrand.orEmpty()),
            order = order,
            onNewPurchase = {
                orderNumber = null
                cardBrand = null
                quantity = MIN_STORE_QUANTITY
                step = GooglePayStoreStep.ITEM
            },
            modifier = modifier,
        )
        return
    }
    when (step) {
        GooglePayStoreStep.ITEM -> GooglePayStoreItemScreen(
            order = order,
            onBuy = { step = GooglePayStoreStep.SUMMARY },
            modifier = modifier,
        )
        GooglePayStoreStep.SUMMARY -> GooglePayStoreSummaryScreen(
            order = order,
            onQuantityChange = { quantity = it.coerceIn(MIN_STORE_QUANTITY, MAX_STORE_QUANTITY) },
            onBack = { step = GooglePayStoreStep.ITEM },
            onContinue = { step = GooglePayStoreStep.PAYMENT },
            modifier = modifier,
        )
        GooglePayStoreStep.PAYMENT -> GooglePayPaymentStep(
            order = order,
            onBack = { step = GooglePayStoreStep.SUMMARY },
            onPaid = { token ->
                cardBrand = token.paymentMethodId.toCardBrand()
                orderNumber = token.tokenId.toOrderNumber()
            },
            modifier = modifier,
        )
    }
}

/** Prepares Google Pay for the order total and shows the payment step. */
@Composable
private fun GooglePayPaymentStep(
    order: GooglePayStoreOrder,
    onBack: () -> Unit,
    onPaid: (MPGooglePayToken) -> Unit,
    modifier: Modifier = Modifier,
) {
    val googlePay = remember { MercadoPagoSDK.googlePay(MPGooglePayEnvironment.Sandbox()).build() }
    var unavailableMessage by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(order.totalPrice) {
        unavailableMessage = null
        googlePay.prepare(MPGooglePayType.Token(MPGooglePayTransaction(totalPrice = order.totalPrice))) { result ->
            when (result) {
                is MPGooglePayResult.Success -> onPaid(result.token)
                is MPGooglePayResult.Error -> if (result.error.type == MPGooglePayErrorType.UNAVAILABLE) {
                    unavailableMessage = "${result.error.code}: ${result.error.message}"
                }
                MPGooglePayResult.Ready, MPGooglePayResult.Cancelled -> Unit
            }
        }
    }
    GooglePayStorePaymentScreen(
        order = order,
        unavailableMessage = unavailableMessage,
        onBack = onBack,
        modifier = modifier,
    )
}

/** Brand name shown in the receipt, from the Mercado Pago payment method id. */
private fun String?.toCardBrand(): String =
    when (this) {
        "visa" -> "Visa"
        "master" -> "Mastercard"
        "amex" -> "American Express"
        "elo" -> "Elo"
        "hipercard" -> "Hipercard"
        null -> ""
        else -> replaceFirstChar { it.uppercase() }
    }

/**
 * Order number of the receipt. The demo store has no backend order, so an 8-digit number is derived from the token
 * id; the token itself is never shown.
 */
private fun String.toOrderNumber(): String = "#%08d".format(hashCode().absoluteValue % ORDER_NUMBER_MODULO)

private const val ORDER_NUMBER_MODULO = 100_000_000
