package com.mercadopago.sdk.android.coremethods.data.remote.mappers

import com.mercadopago.sdk.android.coremethods.domain.model.IdentificationType
import com.mercadopago.sdk.core.coremethods.domain.model.IdentificationType as CoreIdentificationType

internal fun CoreIdentificationType.toModel(): IdentificationType =
    IdentificationType(
        id = id,
        name = name,
        type = type,
        minLength = minLength,
        maxLength = maxLength,
    )
