package com.mercadopago.sdk.android.coremethods.data.remote.mappers

import com.mercadopago.sdk.android.coremethods.domain.model.Agreements
import com.mercadopago.sdk.android.coremethods.domain.model.Installment
import com.mercadopago.sdk.android.coremethods.domain.model.Issuer
import com.mercadopago.sdk.android.coremethods.domain.model.MerchantAccount
import com.mercadopago.sdk.android.coremethods.domain.model.PayerCost
import com.mercadopago.sdk.android.coremethods.domain.model.TimeFrame
import com.mercadopago.sdk.core.coremethods.domain.model.Agreement
import com.mercadopago.sdk.core.coremethods.domain.model.InstallmentIssuer
import kotlin.test.Test
import kotlin.test.assertEquals
import com.mercadopago.sdk.core.coremethods.domain.model.Installment as CoreInstallment
import com.mercadopago.sdk.core.coremethods.domain.model.MerchantAccount as CoreMerchantAccount
import com.mercadopago.sdk.core.coremethods.domain.model.PayerCost as CorePayerCost
import com.mercadopago.sdk.core.coremethods.domain.model.TimeFrame as CoreTimeFrame

internal class CoreInstallmentMapperTest {
    private val corePayerCost =
        CorePayerCost(
            installments = 3,
            installmentAmount = 33.34,
            installmentRate = 0.0,
            installmentRateCollector = listOf("MERCADOPAGO"),
            totalAmount = 100.02,
            minAllowedAmount = 5.0,
            maxAllowedAmount = 60000.0,
            discountRate = 0.0,
            reimbursementRate = 0.0,
            labels = listOf("CFT_0,00%"),
            formattedLabel = "3x R$ 33,34",
            paymentMethodOptionId = "option-1",
        )

    private val coreInstallment =
        CoreInstallment(
            paymentMethodId = "master",
            paymentTypeId = "credit_card",
            thumbnail = "https://example.com/master.gif",
            issuer = InstallmentIssuer(id = "24", thumbnail = "https://example.com/24.gif"),
            processingMode = "aggregator",
            merchantAccountId = "",
            payerCosts = listOf(corePayerCost),
            agreements =
                listOf(
                    Agreement(
                        merchantAccounts = listOf(
                            CoreMerchantAccount(id = "account-1", paymentMethodOptionId = "option-1"),
                        ),
                        timeFrame = CoreTimeFrame(startDate = "2026-12-01", endDate = "2026-12-31"),
                    ),
                ),
        )

    @Test
    fun `given a core installment when it is mapped then it matches the legacy model with the legacy names`() {
        assertEquals(
            Installment(
                paymentMethodId = "master",
                paymentTypeId = "credit_card",
                issuer = Issuer(id = "24", thumbnail = "https://example.com/24.gif"),
                processingMode = "aggregator",
                merchantAccountId = "",
                payerCost =
                    listOf(
                        PayerCost(
                            instalments = 3,
                            installmentAmount = 33.34f,
                            instalmentsRate = 0f,
                            installmentRateCollector = listOf("MERCADOPAGO"),
                            totalAmount = 100.02f,
                            minAllowedAmount = 5f,
                            maxAllowedAmount = 60000f,
                            discountRate = 0f,
                            reimbursementRate = 0f,
                            labels = listOf("CFT_0,00%"),
                            paymentMethodOptionId = "option-1",
                        ),
                    ),
                agreements =
                    listOf(
                        Agreements(
                            merchantAccount = listOf(
                                MerchantAccount(id = "account-1", paymentMethodOptionId = "option-1"),
                            ),
                            timeFrame = TimeFrame(startDate = "2026-12-01", endDate = "2026-12-31"),
                        ),
                    ),
            ),
            coreInstallment.toModel(),
        )
    }

    @Test
    fun `given a core payer cost when it is mapped then the doubles become the floats of the legacy model`() {
        val payerCost = coreInstallment.copy(payerCosts = listOf(corePayerCost.copy(installmentRate = 12.99))).toModel()

        assertEquals(12.99f, payerCost.payerCost?.single()?.instalmentsRate)
        assertEquals(33.34f, payerCost.payerCost?.single()?.installmentAmount)
    }

    @Test
    fun `given the core issuer when it is mapped then default is null as the core does not bring it`() {
        assertEquals(null, coreInstallment.toModel().issuer?.default)
    }
}
