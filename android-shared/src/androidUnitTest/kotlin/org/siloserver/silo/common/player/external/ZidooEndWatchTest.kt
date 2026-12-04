package org.siloserver.silo.common.player.external

import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class ZidooEndWatchTest {

    private val durationMs = 2_700_000L // a 45-minute episode; Show Next Up's 30 s point is 2,670 s

    /** Feeds one reading per second from [fromSeconds] to [toSeconds] inclusive; returns the last position. */
    private fun ZidooEndWatch.play(fromSeconds: Int, toSeconds: Int): Long {
        for (second in fromSeconds..toSeconds) onSample(second * 1000L, durationMs)
        return toSeconds * 1000L
    }

    @Test
    fun stoppingPartwayDoesNotOfferUpNext() {
        val watch = ZidooEndWatch(nextUpPromptSeconds = 30)

        val stoppedAt = watch.play(0, 1_200)

        assertFalse(watch.reachedEnd(stoppedAt, durationMs))
    }

    @Test
    fun playingPastShowNextUpsPointOffersUpNext() {
        val watch = ZidooEndWatch(nextUpPromptSeconds = 30)

        assertFalse(watch.reachedEnd(watch.play(2_000, 2_660), durationMs))
        assertTrue(watch.reachedEnd(watch.play(2_661, 2_680), durationMs))
    }

    @Test
    fun stoppingInLongEndCreditsBeforeThatPointDoesNotOfferUpNext() {
        // Silo's own player no longer opens Up Next at the credits marker.
        val watch = ZidooEndWatch(nextUpPromptSeconds = 30)

        val stoppedAt = watch.play(2_500, 2_600)

        assertFalse(watch.reachedEnd(stoppedAt, durationMs))
    }

    @Test
    fun aLongerShowNextUpOffersUpNextEarlier() {
        val watch = ZidooEndWatch(nextUpPromptSeconds = 120)

        val stoppedAt = watch.play(2_500, 2_600)

        assertTrue(watch.reachedEnd(stoppedAt, durationMs))
    }

    @Test
    fun seekingPastThatPointDoesNotOfferUpNext() {
        val watch = ZidooEndWatch(nextUpPromptSeconds = 30)
        watch.play(1_000, 1_010)

        val stoppedAt = watch.play(2_675, 2_685)

        assertFalse(watch.reachedEnd(stoppedAt, durationMs))
    }

    @Test
    fun resumingPastThatPointDoesNotOfferUpNextUntilTheEnd() {
        val watch = ZidooEndWatch(nextUpPromptSeconds = 30)

        assertFalse(watch.reachedEnd(watch.play(2_675, 2_685), durationMs))
        assertTrue(watch.reachedEnd(watch.play(2_686, 2_695), durationMs))
    }

    @Test
    fun rewindingBackBeforeThatPointDoesNotOfferUpNext() {
        val watch = ZidooEndWatch(nextUpPromptSeconds = 30)
        watch.play(2_660, 2_675)

        val stoppedAt = watch.play(1_500, 1_510)

        assertFalse(watch.reachedEnd(stoppedAt, durationMs))
    }

    @Test
    fun atEndOffersUpNextOnlyWhenTheVideoEnds() {
        val watch = ZidooEndWatch(nextUpPromptSeconds = 0)

        assertFalse(watch.reachedEnd(watch.play(2_600, 2_685), durationMs))
        assertTrue(watch.reachedEnd(watch.play(2_686, 2_695), durationMs))
    }

    @Test
    fun aSkipThatEndsTheVideoOffersUpNext() {
        // Skip Credits Automatically jumps a second short of the end; the player then closes.
        val watch = ZidooEndWatch(nextUpPromptSeconds = 30)
        watch.play(2_500, 2_580)

        val stoppedAt = watch.play(2_699, 2_699)

        assertTrue(watch.reachedEnd(stoppedAt, durationMs))
    }
}
