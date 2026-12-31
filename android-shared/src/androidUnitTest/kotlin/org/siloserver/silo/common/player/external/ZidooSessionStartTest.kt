package org.siloserver.silo.common.player.external

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlinx.coroutines.runBlocking
import org.siloserver.silo.common.player.StartParams
import org.siloserver.silo.domain.player.BufferingQualityMode
import org.siloserver.silo.model.playback.ClientCodecCapabilities
import org.siloserver.silo.model.playback.ClientPlaybackContext

class ZidooSessionStartTest {

    private val profileMode = BufferingQualityMode.ASK

    @Test
    fun aHandOffsStartIgnoresLearnedLimits() = runBlocking {
        val mode = ZidooSessionStart.handingOff(null) {
            ZidooSessionStart.bufferingQualityMode { profileMode }
        }

        assertEquals(BufferingQualityMode.NEVER, mode)
    }

    @Test
    fun everyOtherStartKeepsTheProfilesMode() = runBlocking {
        ZidooSessionStart.handingOff(null) { }

        assertEquals(profileMode, ZidooSessionStart.bufferingQualityMode { profileMode })
    }

    @Test
    fun aStartThatFailsStillRestoresTheProfilesMode() = runBlocking {
        runCatching { ZidooSessionStart.handingOff(null) { error("network") } }

        assertEquals(profileMode, ZidooSessionStart.bufferingQualityMode { profileMode })
        assertFalse(ZidooSessionStart.isStarting())
    }

    @Test
    fun theZidooCapabilitiesApplyOnlyWhileTheHandOffStarts() = runBlocking {
        val zidoo = StartParams(
            contentId = "movie-1",
            fileId = 7,
            capabilities = ClientCodecCapabilities(),
            clientPlaybackContext = ClientPlaybackContext(formFactor = "tv", appVersion = "1.0"),
        )

        val seen = ZidooSessionStart.handingOff(zidoo) {
            assertTrue(ZidooSessionStart.isStarting())
            ZidooSessionStart.startParams()
        }

        assertEquals(zidoo, seen)
        assertFalse(ZidooSessionStart.isStarting())
        assertNull(ZidooSessionStart.startParams())
    }
}
