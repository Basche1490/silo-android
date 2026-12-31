package org.siloserver.silo.tv.ui.screens.player.external

import android.content.Context
import java.io.File
import kotlinx.coroutines.flow.first
import org.koin.android.ext.koin.androidContext
import org.koin.core.qualifier.named
import org.koin.dsl.module
import org.siloserver.silo.common.di.PLAYER_TRANSPORT_OKHTTP_QUALIFIER
import org.siloserver.silo.common.player.external.ExternalPlayerSettings
import org.siloserver.silo.common.player.external.HttpZidooPlayerApi
import org.siloserver.silo.common.player.external.ZidooHandoffLog
import org.siloserver.silo.common.player.external.ZidooPlayerApi
import org.siloserver.silo.common.profiles.ProfileAwayTracker
import org.siloserver.silo.common.settings.PlayerSettingsStore
import org.siloserver.silo.model.feature.ShuffleFeatureStore

/**
 * Dependency wiring for Settings → External Player (Zidoo via PlexToZidoo).
 * Kept in its own module, included from `androidTvModule`, so the fork touches
 * as little of Silo's own wiring as possible.
 */
val externalPlayerTvModule = module {
    // Device-local, never synced.
    single {
        val prefs = androidContext().getSharedPreferences(ExternalPlayerSettings.PREFS_NAME, Context.MODE_PRIVATE)
        ExternalPlayerSettings(
            object : ExternalPlayerSettings.Storage {
                override fun read(key: String): Boolean? =
                    if (prefs.contains(key)) prefs.getBoolean(key, false) else null

                override fun write(key: String, value: Boolean) {
                    prefs.edit().putBoolean(key, value).apply()
                }

                override fun readInt(key: String): Int? =
                    if (prefs.contains(key)) prefs.getInt(key, 0) else null

                override fun writeInt(key: String, value: Int) {
                    prefs.edit().putInt(key, value).apply()
                }
            },
        )
    }
    single<ZidooPlayerApi> { HttpZidooPlayerApi() }
    // Created when Silo starts, so it records a crash, and Silo starting again
    // after a hand-off, even before anything else asks for it.
    single(createdAtStart = true) {
        ZidooHandoffLog(File(androidContext().filesDir, "zidoo-handoff.log")).also { log ->
            log.recordCrashes()
            log.add("Silo started")
        }
    }
    single { ZidooStartParams(detector = get(), playerSettings = get()) }
    single {
        val startParams = get<ZidooStartParams>()
        val playerSettings = get<PlayerSettingsStore>()
        ZidooHandoffCoordinator(
            appContext = androidContext(),
            starter = get(named("tvVideoPlaybackStarter")),
            sessionLifecycle = get(),
            sessionManager = get(),
            settings = get(),
            zidoo = get(),
            catalogRepository = get(),
            // Plan for the Zidoo player, so the server sends the file untouched
            // instead of converting it for Silo's own player.
            zidooStartParams = startParams::forRequest,
            // Zidoo playback is playback on another screen: tell the profile
            // tracker when it pauses, resumes or ends, as the phone does for Cast.
            onPlaybackActivityChanged = { get<ProfileAwayTracker>().onRemotePlaybackChanged() },
            // The relay connects as Silo's own video player does.
            relayClient = get(PLAYER_TRANSPORT_OKHTTP_QUALIFIER),
            handoffLog = get(),
            // Shuffle picks: Up Next offers the shuffle's next random pick.
            shufflePlayback = get<ShuffleFeatureStore>()::playback,
            // Up Next opens past Settings → Playback → Show Next Up's point, as in Silo's own player.
            nextUpPromptSeconds = { playerSettings.nextUpPromptSecondsFlow.first() },
            // Next episode Off offers no next episode, as in Silo's own player.
            nextUpEnabled = { playerSettings.nextUpEnabledFlow.first() },
        )
    }
}
