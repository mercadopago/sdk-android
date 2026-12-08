package com.mercadopago.sdk.android.analytics

import com.mercadopago.sdk.android.analytics.domain.models.TrackType
import org.junit.Assert.assertEquals
import org.junit.Test

internal class TrackTypeTest {

    @Test
    fun `trackTypeEnum should have three types`() {
        assertEquals(TrackType.VIEW.name, "VIEW")
        assertEquals(TrackType.EVENT.name, "EVENT")
        assertEquals(TrackType.SHOW.name, "SHOW")

        val expectedSize = 3
        val actualSize = TrackType.entries.size
        assertEquals(expectedSize, actualSize)
    }

    @Test
    fun `trackTypeEnum should return the right ordinal position`() {
        assertEquals(0, TrackType.VIEW.ordinal)
        assertEquals(1, TrackType.EVENT.ordinal)
        assertEquals(2, TrackType.SHOW.ordinal)
    }

    @Test
    fun `trackTypeEnum should return the right item value name`() {
        assertEquals(TrackType.VIEW, TrackType.valueOf("VIEW"))
        assertEquals(TrackType.EVENT, TrackType.valueOf("EVENT"))
        assertEquals(TrackType.SHOW, TrackType.valueOf("SHOW"))
    }
}
