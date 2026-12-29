package com.mercadopago.sdk.android.coremethods.di

internal class PublicKeyScopedInstance<T : Any>(
    private val publicKey: () -> String?,
    private val create: (publicKey: String) -> T?,
    private val close: (T) -> Unit,
) {
    private var current: Pair<String, T?>? = null

    @Synchronized
    fun get(): T? {
        val publicKey = publicKey()?.takeIf(String::isNotBlank) ?: return null
        if (current?.first != publicKey) {
            val previous = current?.second
            current = publicKey to create(publicKey)
            previous?.let(close)
        }
        return current?.second
    }
}
