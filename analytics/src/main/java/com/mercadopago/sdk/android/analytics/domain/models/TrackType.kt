package com.mercadopago.sdk.android.analytics.domain.models

/** Track Type enum class
 *
 * Used tho indicates the track type
 * @see Metric
 * */
enum class TrackType {
    /**
     * Indicates that's this track is a visualization type
     */
    VIEW,

    /**
     * Indicates that's this track is a event type
     */
    EVENT,

    /**
     * Indicates that's this track is a component shown within a screen, such as a button or a modal
     */
    SHOW,
}
