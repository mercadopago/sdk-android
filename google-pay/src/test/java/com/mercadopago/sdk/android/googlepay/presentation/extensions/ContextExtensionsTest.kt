package com.mercadopago.sdk.android.googlepay.presentation.extensions

import android.app.Activity
import android.app.Application
import android.content.ContextWrapper
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
internal class ContextExtensionsTest {
    private val activity = Robolectric.buildActivity(Activity::class.java).get()

    @Test
    fun `when the context is an activity Then it is returned`() {
        assertSame(activity, activity.findActivity())
    }

    @Test
    fun `when the context wraps an activity Then the wrapped activity is returned`() {
        val wrapper = ContextWrapper(ContextWrapper(activity))

        assertSame(activity, wrapper.findActivity())
    }

    @Test
    fun `when the context has no activity Then null is returned`() {
        assertNull(ApplicationProvider.getApplicationContext<Application>().findActivity())
    }
}
