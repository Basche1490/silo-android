package org.siloserver.silo.common.player.external

import java.util.concurrent.atomic.AtomicInteger
import org.siloserver.silo.domain.player.BufferingQualityMode

/**
 * Lets a hand-off's session start ignore bandwidth limits learned from Silo's
 * own player.
 *
 * Silo's TV player can lower Auto when it keeps buffering, and a server with
 * `buffering_quality_v1` remembers that as a learned limit for the box. A
 * hand-off planned under that limit would be a transcode, which the Zidoo
 * player cannot be given. While [ignoringLearnedLimits] runs the hand-off's
 * start, the video session manager's buffering-quality mode answers
 * [BufferingQualityMode.NEVER], so the request carries `learned_limit: ignore`.
 * Every other start keeps the profile's mode.
 *
 * The video session manager reads it through the `[zidoo-fork]` edit in
 * `PlayerInfraModule.kt`. It lives in android-shared, beside that module,
 * because the manager is built there for phone and TV alike; the phone never
 * starts a hand-off, so it always gets the profile's mode.
 */
object ZidooSessionStart {
    private val starting = AtomicInteger(0)

    /** Runs [block], a hand-off's session start, with learned bandwidth limits ignored. */
    suspend fun <T> ignoringLearnedLimits(block: suspend () -> T): T {
        starting.incrementAndGet()
        try {
            return block()
        } finally {
            starting.decrementAndGet()
        }
    }

    /** NEVER while a hand-off starts its session, otherwise [profileMode]. */
    suspend fun bufferingQualityMode(profileMode: suspend () -> BufferingQualityMode): BufferingQualityMode =
        if (starting.get() > 0) BufferingQualityMode.NEVER else profileMode()
}
