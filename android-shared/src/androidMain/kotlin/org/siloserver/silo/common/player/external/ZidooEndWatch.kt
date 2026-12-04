package org.siloserver.silo.common.player.external

import org.siloserver.silo.domain.player.NextUpPrompt

/**
 * Decides whether an episode the Zidoo player has closed played to its end,
 * where Up Next is offered. Silo's own player opens Up Next when playback
 * crosses the point Settings → Playback → Show Next Up names before the end of
 * the file ([NextUpPrompt.crossesPromptPoint]; 30 seconds unless changed, never
 * for "At end"), or when the video ends. Credits markers drive the skips only;
 * they don't move Up Next. This applies the same rule to the positions the
 * Zidoo player reports:
 *
 * - Playback crossed that point while playing, and stopped past it. Seeking or
 *   resuming past it does not count, and rewinding back before it undoes it.
 * - Stopping close enough to the end that the position is saved as finished
 *   ([settledPositionMs]) is the video ending, so it counts however playback
 *   got there, with any setting.
 *
 * Feed it every position reading with [onSample], then ask [reachedEnd].
 */
class ZidooEndWatch(
    /** Settings → Playback → Show Next Up: seconds before the end, 0 for "At end". */
    private val nextUpPromptSeconds: Int,
) {
    private var previousPositionMs = -1L
    private var crossedPromptPoint = false

    /** One position reading of the playback, in the order the player reported them. */
    fun onSample(positionMs: Long, durationMs: Long) {
        val previous = previousPositionMs
        previousPositionMs = positionMs
        if (previous < 0L || durationMs <= 0L) return
        val playing = positionMs - previous in 0..MAX_PLAYING_STEP_MS
        if (
            playing &&
            NextUpPrompt.crossesPromptPoint(
                previousPosition = previous / 1000.0,
                position = positionMs / 1000.0,
                duration = durationMs / 1000.0,
                promptSeconds = nextUpPromptSeconds,
            )
        ) {
            crossedPromptPoint = true
        }
    }

    /** Whether playback that stopped at [lastPositionMs] of [durationMs] reached the end. */
    fun reachedEnd(lastPositionMs: Long, durationMs: Long): Boolean {
        if (lastPositionMs <= 0L || durationMs <= 0L) return false
        if (settledPositionMs(lastPositionMs, durationMs) >= durationMs) return true
        val promptStartMs = durationMs - nextUpPromptSeconds * 1000L
        return crossedPromptPoint && nextUpPromptSeconds > 0 && lastPositionMs >= promptStartMs
    }

    companion object {
        /**
         * The largest step between two readings that is still playback rather
         * than a seek. Readings come every second, or a few seconds apart when
         * the player misses one.
         */
        const val MAX_PLAYING_STEP_MS = 8_000L

        /** Show Next Up's default, as in Silo's settings store and server. */
        const val DEFAULT_NEXT_UP_PROMPT_SECONDS = 30
    }
}
