package com.mercadopago.sdk.android.coremethods.di

import com.mercadopago.sdk.core.MercadoPagoCore

internal class MercadoPagoCoreProviderImpl(
    private val publicKey: () -> String?,
    private val createMercadoPagoCore: (publicKey: String) -> MercadoPagoCore,
) : MercadoPagoCoreProvider {
    private var current: Pair<String, MercadoPagoCore>? = null

    @Synchronized
    @Suppress("SwallowedException")
    override fun getMercadoPagoCore(): MercadoPagoCore? {
        val publicKey = publicKey()?.takeIf(String::isNotBlank) ?: return null
        if (current?.first != publicKey) {
            val replacement = try {
                publicKey to createMercadoPagoCore(publicKey)
            } catch (e: IllegalArgumentException) {
                null
            }
            current?.second?.close()
            current = replacement
        }
        return current?.second
    }
}
