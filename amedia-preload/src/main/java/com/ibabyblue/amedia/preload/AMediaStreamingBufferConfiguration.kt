package com.ibabyblue.amedia.preload

/**
 * Forward buffering for the active stream. Durations are targets, not hard memory limits.
 *
 * @param minBufferMillis Resume loading below this duration.
 * @param maxBufferMillis Stop loading at this duration or earlier if the byte target is reached.
 * @param playbackBufferMillis Buffer before starting playback or resuming after a seek.
 * @param rebufferMillis Buffer before resuming after a stall.
 * @throws IllegalArgumentException If durations are negative or thresholds are out of order.
 */
public data class AMediaStreamingBufferConfiguration(
    val minBufferMillis: Int,
    val maxBufferMillis: Int,
    val playbackBufferMillis: Int = 1_000,
    val rebufferMillis: Int = 2_000,
) {
    init {
        require(playbackBufferMillis in 0..minBufferMillis)
        require(rebufferMillis in 0..minBufferMillis)
        require(maxBufferMillis >= minBufferMillis)
    }
}
