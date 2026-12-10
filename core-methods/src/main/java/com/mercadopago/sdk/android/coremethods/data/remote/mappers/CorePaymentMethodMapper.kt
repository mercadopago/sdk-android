package com.mercadopago.sdk.android.coremethods.data.remote.mappers

import com.mercadopago.sdk.android.coremethods.domain.model.CardModel
import com.mercadopago.sdk.android.coremethods.domain.model.Issuer
import com.mercadopago.sdk.android.coremethods.domain.model.LengthModel
import com.mercadopago.sdk.android.coremethods.domain.model.PaymentMethod
import com.mercadopago.sdk.android.coremethods.domain.model.SecurityCodeModel
import com.mercadopago.sdk.core.coremethods.domain.model.CardInfo
import com.mercadopago.sdk.core.coremethods.domain.model.PaymentMethodIssuer
import com.mercadopago.sdk.core.coremethods.domain.model.PaymentMethod as CorePaymentMethod

internal fun CorePaymentMethod.toModel(): PaymentMethod =
    PaymentMethod(
        issuer = issuer?.toModel(),
        merchantAccountId = merchantAccountId,
        id = id,
        paymentTypeId = paymentTypeId,
        card = card?.toModel(),
        thumbnail = thumbnail,
        siteId = siteId,
        processingMode = processingMode,
        additionalInfoNeeded = additionalInfoNeeded,
        status = status,
    )

private fun PaymentMethodIssuer.toModel(): Issuer? = id?.let { id -> Issuer(id = id.toString()) }

private fun CardInfo.toModel(): CardModel =
    CardModel(
        bin = bin,
        length = LengthModel(min = length.min, max = length.max),
        validation = validation,
        securityCode = SecurityCodeModel(
            mode = securityCode.mode,
            location = securityCode.location,
            length = securityCode.length,
        ),
    )
