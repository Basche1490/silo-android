package org.siloserver.silo.tv.ui.navigation

import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/**
 * [zidoo-fork] Play from Start on `silo://play` links (`startFromBeginning`).
 * Silo removed its own tests from this file in December 2026; these are the
 * fork's, for the `[zidoo-fork]` lines in `TvAudiobookRouting.kt`.
 */
class TvAudiobookRoutingTest {
    @Test
    fun playbackDeepLinkStartFromBeginningStartsAtZero() {
        val args = parseTvPlaybackDeepLinkArgs(mapOf("startFromBeginning" to "true")::get)

        assertTrue(args.startFromBeginning)
        assertEquals(0.0, args.startPositionSeconds)
        assertContains(
            tvPlayDestinationFor(
                itemType = "episode",
                contentId = "ep-1",
                fileId = null,
                resumePositionSeconds = args.startPositionSeconds,
            ),
            "resumePosition=0.0",
        )
        assertTrue(parseTvPlaybackDeepLinkArgs(mapOf("startFromBeginning" to "1")::get).startFromBeginning)
        // Anything else, or no parameter, leaves saved progress in charge.
        assertEquals(null, parseTvPlaybackDeepLinkArgs(mapOf("startFromBeginning" to "yes")::get).startPositionSeconds)
        assertEquals(null, parseTvPlaybackDeepLinkArgs(emptyMap<String, String>()::get).startPositionSeconds)
    }

    @Test
    fun startOverLinkReplacesAResumeOfTheSameTitle() {
        fun arrived(currentStart: Double?, startOver: Boolean) = tvPlaybackDeepLinkArrived(
            currentRoute = TvRoute.Player.ROUTE,
            currentContentId = "movie-1",
            currentFileId = null,
            currentQuality = null,
            currentAudioTrackIndex = null,
            currentSubtitleTrackIndex = null,
            currentStartPosition = currentStart,
            itemType = "movie",
            contentId = "movie-1",
            requested = TvPlaybackDeepLinkArgs(startFromBeginning = startOver),
        )

        assertFalse(arrived(currentStart = null, startOver = true), "start over must restart a resumed player")
        assertFalse(arrived(currentStart = 1234.0, startOver = true))
        assertTrue(arrived(currentStart = 0.0, startOver = true), "the start-over player it opened is its arrival")
        assertFalse(arrived(currentStart = 0.0, startOver = false), "a resume link must not reuse a start-over player")
        assertTrue(arrived(currentStart = 1234.0, startOver = false))
    }
}
