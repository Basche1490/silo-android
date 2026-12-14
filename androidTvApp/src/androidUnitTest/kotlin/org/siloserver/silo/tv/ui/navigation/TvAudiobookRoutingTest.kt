package org.siloserver.silo.tv.ui.navigation

import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/**
 * Pure routing decision: audiobook-type items go to the audiobook player route,
 * everything else to the video player route. Mirrors the catalog's
 * `isAudiobookItemType` taxonomy (case/whitespace-insensitive, singular "audiobook").
 */
class TvAudiobookRoutingTest {

    @Test
    fun audiobookTypeRoutesToAudiobookPlayer() {
        assertEquals(
            TvRoute.AudiobookPlayer("ab-1", fileId = 7).route,
            tvPlayDestinationFor(itemType = "audiobook", contentId = "ab-1", fileId = 7),
        )
    }

    @Test
    fun audiobookTypeIsCaseAndWhitespaceInsensitive() {
        assertEquals(
            TvRoute.AudiobookPlayer("ab-2", fileId = null).route,
            tvPlayDestinationFor(itemType = "  AudioBook ", contentId = "ab-2", fileId = null),
        )
    }

    @Test
    fun movieTypeRoutesToVideoPlayer() {
        assertEquals(
            TvRoute.Player("m-1", fileId = 3).route,
            tvPlayDestinationFor(itemType = "movie", contentId = "m-1", fileId = 3),
        )
    }

    @Test
    fun aChosenVersionIsPinnedOnTheVideoRoute() {
        val route = tvPlayDestinationFor(
            itemType = "movie",
            contentId = "m-1",
            fileId = 3,
            resumePositionSeconds = null,
            audioTrackIndex = null,
            audioPickedThisSession = false,
            subtitleSelection = null,
            versionChosen = true,
        )
        assertEquals("player/m-1?fileId=3&versionChosen=true", route)
    }

    @Test
    fun nullTypeRoutesToVideoPlayer() {
        assertEquals(
            TvRoute.Player("x-1", fileId = null).route,
            tvPlayDestinationFor(itemType = null, contentId = "x-1", fileId = null),
        )
    }

    @Test
    fun audiobookRouteCarriesExplicitStartPosition() {
        val route = tvPlayDestinationFor(
            itemType = "audiobook",
            contentId = "ab-3",
            fileId = 9,
            resumePositionSeconds = 1234.5,
        )

        assertContains(route, "audiobook/ab-3")
        assertContains(route, "fileId=9")
        assertContains(route, "startPosition=1234.5")
    }

    @Test
    fun audiobookRouteOmitsInvalidStartPosition() {
        val route = TvRoute.AudiobookPlayer(
            contentId = "ab-4",
            startPositionSeconds = Double.NaN,
        ).route

        assertFalse(route.contains("startPosition="))
    }

    @Test
    fun playbackDeepLinkCarriesValidatedVersionQualityAndTracks() {
        val query = mapOf(
            "fileId" to "121",
            "quality" to "Original",
            "audioTrackIndex" to "2",
            "subtitleTrackIndex" to "-1",
        )

        val args = parseTvPlaybackDeepLinkArgs(query::get)

        assertEquals(121, args.fileId)
        // A legacy Original link plays at Auto, which plays the source when it can.
        assertEquals("auto", args.quality)
        assertEquals(2, args.audioTrackIndex)
        assertEquals(-1, args.subtitleTrackIndex)
        val route = tvPlayDestinationFor(
            itemType = "movie",
            contentId = "movie-121",
            fileId = args.fileId,
            resumePositionSeconds = null,
            audioTrackIndex = args.audioTrackIndex,
            subtitleTrackIndex = args.subtitleTrackIndex,
            quality = args.quality,
        )
        assertContains(route, "fileId=121")
        assertContains(route, "quality=auto")
        assertContains(route, "audioTrackIndex=2")
        assertContains(route, "subtitleTrackIndex=-1")
    }

    @Test
    fun playbackDeepLinkRejectsInvalidUntrustedValues() {
        val query = mapOf(
            "fileId" to "-5",
            "quality" to "unlimited",
            "audioTrackIndex" to "-2",
            "subtitleTrackIndex" to "-9",
        )

        assertEquals(TvPlaybackDeepLinkArgs(), parseTvPlaybackDeepLinkArgs(query::get))
    }

    @Test
    fun exactVideoPlaybackDeepLinkIsAlreadyArrived() {
        assertTrue(
            tvPlaybackDeepLinkArrived(
                currentRoute = TvRoute.Player.ROUTE,
                currentContentId = "movie-1",
                currentFileId = 42,
                currentQuality = "original",
                currentAudioTrackIndex = 1,
                currentSubtitleTrackIndex = 8,
                currentStartPosition = null,
                itemType = "movie",
                contentId = "movie-1",
                requested = TvPlaybackDeepLinkArgs(
                    fileId = 42,
                    // What parsing a legacy quality=original link now yields.
                    quality = "auto",
                    audioTrackIndex = 1,
                    subtitleTrackIndex = 8,
                ),
            ),
        )
    }

    @Test
    fun sameContentWithAnotherSubtitleIsANewPlaybackRequest() {
        assertFalse(
            tvPlaybackDeepLinkArrived(
                currentRoute = TvRoute.Player.ROUTE,
                currentContentId = "movie-1",
                currentFileId = 42,
                currentQuality = "original",
                currentAudioTrackIndex = 1,
                currentSubtitleTrackIndex = 10,
                currentStartPosition = null,
                itemType = "movie",
                contentId = "movie-1",
                requested = TvPlaybackDeepLinkArgs(
                    fileId = 42,
                    quality = "auto",
                    audioTrackIndex = 1,
                    subtitleTrackIndex = 8,
                ),
            ),
            "a warm test link must replace the player instead of reusing stale subtitle state",
        )
    }

    @Test
    fun audiobookArrivalIgnoresVideoOnlyTrackArguments() {
        assertTrue(
            tvPlaybackDeepLinkArrived(
                currentRoute = TvRoute.AudiobookPlayer.ROUTE,
                currentContentId = "book-1",
                currentFileId = 7,
                currentQuality = null,
                currentAudioTrackIndex = null,
                currentSubtitleTrackIndex = null,
                currentStartPosition = null,
                itemType = "audiobook",
                contentId = "book-1",
                requested = TvPlaybackDeepLinkArgs(
                    fileId = 7,
                    quality = "720p",
                    audioTrackIndex = 2,
                    subtitleTrackIndex = 4,
                ),
            ),
        )
    }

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
