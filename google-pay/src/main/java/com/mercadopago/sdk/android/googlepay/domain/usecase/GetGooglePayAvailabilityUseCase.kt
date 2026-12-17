package com.mercadopago.sdk.android.googlepay.domain.usecase

import com.mercadopago.sdk.android.googlepay.domain.extensions.toAvailability
import com.mercadopago.sdk.android.googlepay.domain.model.GooglePayAvailability
import com.mercadopago.sdk.android.googlepay.domain.model.GooglePayEnvironment
import com.mercadopago.sdk.android.googlepay.domain.model.GooglePayWalletsResult
import com.mercadopago.sdk.android.googlepay.domain.model.MPGooglePayErrorCode
import com.mercadopago.sdk.android.googlepay.domain.repository.GooglePayClientRepository
import com.mercadopago.sdk.android.googlepay.domain.repository.GooglePayWalletsRepository

internal class GetGooglePayAvailabilityUseCase(
    private val walletsRepository: GooglePayWalletsRepository,
    private val clientRepository: GooglePayClientRepository,
) {
    suspend operator fun invoke(
        environment: GooglePayEnvironment,
        publicKey: String,
    ): GooglePayAvailability {
        if (!clientRepository.isGooglePlayServicesAvailable()) {
            return GooglePayAvailability.Unavailable(MPGooglePayErrorCode.GOOGLE_PLAY_SERVICES_UNAVAILABLE)
        }
        val wallets = walletsRepository.getWallets(publicKey)
        return when {
            wallets is GooglePayWalletsResult.Failure -> GooglePayAvailability.Unavailable(wallets.code)
            wallets is GooglePayWalletsResult.Success && wallets.networks.isNotEmpty() ->
                clientRepository.isReadyToPay(environment, wallets.networks).toAvailability(wallets.networks)
            else -> GooglePayAvailability.Unavailable(MPGooglePayErrorCode.NO_SUPPORTED_NETWORKS)
        }
    }
}
