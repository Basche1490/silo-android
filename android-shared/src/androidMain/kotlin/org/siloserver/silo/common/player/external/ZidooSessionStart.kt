package org.siloserver.silo.common.player.external

import java.util.concurrent.atomic.AtomicInteger
import org.siloserver.silo.domain.player.BufferingQualityMode

/**
 * Tells Silo's own start code that a hand-off is asking for its session, so
 * the session is planned for the Zidoo player rather than Silo's.
 *
 * While [handingOff] runs the hand-off's start, [isStarting] is true, and:
 *
 * - The `[zidoo-fork]` edit in `TvVideoPlaybackStarter.kt` sends the Zidoo
 *   player's capabilities and playback context
 *   ([ZidooPlayerCapabilities.capabilitiesForHandOff] and
 *   [ZidooPlayerCapabilities.playbackContextForHandOff]) in place of the ones
 *   for Silo's own player. Without them the server would plan for Silo's
 *   player and the TV's audio input, and convert files the Zidoo player plays
 *   as they are.
 * - The same edit leaves out `header_authenticated_media_v1`, as Silo's Cast
 *   starts do: the session gets signed stream addresses on the regular
 *   connection and never asks Silo Direct, whose routes play only in Silo's
 *   own player.
 * - The video session manager's buffering-quality mode answers
 *   [BufferingQualityMode.NEVER] (the `[zidoo-fork]` edit in
 *   `PlayerInfraModule.kt`), so the request carries `learned_limit: ignore`.
 *   Silo's TV player can lower Auto when it keeps buffering, and a server
 *   with `buffering_quality_v1` remembers that as a learned limit for the
 *   box; a hand-off planned under it would be a transcode, which the Zidoo
 *   player cannot be given.
 *
 * Every other start keeps Silo's own values. It lives in android-shared,
 * beside the session manager, which is built there for phone and TV alike;
 * the phone never starts a hand-off.
 */
object ZidooSessionStart {
    private val starting = AtomicInteger(0)

    /** Runs [block], a hand-off's session start. */
    suspend fun <T> handingOff(block: suspend () -> T): T {
        starting.incrementAndGet()
        try {
            return block()
        } finally {
            starting.decrementAndGet()
        }
    }

    /** True while a hand-off starts its session. */
    fun isStarting(): Boolean = starting.get() > 0

    /** NEVER while a hand-off starts its session, otherwise [profileMode]. */
    suspend fun bufferingQualityMode(profileMode: suspend () -> BufferingQualityMode): BufferingQualityMode =
        if (isStarting()) BufferingQualityMode.NEVER else profileMode()
}
