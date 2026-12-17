package com.mercadopago.sdk.android.example.presentation.googlepay

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mercadopago.sdk.android.example.R

private val ReceiptCorner = RoundedCornerShape(16.dp)

/**
 * Data of the receipt.
 *
 * @property orderNumber order number shown in the receipt, already formatted as `#84319740`.
 * @property cardBrand brand of the card chosen in the sheet, as `Visa`.
 */
internal data class GooglePayStoreReceipt(
    val orderNumber: String,
    val cardBrand: String,
)

/**
 * Approved payment receipt, a separate screen: the demo store does not create an order in the backend, so the
 * receipt is built from the token returned by the SDK.
 */
@Composable
internal fun GooglePayStoreApprovedScreen(
    receipt: GooglePayStoreReceipt,
    order: GooglePayStoreOrder,
    onNewPurchase: () -> Unit,
    modifier: Modifier = Modifier,
) {
    StoreScaffold(modifier = modifier) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(StoreColors.Background, ReceiptCorner)
                .border(1.dp, StoreColors.Border, ReceiptCorner)
                .padding(horizontal = 16.dp, vertical = 18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .background(StoreColors.Primary, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Rounded.Check,
                    contentDescription = null,
                    modifier = Modifier.size(34.dp),
                    tint = StoreColors.OnPrimary,
                )
            }
            Text(
                text = stringResource(R.string.google_pay_store_approved_title),
                modifier = Modifier.padding(top = 12.dp),
                color = StoreColors.Text,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
            )
            Text(
                text = stringResource(R.string.google_pay_store_approved_thanks),
                modifier = Modifier.padding(top = 4.dp, bottom = 8.dp),
                color = StoreColors.TextSecondary,
                fontSize = 16.sp,
            )
            Column(modifier = Modifier.fillMaxWidth()) {
                ReceiptRow(stringResource(R.string.google_pay_store_order), receipt.orderNumber, valueBold = true)
                ReceiptRow(
                    label = stringResource(R.string.google_pay_store_item_with_quantity, order.quantity),
                    value = order.total.formatBrl(),
                    valueBold = true,
                )
                ReceiptRow(
                    label = stringResource(R.string.google_pay_store_total),
                    value = order.total.formatBrl(),
                    labelBold = true,
                    valueBold = true,
                    fontSize = 18,
                )
                ReceiptRow(
                    label = stringResource(R.string.google_pay_store_paid_with),
                    value = stringResource(R.string.google_pay_store_paid_with_value, receipt.cardBrand),
                    valueBold = true,
                )
            }
            Text(
                text = stringResource(R.string.google_pay_store_approved_demo_note),
                modifier = Modifier.padding(top = 12.dp, bottom = 10.dp),
                color = StoreColors.TextSecondary,
                fontSize = 14.sp,
                textAlign = TextAlign.Center,
            )
            StoreSecondaryButton(
                text = stringResource(R.string.google_pay_store_new_purchase),
                onClick = onNewPurchase,
            )
        }
    }
}

@Composable
private fun ReceiptRow(
    label: String,
    value: String,
    labelBold: Boolean = false,
    valueBold: Boolean = false,
    fontSize: Int = 16,
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        StoreLine(
            label = label,
            value = value,
            modifier = Modifier.padding(top = 10.dp),
            labelColor = if (labelBold) StoreColors.Text else StoreColors.TextSecondary,
            valueColor = StoreColors.Text,
            fontSize = fontSize,
            labelBold = labelBold,
            valueBold = valueBold,
        )
        HorizontalDivider(color = StoreColors.Border)
    }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 900)
@Composable
private fun GooglePayStoreApprovedScreenPreview() {
    GooglePayStoreApprovedScreen(
        receipt = GooglePayStoreReceipt(orderNumber = "#84319740", cardBrand = "Visa"),
        order = GooglePayStoreOrder(),
        onNewPurchase = {},
    )
}
