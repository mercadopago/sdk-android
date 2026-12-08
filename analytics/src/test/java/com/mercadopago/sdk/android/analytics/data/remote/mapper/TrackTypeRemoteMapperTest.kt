package com.mercadopago.sdk.android.analytics.data.remote.mapper

import com.mercadopago.sdk.android.analytics.domain.models.TrackType
import org.junit.Assert.assertEquals
import org.junit.Test

internal class TrackTypeRemoteMapperTest {
    @Test
    fun `when the track type is mapped Then it uses the melidata track type`() {
        assertEquals("view", TrackType.VIEW.toRemoteType())
        assertEquals("event", TrackType.EVENT.toRemoteType())
        assertEquals("show", TrackType.SHOW.toRemoteType())
    }
}
