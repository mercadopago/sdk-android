package com.mercadopago.sdk.android.googlepay.presentation.button

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.junit4.StateRestorationTester
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.LifecycleRegistry
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.google.android.gms.tasks.Task
import com.google.android.gms.wallet.PaymentData
import io.mockk.mockk
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
internal class GooglePaySheetLauncherTest {
    @get:Rule
    val composeTestRule = createComposeRule()

    private val sheetTask = MutableStateFlow<Task<PaymentData>?>(null)
    private val launched = mutableListOf<Task<PaymentData>>()
    private var launchedCallbacks = 0
    private var leftCallbacks = 0

    private fun setContent(
        owner: TestLifecycleOwner,
        requested: Boolean = true,
    ) {
        composeTestRule.setContent {
            CompositionLocalProvider(LocalLifecycleOwner provides owner) {
                GooglePaySheetLauncher(
                    sheetTask = sheetTask,
                    requested = requested,
                    onLaunch = { launched += it },
                    onLaunched = {
                        launchedCallbacks++
                        sheetTask.value = null
                    },
                    onLeft = { leftCallbacks++ },
                )
            }
        }
    }

    @Test
    fun `when the task completes with the screen started Then the sheet is launched once`() {
        val task = mockk<Task<PaymentData>>()
        setContent(TestLifecycleOwner(Lifecycle.State.RESUMED))

        sheetTask.value = task
        composeTestRule.waitForIdle()

        assertEquals(listOf(task), launched)
        assertEquals(1, launchedCallbacks)
    }

    @Test
    fun `when the task completes with the screen stopped Then the sheet waits until the screen starts`() {
        val task = mockk<Task<PaymentData>>()
        val owner = TestLifecycleOwner(Lifecycle.State.CREATED)
        setContent(owner)

        sheetTask.value = task
        composeTestRule.waitForIdle()
        assertEquals(emptyList<Task<PaymentData>>(), launched)

        composeTestRule.runOnIdle { owner.moveTo(Lifecycle.State.STARTED) }
        composeTestRule.waitForIdle()

        assertEquals(listOf(task), launched)
        assertEquals(1, launchedCallbacks)
    }

    @Test
    fun `when the clicked button leaves the composition Then the button left callback runs once`() {
        val shown = mutableStateOf(true)
        composeTestRule.setContent {
            if (shown.value) {
                GooglePaySheetLauncher(
                    sheetTask = sheetTask,
                    requested = true,
                    onLaunch = { launched += it },
                    onLaunched = { launchedCallbacks++ },
                    onLeft = { leftCallbacks++ },
                )
            }
        }

        composeTestRule.runOnIdle { shown.value = false }
        composeTestRule.waitForIdle()

        assertEquals(1, leftCallbacks)
    }

    @Test
    fun `when another button was clicked Then this button does not launch the sheet`() {
        setContent(TestLifecycleOwner(Lifecycle.State.RESUMED), requested = false)

        sheetTask.value = mockk()
        composeTestRule.waitForIdle()

        assertEquals(emptyList<Task<PaymentData>>(), launched)
        assertEquals(0, launchedCallbacks)
    }

    @Test
    fun `when a button that was not clicked leaves the composition Then the payment is not cancelled`() {
        val shown = mutableStateOf(true)
        composeTestRule.setContent {
            if (shown.value) {
                GooglePaySheetLauncher(
                    sheetTask = sheetTask,
                    requested = false,
                    onLaunch = { launched += it },
                    onLaunched = { launchedCallbacks++ },
                    onLeft = { leftCallbacks++ },
                )
            }
        }

        composeTestRule.runOnIdle { shown.value = false }
        composeTestRule.waitForIdle()

        assertEquals(0, leftCallbacks)
    }

    @Test
    fun `when the clicked button is recreated before the task completes Then it still launches the sheet`() {
        val task = mockk<Task<PaymentData>>()
        var request: () -> Unit = {}
        val restorationTester = StateRestorationTester(composeTestRule)
        restorationTester.setContent {
            var requested by rememberSaveable { mutableStateOf(false) }
            request = { requested = true }
            GooglePaySheetLauncher(
                sheetTask = sheetTask,
                requested = requested,
                onLaunch = { launched += it },
                onLaunched = {
                    requested = false
                    launchedCallbacks++
                },
                onLeft = { leftCallbacks++ },
            )
        }
        composeTestRule.runOnIdle { request() }

        restorationTester.emulateSavedInstanceStateRestore()
        sheetTask.value = task
        composeTestRule.waitForIdle()

        assertEquals(listOf(task), launched)
        assertEquals(1, launchedCallbacks)
    }

    private class TestLifecycleOwner(
        initial: Lifecycle.State,
    ) : LifecycleOwner {
        private val registry = LifecycleRegistry.createUnsafe(this).apply { currentState = initial }

        override val lifecycle: Lifecycle = registry

        fun moveTo(
            state: Lifecycle.State,
        ) {
            registry.currentState = state
        }
    }
}
