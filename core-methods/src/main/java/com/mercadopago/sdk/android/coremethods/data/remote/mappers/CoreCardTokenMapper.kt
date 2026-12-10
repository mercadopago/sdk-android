package com.mercadopago.sdk.android.coremethods.data.remote.mappers

import com.mercadopago.sdk.android.coremethods.domain.model.CardToken
import com.mercadopago.sdk.android.coremethods.domain.model.params.BuyerIdentificationParam
import com.mercadopago.sdk.android.coremethods.domain.model.params.GenerateCardTokenParams
import com.mercadopago.sdk.core.coremethods.domain.model.CardData
import com.mercadopago.sdk.core.coremethods.domain.model.CardHolder
import com.mercadopago.sdk.core.coremethods.domain.model.CardHolderIdentification
import com.mercadopago.sdk.core.coremethods.domain.model.SavedCardData
import com.mercadopago.sdk.core.coremethods.domain.model.CardToken as CoreCardToken

internal fun GenerateCardTokenParams.isSupportedByCore(): Boolean =
    if (cardId != null) {
        !securityCode.isNullOrEmpty() && expirationMonth == null && expirationYear == null
    } else {
        cardNumber != null && expirationMonth != null && expirationYear != null && buyerIdentification?.name != null
    }

internal fun GenerateCardTokenParams.toCardData(): CardData =
    CardData(
        cardNumber = cardNumber.orEmpty(),
        expirationDate = toExpirationDate(expirationMonth = expirationMonth, expirationYear = expirationYear),
        securityCode = securityCode?.ifEmpty { null },
        cardHolder =
            CardHolder(
                name = buyerIdentification?.name.orEmpty(),
                identification = buyerIdentification?.toCardHolderIdentification(),
            ),
    )

internal fun GenerateCardTokenParams.toSavedCardData(): SavedCardData =
    SavedCardData(cardId = cardId.orEmpty(), securityCode = securityCode.orEmpty())

internal fun toExpirationDate(
    expirationMonth: Int?,
    expirationYear: Int?,
): String = "%02d/%d".format(expirationMonth ?: 0, expirationYear ?: 0)

internal fun CoreCardToken.toModel(): CardToken =
    CardToken(
        token = token,
        cardId = cardId,
        lastFourDigits = lastFourDigits,
    )

private fun BuyerIdentificationParam.toCardHolderIdentification(): CardHolderIdentification? =
    if (type != null && number != null) CardHolderIdentification(type = type, number = number) else null
