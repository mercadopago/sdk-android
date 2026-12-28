package com.mercadopago.sdk.android.googlepay.presentation.button

import androidx.lifecycle.ViewModelStore
import com.google.android.gms.common.api.CommonStatusCodes
import com.google.android.gms.common.api.Status
import com.google.android.gms.tasks.OnCompleteListener
import com.google.android.gms.tasks.Task
import com.google.android.gms.wallet.PaymentData
import com.google.android.gms.wallet.contract.ApiTaskResult
import com.mercadopago.sdk.android.googlepay.MPGooglePay
import com.mercadopago.sdk.android.googlepay.analytics.GooglePayTracker
import com.mercadopago.sdk.android.googlepay.domain.model.GooglePayCardNetwork
import com.mercadopago.sdk.android.googlepay.domain.model.GooglePayEnvironment
import com.mercadopago.sdk.android.googlepay.domain.model.GooglePayPurchase
import com.mercadopago.sdk.android.googlepay.domain.model.GooglePayRequest
import com.mercadopago.sdk.android.googlepay.domain.model.GooglePaySession
import com.mercadopago.sdk.android.googlepay.domain.model.GooglePaySheetResult
import com.mercadopago.sdk.android.googlepay.domain.model.MPGooglePayTransaction
import com.mercadopago.sdk.android.googlepay.domain.model.MPGooglePayType
import com.mercadopago.sdk.android.googlepay.domain.usecase.GetGooglePayButtonPaymentMethodsUseCase
import com.mercadopago.sdk.android.googlepay.domain.usecase.LoadGooglePayPaymentDataUseCase
import io.mockk.every
import io.mockk.mockk
import io.mockk.slot
import io.mockk.verify
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
internal class GooglePayButtonViewModelTest {
    private val readySession = MutableStateFlow<GooglePaySession?>(null)
    private val googlePay = mockk<MPGooglePay>(relaxed = true)
    private val loadPaymentData = mockk<LoadGooglePayPaymentDataUseCase>()
    private val session = GooglePaySession(
        request = GooglePayRequest(MPGooglePayType.Token(MPGooglePayTransaction("100.00")), null, null),
        publicKey = "TEST-public-key",
        environment = GooglePayEnvironment.TEST,
        purchase = GooglePayPurchase("100.00", "BRL", "BR", "MLB", null, null),
        callback = {},
    ).apply { networks = setOf(GooglePayCardNetwork.VISA) }

    @Before
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
        every { googlePay.readySession } returns readySession
        every { buttonPaymentMethods(session) } returns ALLOWED_PAYMENT_METHODS
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private val buttonPaymentMethods = mockk<GetGooglePayButtonPaymentMethodsUseCase>()

    private val tracker = mockk<GooglePayTracker>(relaxed = true)

    private fun viewModel() = GooglePayButtonViewModel(googlePay, loadPaymentData, buttonPaymentMethods, tracker)

    @Test
    fun `when there is no ready session Then the button is hidden`() {
        assertEquals(GooglePayButtonUiState.Hidden, viewModel().state.value)
    }

    @Test
    fun `when the session becomes ready Then the button shows the allowed payment methods of its networks`() {
        val viewModel = viewModel()

        readySession.value = session

        assertEquals(GooglePayButtonUiState.Ready(ALLOWED_PAYMENT_METHODS), viewModel.state.value)
        readySession.value = null
        assertEquals(GooglePayButtonUiState.Hidden, viewModel.state.value)
    }

    @Test
    fun `when the payment data task completes Then the sheet task is published until it is launched`() {
        val task = completingTask()
        every { googlePay.startPayment() } returns session
        every { loadPaymentData(session) } returns task
        val viewModel = viewModel()

        assertTrue(viewModel.onClick())
        assertSame(task, viewModel.sheetTask.value)
        viewModel.onSheetLaunched()
        assertNull(viewModel.sheetTask.value)
    }

    @Test
    fun `when the button is clicked without a payment to start Then no sheet task is published`() {
        every { googlePay.startPayment() } returns null
        val viewModel = viewModel()

        assertFalse(viewModel.onClick())
        assertNull(viewModel.sheetTask.value)
    }

    @Test
    fun `when the screen is closed before the sheet opens Then the payment is cancelled`() {
        every { googlePay.startPayment() } returns session
        every { loadPaymentData(session) } returns pendingTask()
        val store = ViewModelStore()
        store.put(VIEW_MODEL_KEY, viewModel().apply { onClick() })

        store.clear()

        verify { googlePay.onSheetResult(GooglePaySheetResult.Cancelled) }
    }

    @Test
    fun `when the screen is closed with the sheet open Then the payment is cancelled`() {
        every { googlePay.startPayment() } returns session
        every { loadPaymentData(session) } returns completingTask()
        val store = ViewModelStore()
        store.put(
            VIEW_MODEL_KEY,
            viewModel().apply {
                onClick()
                onSheetLaunched()
            },
        )

        store.clear()

        verify(exactly = 1) { googlePay.onSheetResult(GooglePaySheetResult.Cancelled) }
    }

    @Test
    fun `when the screen is closed after the sheet result Then the payment is kept`() {
        every { googlePay.startPayment() } returns session
        every { loadPaymentData(session) } returns completingTask()
        val store = ViewModelStore()
        store.put(
            VIEW_MODEL_KEY,
            viewModel().apply {
                onClick()
                onSheetLaunched()
                onSheetResult(ApiTaskResult<PaymentData>(null, Status(CommonStatusCodes.CANCELED)))
            },
        )

        store.clear()

        verify(exactly = 1) { googlePay.onSheetResult(any()) }
    }

    @Test
    fun `when the task completes after the screen is closed Then nothing is published or delivered again`() {
        val listener = slot<OnCompleteListener<PaymentData>>()
        val task = mockk<Task<PaymentData>>()
        every { task.addOnCompleteListener(capture(listener)) } returns task
        every { googlePay.startPayment() } returns session
        every { loadPaymentData(session) } returns task
        val viewModel = viewModel().apply { onClick() }
        val store = ViewModelStore()
        store.put(VIEW_MODEL_KEY, viewModel)

        store.clear()
        listener.captured.onComplete(task)

        assertNull(viewModel.sheetTask.value)
        verify(exactly = 1) { googlePay.onSheetResult(GooglePaySheetResult.Cancelled) }
    }

    @Test
    fun `when the button leaves before the sheet opens Then the payment is cancelled once`() {
        every { googlePay.startPayment() } returns session
        every { loadPaymentData(session) } returns pendingTask()
        val viewModel = viewModel().apply { onClick() }

        viewModel.onButtonLeft()
        viewModel.onButtonLeft()

        verify(exactly = 1) { googlePay.onSheetResult(GooglePaySheetResult.Cancelled) }
    }

    @Test
    fun `when a cancelled task completes after a new click Then only the new task is published`() {
        val staleListener = slot<OnCompleteListener<PaymentData>>()
        val staleTask = mockk<Task<PaymentData>>()
        every { staleTask.addOnCompleteListener(capture(staleListener)) } returns staleTask
        val newTask = pendingTask()
        every { googlePay.startPayment() } returns session
        every { loadPaymentData(session) } returnsMany listOf(staleTask, newTask)
        val viewModel = viewModel().apply { onClick() }
        viewModel.onButtonLeft()
        viewModel.onClick()

        staleListener.captured.onComplete(staleTask)

        assertNull(viewModel.sheetTask.value)
    }

    @Test
    fun `when the button leaves with the sheet open Then the payment is kept`() {
        every { googlePay.startPayment() } returns session
        every { loadPaymentData(session) } returns completingTask()
        val viewModel = viewModel().apply {
            onClick()
            onSheetLaunched()
        }

        viewModel.onButtonLeft()

        verify(exactly = 0) { googlePay.onSheetResult(any()) }
    }

    private fun completingTask(): Task<PaymentData> {
        val task = mockk<Task<PaymentData>>()
        val listener = slot<OnCompleteListener<PaymentData>>()
        every { task.addOnCompleteListener(capture(listener)) } answers {
            listener.captured.onComplete(task)
            task
        }
        return task
    }

    private fun pendingTask(): Task<PaymentData> {
        val task = mockk<Task<PaymentData>>()
        every { task.addOnCompleteListener(any<OnCompleteListener<PaymentData>>()) } returns task
        return task
    }

    @Test
    fun `when the sheet returns Then the mapped result goes to the facade`() {
        viewModel().onSheetResult(ApiTaskResult<PaymentData>(null, Status(CommonStatusCodes.CANCELED)))

        verify { googlePay.onSheetResult(GooglePaySheetResult.Cancelled) }
    }

    @Test
    fun `when the click starts a payment Then the button tap is tracked`() {
        every { googlePay.startPayment() } returns session
        every { loadPaymentData(session) } returns pendingTask()

        viewModel().onClick()

        verify(exactly = 1) { tracker.trackButtonTap() }
    }

    @Test
    fun `when the click does not start a payment Then the button tap is not tracked`() {
        every { googlePay.startPayment() } returns null

        viewModel().onClick()

        verify(exactly = 0) { tracker.trackButtonTap() }
    }

    @Test
    fun `when the sheet returns cancelled Then the exit is tracked`() {
        viewModel().onSheetResult(ApiTaskResult<PaymentData>(null, Status(CommonStatusCodes.CANCELED)))

        verify(exactly = 1) { tracker.trackExit() }
    }

    @Test
    fun `when the sheet returns an error Then the exit is not tracked`() {
        viewModel().onSheetResult(ApiTaskResult<PaymentData>(null, Status(CommonStatusCodes.INTERNAL_ERROR)))

        verify(exactly = 0) { tracker.trackExit() }
    }

    private companion object {
        const val VIEW_MODEL_KEY = "google-pay-button"
        const val ALLOWED_PAYMENT_METHODS = "[{\"type\":\"CARD\"}]"
    }
}
