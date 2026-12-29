package com.mercadopago.sdk.android.coremethods.di

import com.mercadopago.sdk.core.MercadoPagoCore

internal interface MercadoPagoCoreProvider {
    fun getMercadoPagoCore(): MercadoPagoCore?
}
