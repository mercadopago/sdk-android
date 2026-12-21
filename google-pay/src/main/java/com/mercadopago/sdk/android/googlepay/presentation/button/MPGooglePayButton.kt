package com.mercadopago.sdk.android.googlepay.presentation.button

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.heightIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.google.android.gms.wallet.contract.TaskResultContracts
import com.google.pay.button.PayButton
import com.mercadopago.sdk.android.googlepay.MPGooglePay
import com.mercadopago.sdk.android.googlepay.MercadoPagoGooglePay
import com.mercadopago.sdk.android.googlepay.domain.model.MPGooglePayResult
import com.mercadopago.sdk.android.initializer.MercadoPagoSDK
import org.koin.androidx.compose.koinViewModel
import org.koin.compose.KoinContext

private val PlaceholderMinHeight = 48.dp

/**
 * Official Google Pay button of the screen prepared with [MercadoPagoGooglePay.prepare].
 *
 * The button receives no amount and no callback: it only shows up after `prepare` delivers
 * [MPGooglePayResult.Ready], and the payment result is delivered to the `prepare` callback. After
 * [MPGooglePayResult.Cancelled] or a payment error it can be clicked again; after [MPGooglePayResult.Success]
 * it is hidden until the next `prepare`.
 *
 * Keep the button in the composition until the result reaches the `prepare` callback: the Google Pay sheet only
 * opens while the button is composed and the screen is at least started. Removing the button or leaving the screen
 * before the sheet opens delivers [MPGooglePayResult.Cancelled].
 *
 * ```kotlin
 * MPGooglePayButton(
 *     modifier = Modifier.fillMaxWidth(),
 *     options = MPGooglePayButtonOptions(theme = MPGooglePayButtonTheme.LIGHT),
 * )
 * ```
 *
 * @param modifier modifier of the button. The size is the one of the official Google button; the SDK does not
 * force a width or height on it. With [MPGooglePayUnavailableBehavior.INVISIBLE], the reserved space has at least the
 * minimum height of the Google Pay guidelines.
 * @param options type, theme and behavior while Google Pay is not ready.
 */
@Composable
fun MPGooglePayButton(
    modifier: Modifier = Modifier,
    options: MPGooglePayButtonOptions = MPGooglePayButtonOptions(),
) {
    if (!MercadoPagoSDK.isInitialized) {
        GooglePayButtonContent(GooglePayButtonUiState.Hidden, options, modifier) {}
        return
    }
    KoinContext(context = MPGooglePay.koin) {
        GooglePayButtonHost(modifier = modifier, options = options)
    }
}

@Composable
private fun GooglePayButtonHost(
    modifier: Modifier,
    options: MPGooglePayButtonOptions,
) {
    val viewModel = koinViewModel<GooglePayButtonViewModel>()
    val launcher = rememberLauncherForActivityResult(TaskResultContracts.GetPaymentDataResult()) {
        viewModel.onSheetResult(it)
    }
    val uiState by viewModel.state.collectAsState()
    var requested by rememberSaveable { mutableStateOf(false) }
    GooglePaySheetLauncher(
        sheetTask = viewModel.sheetTask,
        requested = requested,
        onLaunch = launcher::launch,
        onLaunched = {
            requested = false
            viewModel.onSheetLaunched()
        },
        onLeft = viewModel::onButtonLeft,
    )
    GooglePayButtonContent(uiState, options, modifier) { if (viewModel.onClick()) requested = true }
}

@Composable
private fun GooglePayButtonContent(
    uiState: GooglePayButtonUiState,
    options: MPGooglePayButtonOptions,
    modifier: Modifier,
    onClick: () -> Unit,
) {
    when (uiState) {
        is GooglePayButtonUiState.Ready -> PayButton(
            onClick = onClick,
            allowedPaymentMethods = uiState.allowedPaymentMethods,
            modifier = modifier,
            theme = options.theme.toPayButtonTheme(),
            type = options.type.toPayButtonType(),
        )
        GooglePayButtonUiState.Hidden ->
            if (options.unavailableBehavior == MPGooglePayUnavailableBehavior.INVISIBLE) {
                Spacer(
                    modifier.heightIn(min = PlaceholderMinHeight),
                )
            }
    }
}
