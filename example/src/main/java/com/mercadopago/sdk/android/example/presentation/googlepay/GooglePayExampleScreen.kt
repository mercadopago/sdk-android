package com.mercadopago.sdk.android.example.presentation.googlepay

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.mercadopago.sdk.android.example.R
import com.mercadopago.sdk.android.example.presentation.theme.MercadoPagoSampleTheme
import com.mercadopago.sdk.android.googlepay.domain.model.MPGooglePayEnvironment
import com.mercadopago.sdk.android.googlepay.domain.model.MPGooglePayResult
import com.mercadopago.sdk.android.googlepay.domain.model.MPGooglePayToken
import com.mercadopago.sdk.android.googlepay.domain.model.MPGooglePayTransaction
import com.mercadopago.sdk.android.googlepay.domain.model.MPGooglePayType
import com.mercadopago.sdk.android.googlepay.googlePay
import com.mercadopago.sdk.android.googlepay.presentation.button.MPGooglePayButton
import com.mercadopago.sdk.android.initializer.MercadoPagoSDK

@Composable
internal fun GooglePayExampleScreen(
    modifier: Modifier = Modifier,
) {
    var totalPrice by remember { mutableStateOf("100.00") }
    val results = remember { mutableStateListOf<String>() }

    Column(
        modifier = modifier
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        GooglePayField(R.string.google_pay_total_price, totalPrice) { totalPrice = it }
        Button(
            modifier = Modifier.fillMaxWidth(),
            onClick = {
                results.clear()
                MercadoPagoSDK.googlePay(environment = MPGooglePayEnvironment.Sandbox())
                    .build()
                    .prepare(MPGooglePayType.Token(MPGooglePayTransaction(totalPrice = totalPrice))) { result ->
                        results.add(0, result.describe())
                    }
            },
        ) {
            Text(stringResource(R.string.google_pay_prepare))
        }
        MPGooglePayButton(modifier = Modifier.fillMaxWidth())
        results.forEach { Text(text = it, style = MaterialTheme.typography.bodySmall) }
    }
}

@Composable
private fun GooglePayField(
    label: Int,
    value: String,
    onValueChange: (String) -> Unit,
) {
    OutlinedTextField(
        modifier = Modifier.fillMaxWidth(),
        value = value,
        onValueChange = onValueChange,
        label = { Text(stringResource(label)) },
        singleLine = true,
    )
}

private fun MPGooglePayResult<MPGooglePayToken>.describe(): String =
    when (this) {
        MPGooglePayResult.Ready -> "Ready"
        is MPGooglePayResult.Success ->
            "Success: tokenId=${data.tokenId} bin=${data.bin} paymentMethodId=${data.paymentMethodId} " +
                "cardType=${data.cardType}"
        is MPGooglePayResult.Error -> "Error: ${error.code} (${error.type}) ${error.message}"
        MPGooglePayResult.Cancelled -> "Cancelled"
    }

@Preview(showBackground = true)
@Composable
private fun GooglePayExampleScreenPreview() {
    MercadoPagoSampleTheme {
        GooglePayExampleScreen()
    }
}
