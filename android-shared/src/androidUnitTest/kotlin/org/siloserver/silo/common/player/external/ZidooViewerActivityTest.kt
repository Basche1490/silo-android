package org.siloserver.silo.common.player.external

import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class ZidooViewerActivityTest {

    /** Feeds one playing reading per second from [fromSeconds] to [toSeconds] inclusive. */
    private fun ZidooViewerActivity.play(fromSeconds: Int, toSeconds: Int) {
        for (second in fromSeconds..toSeconds) onSample(second * 1000L, paused = false)
    }

    @Test
    fun watchingStraightThroughIsNotActivity() {
        val activity = ZidooViewerActivity()

        activity.play(0, 600)

        assertFalse(activity.seen)
    }

    @Test
    fun aPauseThatLastsIsActivity() {
        val activity = ZidooViewerActivity()
        activity.play(0, 60)

        activity.onSample(60_000L, paused = true)
        activity.onSample(60_000L, paused = true)

        assertTrue(activity.seen)
    }

    @Test
    fun aSinglePausedReadingIsNot() {
        val activity = ZidooViewerActivity()
        activity.play(0, 60)

        activity.onSample(60_000L, paused = true)
        activity.play(61, 120)

        assertFalse(activity.seen)
    }

    @Test
    fun pausedReadingsBeforePlaybackGetsGoingAreNot() {
        val activity = ZidooViewerActivity()

        activity.onSample(1_000L, paused = true)
        activity.onSample(1_000L, paused = true)
        activity.onSample(1_000L, paused = true)
        activity.play(2, 60)

        assertFalse(activity.seen)
    }

    @Test
    fun seekingForwardOrBackIsActivity() {
        val forward = ZidooViewerActivity()
        forward.play(0, 60)
        forward.play(600, 610)
        assertTrue(forward.seen)

        val back = ZidooViewerActivity()
        back.play(600, 660)
        back.play(300, 310)
        assertTrue(back.seen)
    }

    @Test
    fun silosOwnSeeksAreNot() {
        val activity = ZidooViewerActivity()
        activity.play(0, 30)

        // An intro skip from 30 s to 90 s, landing a couple of readings later.
        activity.onOwnSeek()
        activity.onSample(31_000L, paused = false)
        activity.play(90, 200)

        assertFalse(activity.seen)
    }
}
