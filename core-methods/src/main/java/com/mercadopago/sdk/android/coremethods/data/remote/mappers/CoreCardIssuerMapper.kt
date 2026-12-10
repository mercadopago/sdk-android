package com.mercadopago.sdk.android.coremethods.data.remote.mappers

import com.mercadopago.sdk.android.coremethods.domain.model.CardIssuer
import com.mercadopago.sdk.core.coremethods.domain.model.CardIssuer as CoreCardIssuer

internal fun CoreCardIssuer.toModel(): CardIssuer =
    CardIssuer(
        id = id,
        merchantAccountId = merchantAccountId,
        processingMode = processingMode,
        status = status,
        thumbnail = thumbnail,
    )
