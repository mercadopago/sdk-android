package com.mercadopago.sdk.android.example.presentation.googlepay

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mercadopago.sdk.android.example.R

/** Step 1: the item, its price and the button that starts the checkout. */
@Composable
internal fun GooglePayStoreItemScreen(
    order: GooglePayStoreOrder,
    onBuy: () -> Unit,
    modifier: Modifier = Modifier,
) {
    StoreScaffold(modifier = modifier) {
        StoreSteps(current = GooglePayStoreStep.ITEM)
        StoreItemImage(imageSize = 110.dp)
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            StoreTitle(text = stringResource(R.string.google_pay_store_item_title))
            Text(
                text = stringResource(R.string.google_pay_store_item_description),
                color = StoreColors.TextSecondary,
                fontSize = 15.sp,
                lineHeight = 20.sp,
            )
        }
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.Bottom,
        ) {
            Text(
                text = order.unitPrice.formatBrl(),
                color = StoreColors.Text,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
            )
            Text(
                text = stringResource(R.string.google_pay_store_each),
                modifier = Modifier.padding(bottom = 3.dp),
                color = StoreColors.TextSecondary,
                fontSize = 16.sp,
            )
        }
        StoreCard {
            StoreSectionTitle(text = stringResource(R.string.google_pay_store_your_item))
            StoreLine(
                label = stringResource(R.string.google_pay_store_item_title),
                value = order.unitPrice.formatBrl(),
                valueColor = StoreColors.TextSecondary,
            )
            StorePrimaryButton(
                text = stringResource(R.string.google_pay_store_buy),
                onClick = onBuy,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 900)
@Composable
private fun GooglePayStoreItemScreenPreview() {
    GooglePayStoreItemScreen(order = GooglePayStoreOrder(), onBuy = {})
}
