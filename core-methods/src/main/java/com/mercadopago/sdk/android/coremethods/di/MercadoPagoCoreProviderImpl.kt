package com.mercadopago.sdk.android.coremethods.di

import com.mercadopago.sdk.core.MercadoPagoCore

internal class MercadoPagoCoreProviderImpl(
    private val mercadoPagoCore: PublicKeyScopedInstance<MercadoPagoCore>,
) : MercadoPagoCoreProvider {
    override fun getMercadoPagoCore(): MercadoPagoCore? = mercadoPagoCore.get()
}
