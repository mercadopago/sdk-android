package com.mercadopago.sdk.android.example.presentation.googlepay

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mercadopago.sdk.android.example.R

private val StepperCorner = RoundedCornerShape(8.dp)
private val StepperSize = 40.dp

/** Step 2: the order summary with the quantity and the total. */
@Composable
internal fun GooglePayStoreSummaryScreen(
    order: GooglePayStoreOrder,
    onQuantityChange: (Int) -> Unit,
    onBack: () -> Unit,
    onContinue: () -> Unit,
    modifier: Modifier = Modifier,
) {
    StoreScaffold(modifier = modifier) {
        StoreSteps(current = GooglePayStoreStep.SUMMARY)
        StoreItemImage(imageSize = 64.dp)
        StoreTitle(text = stringResource(R.string.google_pay_store_item_title))
        StoreCard {
            StoreSectionTitle(text = stringResource(R.string.google_pay_store_order_summary))
            StoreLine(
                label = stringResource(R.string.google_pay_store_item_title),
                value = order.unitPrice.formatBrl(),
                valueColor = StoreColors.TextSecondary,
            )
            Text(
                text = stringResource(R.string.google_pay_store_quantity),
                color = StoreColors.Text,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
            )
            QuantityStepper(quantity = order.quantity, onQuantityChange = onQuantityChange)
            StoreLine(
                label = stringResource(R.string.google_pay_store_total),
                value = order.total.formatBrl(),
                valueColor = StoreColors.Primary,
                bold = true,
                fontSize = 20,
            )
            StoreButtonRow {
                StoreSecondaryButton(
                    text = stringResource(R.string.google_pay_store_back),
                    onClick = onBack,
                    modifier = Modifier.weight(1f),
                )
                StorePrimaryButton(
                    text = stringResource(R.string.google_pay_store_go_to_payment),
                    onClick = onContinue,
                    modifier = Modifier.weight(1.6f),
                )
            }
        }
    }
}

@Composable
private fun QuantityStepper(
    quantity: Int,
    onQuantityChange: (Int) -> Unit,
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        StepperButton(
            symbol = "−",
            label = stringResource(R.string.google_pay_store_decrease),
            enabled = quantity > MIN_STORE_QUANTITY,
            onClick = { onQuantityChange(quantity - 1) },
        )
        Box(
            modifier = Modifier
                .size(width = 64.dp, height = StepperSize)
                .background(StoreColors.Background, StepperCorner)
                .border(1.dp, StoreColors.Border, StepperCorner),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = quantity.toString(),
                color = StoreColors.Text,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
            )
        }
        StepperButton(
            symbol = "+",
            label = stringResource(R.string.google_pay_store_increase),
            enabled = quantity < MAX_STORE_QUANTITY,
            onClick = { onQuantityChange(quantity + 1) },
        )
    }
}

@Composable
private fun StepperButton(
    symbol: String,
    label: String,
    enabled: Boolean,
    onClick: () -> Unit,
) {
    Box(
        modifier = Modifier
            .size(StepperSize)
            .background(if (enabled) StoreColors.Background else StoreColors.Surface, StepperCorner)
            .border(1.dp, StoreColors.Border, StepperCorner)
            .clickable(enabled = enabled, onClickLabel = label, role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = symbol,
            color = if (enabled) StoreColors.Text else StoreColors.Disabled,
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
        )
    }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 900)
@Composable
private fun GooglePayStoreSummaryScreenPreview() {
    GooglePayStoreSummaryScreen(
        order = GooglePayStoreOrder(),
        onQuantityChange = {},
        onBack = {},
        onContinue = {},
    )
}
