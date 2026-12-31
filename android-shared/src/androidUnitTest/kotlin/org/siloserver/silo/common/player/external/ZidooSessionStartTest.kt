package org.siloserver.silo.common.player.external

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlinx.coroutines.runBlocking
import org.siloserver.silo.domain.player.BufferingQualityMode

class ZidooSessionStartTest {

    private val profileMode = BufferingQualityMode.ASK

    @Test
    fun aHandOffsStartIgnoresLearnedLimits() = runBlocking {
        val mode = ZidooSessionStart.handingOff {
            ZidooSessionStart.bufferingQualityMode { profileMode }
        }

        assertEquals(BufferingQualityMode.NEVER, mode)
    }

    @Test
    fun everyOtherStartKeepsTheProfilesMode() = runBlocking {
        ZidooSessionStart.handingOff { }

        assertEquals(profileMode, ZidooSessionStart.bufferingQualityMode { profileMode })
    }

    @Test
    fun aStartThatFailsStillRestoresTheProfilesMode() = runBlocking {
        runCatching { ZidooSessionStart.handingOff { error("network") } }

        assertEquals(profileMode, ZidooSessionStart.bufferingQualityMode { profileMode })
        assertFalse(ZidooSessionStart.isStarting())
    }

    @Test
    fun onlyTheHandOffsStartCountsAsHandingOff() = runBlocking {
        val during = ZidooSessionStart.handingOff { ZidooSessionStart.isStarting() }

        assertTrue(during)
        assertFalse(ZidooSessionStart.isStarting())
    }
}
