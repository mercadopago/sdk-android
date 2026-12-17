package com.mercadopago.sdk.android.example.presentation.googlepay

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mercadopago.sdk.android.example.R
import com.mercadopago.sdk.android.googlepay.presentation.button.MPGooglePayButton
import com.mercadopago.sdk.android.googlepay.presentation.button.MPGooglePayButtonOptions
import com.mercadopago.sdk.android.googlepay.presentation.button.MPGooglePayUnavailableBehavior

private val PaymentBoxCorner = RoundedCornerShape(16.dp)

/**
 * Step 3: the payment method with the official Google Pay button.
 *
 * The payment result reaches the callback of the `prepare` made by the caller. Keep the screen composed until the
 * result arrives, otherwise the sheet is cancelled.
 *
 * @param unavailableMessage reason Google Pay is not available, shown in place of the button. `null` while the
 * check is running or when Google Pay is ready.
 */
@Composable
internal fun GooglePayStorePaymentScreen(
    order: GooglePayStoreOrder,
    unavailableMessage: String?,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    StoreScaffold(modifier = modifier) {
        StoreSteps(current = GooglePayStoreStep.PAYMENT)
        StoreItemImage(imageSize = 64.dp)
        StoreTitle(text = stringResource(R.string.google_pay_store_item_title))
        StoreCard {
            StoreSectionTitle(text = stringResource(R.string.google_pay_store_payment_method))
            StoreLine(
                label = stringResource(R.string.google_pay_store_order_total),
                value = order.total.formatBrl(),
                labelColor = StoreColors.Text,
                bold = true,
                fontSize = 18,
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(StoreColors.Background, PaymentBoxCorner)
                    .border(1.dp, StoreColors.Border, PaymentBoxCorner)
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                contentAlignment = Alignment.Center,
            ) {
                if (unavailableMessage == null) {
                    MPGooglePayButton(
                        modifier = Modifier.fillMaxWidth(),
                        options = MPGooglePayButtonOptions(
                            unavailableBehavior = MPGooglePayUnavailableBehavior.INVISIBLE,
                        ),
                    )
                } else {
                    Text(text = unavailableMessage, color = StoreColors.Error, fontSize = 14.sp)
                }
            }
            StoreSecondaryButton(
                text = stringResource(R.string.google_pay_store_back),
                onClick = onBack,
            )
        }
    }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 900)
@Composable
private fun GooglePayStorePaymentScreenPreview() {
    GooglePayStorePaymentScreen(
        order = GooglePayStoreOrder(),
        unavailableMessage = null,
        onBack = {},
    )
}
