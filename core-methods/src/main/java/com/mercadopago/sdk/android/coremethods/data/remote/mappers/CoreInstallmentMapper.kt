package com.mercadopago.sdk.android.coremethods.data.remote.mappers

import com.mercadopago.sdk.android.coremethods.domain.model.Agreements
import com.mercadopago.sdk.android.coremethods.domain.model.Installment
import com.mercadopago.sdk.android.coremethods.domain.model.Issuer
import com.mercadopago.sdk.android.coremethods.domain.model.MerchantAccount
import com.mercadopago.sdk.android.coremethods.domain.model.PayerCost
import com.mercadopago.sdk.android.coremethods.domain.model.TimeFrame
import com.mercadopago.sdk.core.coremethods.domain.model.Agreement
import com.mercadopago.sdk.core.coremethods.domain.model.InstallmentIssuer
import com.mercadopago.sdk.core.coremethods.domain.model.Installment as CoreInstallment
import com.mercadopago.sdk.core.coremethods.domain.model.PayerCost as CorePayerCost

internal fun CoreInstallment.toModel(): Installment =
    Installment(
        paymentMethodId = paymentMethodId,
        paymentTypeId = paymentTypeId,
        issuer = issuer.toModel(),
        processingMode = processingMode,
        merchantAccountId = merchantAccountId,
        payerCost = payerCosts.map { it.toModel() },
        agreements = agreements.map { it.toModel() },
    )

private fun InstallmentIssuer.toModel(): Issuer = Issuer(id = id, thumbnail = thumbnail)

private fun CorePayerCost.toModel(): PayerCost =
    PayerCost(
        instalments = installments,
        installmentAmount = installmentAmount.toFloat(),
        instalmentsRate = installmentRate.toFloat(),
        installmentRateCollector = installmentRateCollector,
        totalAmount = totalAmount.toFloat(),
        minAllowedAmount = minAllowedAmount.toFloat(),
        maxAllowedAmount = maxAllowedAmount.toFloat(),
        discountRate = discountRate.toFloat(),
        reimbursementRate = reimbursementRate.toFloat(),
        labels = labels,
        paymentMethodOptionId = paymentMethodOptionId,
    )

private fun Agreement.toModel(): Agreements =
    Agreements(
        merchantAccount = merchantAccounts.map {
            MerchantAccount(id = it.id, paymentMethodOptionId = it.paymentMethodOptionId)
        },
        timeFrame = TimeFrame(startDate = timeFrame.startDate, endDate = timeFrame.endDate),
    )
