package com.mercadopago.sdk.android.googlepay.data.extensions

import com.google.android.gms.common.api.ApiException
import com.google.android.gms.common.api.CommonStatusCodes
import com.google.android.gms.tasks.Tasks
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

internal class TaskExtensionsTest {
    @Test
    fun `when the task succeeds Then await returns its result`() = runTest {
        assertTrue(Tasks.forResult(true).await())
    }

    @Test
    fun `when the task fails Then await throws its exception`() = runTest {
        val thrown = runCatching {
            Tasks.forException<Boolean>(IllegalStateException("failed")).await()
        }.exceptionOrNull()

        assertEquals("failed", (thrown as IllegalStateException).message)
    }

    @Test
    fun `when the task is cancelled Then await throws a cancelled api exception`() = runTest {
        val thrown = runCatching { Tasks.forCanceled<Boolean>().await() }.exceptionOrNull()

        assertEquals(CommonStatusCodes.CANCELED, (thrown as ApiException).statusCode)
    }
}
