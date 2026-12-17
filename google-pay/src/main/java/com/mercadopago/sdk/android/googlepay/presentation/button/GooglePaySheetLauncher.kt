package com.mercadopago.sdk.android.googlepay.presentation.button

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.google.android.gms.tasks.Task
import com.google.android.gms.wallet.PaymentData
import com.mercadopago.sdk.android.googlepay.presentation.extensions.findActivity
import kotlinx.coroutines.flow.StateFlow

@Composable
internal fun GooglePaySheetLauncher(
    sheetTask: StateFlow<Task<PaymentData>?>,
    requested: Boolean,
    onLaunch: (Task<PaymentData>) -> Unit,
    onLaunched: () -> Unit,
    onLeft: () -> Unit,
) {
    val activity = LocalContext.current.findActivity()
    val currentRequested by rememberUpdatedState(requested)
    DisposableEffect(Unit) {
        onDispose {
            if (currentRequested && activity?.isChangingConfigurations != true) onLeft()
        }
    }
    val task by sheetTask.collectAsStateWithLifecycle()
    LaunchedEffect(task, requested) {
        val current = task
        if (requested && current != null) {
            onLaunch(current)
            onLaunched()
        }
    }
}
