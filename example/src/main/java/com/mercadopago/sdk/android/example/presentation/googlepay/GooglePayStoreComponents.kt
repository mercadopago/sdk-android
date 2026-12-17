package com.mercadopago.sdk.android.example.presentation.googlepay

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mercadopago.sdk.android.example.R
import java.math.BigDecimal
import java.math.RoundingMode
import java.text.NumberFormat
import java.util.Currency
import java.util.Locale

/** Fixed palette of the demo store: always light, as the screens approved for the web. */
internal object StoreColors {
    val Background = Color(0xFFFFFFFF)
    val Surface = Color(0xFFF5F5F5)
    val Primary = Color(0xFF009EE3)
    val OnPrimary = Color(0xFFFFFFFF)
    val Text = Color(0xFF1A1A1A)
    val TextSecondary = Color(0xFF737373)
    val Border = Color(0xFFDDDDDD)
    val Disabled = Color(0xFFBFBFBF)
    val Error = Color(0xFFD32F2F)
    val HeaderStart = Color(0xFF009EE3)
    val HeaderEnd = Color(0xFFFFE600)
}

private val StoreCorner = RoundedCornerShape(16.dp)
private val ButtonCorner = RoundedCornerShape(12.dp)
private val ButtonHeight = 46.dp
private val BrazilianLocale = Locale("pt", "BR")

/**
 * Order of the demo store, shared by every step.
 *
 * @property quantity items in the order, at least [MIN_STORE_QUANTITY].
 * @property unitPrice price of one item.
 */
internal data class GooglePayStoreOrder(
    val quantity: Int = MIN_STORE_QUANTITY,
    val unitPrice: BigDecimal = DEFAULT_STORE_UNIT_PRICE,
) {
    val total: BigDecimal
        get() = unitPrice.multiply(BigDecimal(quantity)).setScale(2, RoundingMode.HALF_UP)

    /** Total with 2 decimals and a dot separator, the format `MPGooglePayTransaction` expects. */
    val totalPrice: String
        get() = total.toPlainString()
}

internal const val MIN_STORE_QUANTITY = 1
internal const val MAX_STORE_QUANTITY = 10
internal val DEFAULT_STORE_UNIT_PRICE: BigDecimal = BigDecimal("5.00")

/** Formats an amount in Brazilian reais, as `R$ 5,00`. */
internal fun BigDecimal.formatBrl(): String =
    NumberFormat.getCurrencyInstance(BrazilianLocale)
        .apply { currency = Currency.getInstance("BRL") }
        .format(this)
        .replace(' ', ' ')

/** Scaffold of every store screen: header, scrollable content on a white background. */
@Composable
internal fun StoreScaffold(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(StoreColors.Background),
    ) {
        StoreHeader()
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            content = content,
        )
    }
}

@Composable
private fun StoreHeader() {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = stringResource(R.string.google_pay_store_header),
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
            color = StoreColors.Text,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(2.dp)
                .background(Brush.horizontalGradient(listOf(StoreColors.HeaderStart, StoreColors.HeaderEnd))),
        )
    }
}

/** Step of the store flow. */
internal enum class GooglePayStoreStep(
    val label: Int,
) {
    ITEM(R.string.google_pay_store_step_item),
    SUMMARY(R.string.google_pay_store_step_summary),
    PAYMENT(R.string.google_pay_store_step_payment),
}

/** The three steps of the flow, with the current one highlighted. */
@Composable
internal fun StoreSteps(
    current: GooglePayStoreStep,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        GooglePayStoreStep.entries.forEach { step ->
            val active = step == current
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(24.dp)
                        .background(if (active) StoreColors.Primary else StoreColors.Background, CircleShape)
                        .border(1.dp, if (active) StoreColors.Primary else StoreColors.Border, CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = (step.ordinal + 1).toString(),
                        color = if (active) StoreColors.OnPrimary else StoreColors.TextSecondary,
                        fontSize = 12.sp,
                        fontWeight = if (active) FontWeight.Bold else FontWeight.Normal,
                    )
                }
                Text(
                    text = stringResource(step.label),
                    color = if (active) StoreColors.Text else StoreColors.TextSecondary,
                    fontSize = 14.sp,
                    fontWeight = if (active) FontWeight.Bold else FontWeight.Normal,
                )
            }
        }
    }
}

/** Grey card holding a section of the screen. */
@Composable
internal fun StoreCard(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(StoreColors.Surface, StoreCorner)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        content = content,
    )
}

/** T-shirt illustration on a grey card. */
@Composable
internal fun StoreItemImage(
    imageSize: Dp,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(StoreColors.Surface, StoreCorner)
            .padding(vertical = 10.dp),
        contentAlignment = Alignment.Center,
    ) {
        Image(
            painter = painterResource(R.drawable.ic_google_pay_store_tshirt),
            contentDescription = stringResource(R.string.google_pay_store_item_title),
            modifier = Modifier.size(imageSize),
        )
    }
}

@Composable
internal fun StoreTitle(
    text: String,
    modifier: Modifier = Modifier,
) {
    Text(text = text, modifier = modifier, color = StoreColors.Text, fontSize = 20.sp, fontWeight = FontWeight.Bold)
}

@Composable
internal fun StoreSectionTitle(
    text: String,
    modifier: Modifier = Modifier,
) {
    Text(text = text, modifier = modifier, color = StoreColors.Text, fontSize = 17.sp, fontWeight = FontWeight.Bold)
}

/** Line with a label on the left and a value on the right. */
@Composable
internal fun StoreLine(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    labelColor: Color = StoreColors.TextSecondary,
    valueColor: Color = StoreColors.Text,
    bold: Boolean = false,
    fontSize: Int = 16,
    labelBold: Boolean = bold,
    valueBold: Boolean = bold,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            color = labelColor,
            fontSize = fontSize.sp,
            fontWeight = if (labelBold) FontWeight.Bold else FontWeight.Normal,
        )
        Text(
            text = value,
            color = valueColor,
            fontSize = fontSize.sp,
            fontWeight = if (valueBold) FontWeight.Bold else FontWeight.Normal,
        )
    }
}

@Composable
internal fun StorePrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Button(
        onClick = onClick,
        modifier = modifier.heightIn(min = ButtonHeight),
        shape = ButtonCorner,
        colors = ButtonDefaults.buttonColors(
            containerColor = StoreColors.Primary,
            contentColor = StoreColors.OnPrimary,
        ),
    ) {
        Text(text = text, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
internal fun StoreSecondaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    OutlinedButton(
        onClick = onClick,
        modifier = modifier.heightIn(min = ButtonHeight),
        shape = ButtonCorner,
        border = BorderStroke(1.dp, StoreColors.Border),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = StoreColors.Background,
            contentColor = StoreColors.Text,
        ),
    ) {
        Text(text = text, fontSize = 16.sp)
    }
}

/** Row of two buttons sharing the width, as the summary screen. */
@Composable
internal fun StoreButtonRow(
    content: @Composable RowScope.() -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        content = content,
    )
}

@Preview(showBackground = true, widthDp = 360)
@Composable
private fun StoreStepsPreview() {
    StoreScaffold {
        StoreSteps(current = GooglePayStoreStep.SUMMARY)
        StoreItemImage(imageSize = 160.dp)
    }
}
