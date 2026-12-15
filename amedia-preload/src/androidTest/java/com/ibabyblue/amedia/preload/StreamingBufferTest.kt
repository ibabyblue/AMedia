@file:androidx.annotation.OptIn(markerClass = [androidx.media3.common.util.UnstableApi::class])

package com.ibabyblue.amedia.preload

import androidx.media3.exoplayer.analytics.PlayerId
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.ibabyblue.amedia.cache.AMediaCacheConfiguration
import com.ibabyblue.amedia.cache.AMediaCacheFactory
import java.util.UUID
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class StreamingBufferTest {
    private val instrumentation = InstrumentationRegistry.getInstrumentation()
    private val context = instrumentation.targetContext

    @Test fun oldFactoryKeepsMedia3Defaults() {
        verify(50_000, 50_000, 1_000, 2_000) { AMediaPreloadSessionFactory.create(context) }
    }

    @Test fun customThresholdsAreAppliedWithoutCache() {
        verify(4_000, 10_000, 700, 1_200) {
            AMediaPreloadSessionFactory.create(
                context, AMediaStreamingBufferConfiguration(4_000, 10_000, 700, 1_200),
            )
        }
    }

    @Test fun cachedPlaybackKeepsIndependentPreloadBudget() {
        val cache = AMediaCacheFactory.create(
            context, AMediaCacheConfiguration(directoryName = "buffer-${UUID.randomUUID()}"),
        )
        val directory = cache.directory
        try {
            verify(3_000, 8_000, 1_000, 2_000, preloadBytes = 4_194_304) {
                AMediaPreloadSessionFactory.create(
                    context,
                    cache = cache,
                    streamingBuffer = AMediaStreamingBufferConfiguration(3_000, 8_000),
                    configuration = AMediaPreloadConfiguration(maxPreloadBufferBytes = 4_194_304),
                )
            }
        } finally {
            cache.close()
            directory.deleteRecursively()
        }
    }

    private fun verify(
        min: Int,
        max: Int,
        start: Int,
        resume: Int,
        preloadBytes: Int = 32 * 1024 * 1024,
        create: () -> AMediaPreloadSession,
    ) {
        instrumentation.runOnMainSync {
            val session = create()
            try {
                val control = session.field("player").field("internalPlayer").field("loadControl")
                assertEquals(min * 1000L, control.field("minBufferUs"))
                assertEquals(max * 1000L, control.field("maxBufferUs"))
                assertEquals(start * 1000L, control.field("bufferForPlaybackUs"))
                assertEquals(resume * 1000L, control.field("bufferForPlaybackAfterRebufferUs"))
                assertEquals(1_000_000L, control.field("minBufferForLocalPlaybackUs"))
                assertEquals(50_000_000L, control.field("maxBufferForLocalPlaybackUs"))
                val budgets = control.field("playerTargetBufferBytesOverwrites") as Map<*, *>
                assertEquals(preloadBytes, budgets[PlayerId.PRELOAD.name])
            } finally {
                session.release()
            }
        }
    }

    private fun Any.field(name: String): Any =
        javaClass.getDeclaredField(name).apply { isAccessible = true }.get(this)!!
}
