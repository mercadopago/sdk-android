package com.mercadopago.sdk.android.googlepay.presentation.button

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.android.gms.tasks.Task
import com.google.android.gms.wallet.PaymentData
import com.google.android.gms.wallet.contract.ApiTaskResult
import com.mercadopago.sdk.android.googlepay.MPGooglePay
import com.mercadopago.sdk.android.googlepay.analytics.GooglePayTracker
import com.mercadopago.sdk.android.googlepay.data.datasource.google.mapper.toSheetResult
import com.mercadopago.sdk.android.googlepay.domain.model.GooglePaySheetResult
import com.mercadopago.sdk.android.googlepay.domain.usecase.GetGooglePayButtonPaymentMethodsUseCase
import com.mercadopago.sdk.android.googlepay.domain.usecase.LoadGooglePayPaymentDataUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

internal class GooglePayButtonViewModel(
    private val googlePay: MPGooglePay,
    private val loadPaymentData: LoadGooglePayPaymentDataUseCase,
    private val getButtonPaymentMethods: GetGooglePayButtonPaymentMethodsUseCase,
    private val tracker: GooglePayTracker,
) : ViewModel() {
    val state: StateFlow<GooglePayButtonUiState> = googlePay.readySession
        .map { session ->
            session?.let { GooglePayButtonUiState.Ready(getButtonPaymentMethods(it)) }
                ?: GooglePayButtonUiState.Hidden
        }
        .stateIn(viewModelScope, SharingStarted.Eagerly, GooglePayButtonUiState.Hidden)

    private val mutableSheetTask = MutableStateFlow<Task<PaymentData>?>(null)
    val sheetTask: StateFlow<Task<PaymentData>?> = mutableSheetTask.asStateFlow()
    private var pendingTask: Task<PaymentData>? = null
    private var sheetLaunched = false

    fun onClick(): Boolean {
        val task = googlePay.startPayment()?.let { loadPaymentData(it) } ?: return false
        pendingTask = task
        sheetLaunched = false
        tracker.trackButtonTap()
        task.addOnCompleteListener { if (pendingTask === task) mutableSheetTask.value = task }
        return true
    }

    fun onSheetLaunched() {
        sheetLaunched = true
        mutableSheetTask.value = null
    }

    fun onButtonLeft() {
        if (!sheetLaunched) cancelPayment()
    }

    fun onSheetResult(
        result: ApiTaskResult<PaymentData>,
    ) {
        pendingTask = null
        val sheetResult = result.toSheetResult()
        if (sheetResult == GooglePaySheetResult.Cancelled) tracker.trackExit()
        googlePay.onSheetResult(sheetResult)
    }

    override fun onCleared() {
        cancelPayment()
    }

    private fun cancelPayment() {
        if (pendingTask == null) return
        pendingTask = null
        mutableSheetTask.value = null
        googlePay.onSheetResult(GooglePaySheetResult.Cancelled)
    }
}
