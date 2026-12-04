package org.siloserver.silo.common.player.external

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.coroutines.runBlocking
import org.siloserver.silo.domain.player.BufferingQualityMode

class ZidooSessionStartTest {

    private val profileMode = BufferingQualityMode.ASK

    @Test
    fun aHandOffsStartIgnoresLearnedLimits() = runBlocking {
        val mode = ZidooSessionStart.ignoringLearnedLimits {
            ZidooSessionStart.bufferingQualityMode { profileMode }
        }

        assertEquals(BufferingQualityMode.NEVER, mode)
    }

    @Test
    fun everyOtherStartKeepsTheProfilesMode() = runBlocking {
        ZidooSessionStart.ignoringLearnedLimits { }

        assertEquals(profileMode, ZidooSessionStart.bufferingQualityMode { profileMode })
    }

    @Test
    fun aStartThatFailsStillRestoresTheProfilesMode() = runBlocking {
        runCatching { ZidooSessionStart.ignoringLearnedLimits { error("network") } }

        assertEquals(profileMode, ZidooSessionStart.bufferingQualityMode { profileMode })
    }
}
