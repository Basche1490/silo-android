package org.siloserver.silo.common.player.external

/**
 * Whether the viewer paused or seeked while the Zidoo player played. Silo's
 * own TV player resets its "Still watching?" count on either, since both show
 * someone is watching, but not on its automatic seeks. The fork's own seeks
 * (the intro and credits skips, and the move to the resume point) are
 * announced with [onOwnSeek] and don't count either.
 *
 * Feed it every position reading with [onSample], then read [seen].
 */
class ZidooViewerActivity {
    private var previousPositionMs = -1L
    private var hasPlayed = false
    private var pausedReadings = 0
    private var settlingReadings = 0

    /** True once the viewer paused or seeked. */
    var seen: Boolean = false
        private set

    /** Silo asked the player to seek; the jump that follows is not the viewer's. */
    fun onOwnSeek() {
        settlingReadings = OWN_SEEK_SETTLE_READINGS
    }

    /** One position reading of the playback, in the order the player reported them. */
    fun onSample(positionMs: Long, paused: Boolean) {
        val previous = previousPositionMs
        previousPositionMs = positionMs
        // A pause counts once it lasts, after playback got going: a single
        // paused reading can be the player catching up.
        if (paused) {
            pausedReadings++
            if (hasPlayed && pausedReadings >= PAUSED_READINGS) seen = true
        } else {
            pausedReadings = 0
            hasPlayed = true
        }
        if (settlingReadings > 0) {
            settlingReadings--
            return
        }
        if (previous < 0L) return
        val step = positionMs - previous
        if (step > ZidooEndWatch.MAX_PLAYING_STEP_MS || step < -BACKWARD_TOLERANCE_MS) seen = true
    }

    companion object {
        /** Paused readings in a row, a second apart, that make a viewer's pause. */
        const val PAUSED_READINGS = 2

        /** Readings after Silo's own seek in which a jump is the seek landing. */
        const val OWN_SEEK_SETTLE_READINGS = 5

        /** How far a reading may fall behind the one before without counting as a rewind. */
        const val BACKWARD_TOLERANCE_MS = 2_000L
    }
}
