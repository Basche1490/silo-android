package org.siloserver.silo.tv.ui.screens.player

import android.app.Application
import androidx.test.core.app.ApplicationProvider
import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.*
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.http.*
import io.ktor.serialization.kotlinx.json.json
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.*
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlin.test.*
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.siloserver.silo.common.network.*
import org.siloserver.silo.common.player.*
import org.siloserver.silo.common.player.external.ZidooPlayerCapabilities
import org.siloserver.silo.common.player.external.ZidooSessionStart
import org.siloserver.silo.common.player.video.*
import org.siloserver.silo.network.*
import org.siloserver.silo.network.api.*
import org.siloserver.silo.network.apiv2.*
import org.siloserver.silo.repository.*
import org.siloserver.silo.repository.port.NoOpUserItemStatePort
import org.siloserver.silo.libass.LibassBridge
import org.siloserver.silo.model.playback.HEADER_AUTHENTICATED_MEDIA_V1_FEATURE
import org.siloserver.silo.model.profile.Profile
import org.siloserver.silo.tv.testing.FakePlayerSettingsStore

/**
 * [zidoo-fork] The start a Zidoo hand-off sends, through Silo's own TV starter
 * and the `[zidoo-fork]` edit in it: the Zidoo player's capabilities, and no
 * header-authenticated media (so no Silo Direct). Silo changes the starter
 * often; this fails if the edit stops taking effect.
 */
@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = Application::class)
class ZidooHandoffStartTest {

    @Test fun aHandOffStartIsPlannedForTheZidooPlayerWithoutHeaderAuthenticatedMedia() = runTest {
        val body = startBody(handOff = true)
        val capabilities = body.getValue("client_capabilities").jsonObject
        val original = body.getValue("client_playback_context").jsonObject
            .getValue("deliveries").jsonObject.getValue("original_http").jsonObject

        assertEquals("declared", capabilities.getValue("video_evidence").jsonPrimitive.content)
        assertTrue("m2ts" in capabilities.strings("containers"))
        assertTrue("vc1" in capabilities.strings("codecs_video"))
        assertTrue(ZidooPlayerCapabilities.CLIENT_MANAGED_DYNAMIC_RANGE_V1_CLAIM in original.strings("validated_claims"))
        assertFalse(HEADER_AUTHENTICATED_MEDIA_V1_FEATURE in body.strings("client_features"))
        assertFalse(ZidooSessionStart.isStarting())
    }

    @Test fun anOrdinaryStartKeepsSilosOwnCapabilitiesAndHeaderAuthenticatedMedia() = runTest {
        val body = startBody(handOff = false)
        val capabilities = body.getValue("client_capabilities").jsonObject

        assertEquals("exact", capabilities.getValue("video_evidence").jsonPrimitive.content)
        assertTrue(HEADER_AUTHENTICATED_MEDIA_V1_FEATURE in body.strings("client_features"))
    }

    private fun JsonObject.strings(name: String): List<String> =
        get(name)?.jsonArray?.map { it.jsonPrimitive.content }.orEmpty()

    /** The body of the start the TV starter sends for a plain movie play. */
    private suspend fun TestScope.startBody(handOff: Boolean): JsonObject {
        val tokens = FakeTokenManager()
        var sent: JsonObject? = null
        val client = HttpClient(MockEngine(MockEngineConfig().apply {
            dispatcher = StandardTestDispatcher(testScheduler)
            addHandler { req ->
                val path = req.url.encodedPath
                var status = HttpStatusCode.OK
                val body = when {
                    path == "/api/v2/playback/capabilities" ->
                        """{"installation_id":"11111111-1111-4111-8111-111111111111","revision":"1","state":"available","allowed":true,"protocol_versions":[3],"features":["sequenced_progress_v1","$HEADER_AUTHENTICATED_MEDIA_V1_FEATURE"],"deliveries":["original_http"]}"""
                    path == "/api/v2/account/me" -> """{"id":"account-1","username":"test","email":"","role":"user"}"""
                    path == "/api/v2/watch/item" ->
                        """{"content_id":"item","type":"movie","title":"Title","versions":[{"file_id":"41","duration_seconds":120}]}"""
                    path == "/api/v2/playback/start" -> {
                        sent = SiloJson.parseToJsonElement(req.body.toByteArray().decodeToString()).jsonObject
                        status = HttpStatusCode.Created
                        """{"protocol_version":3,"server_features":["playback_plan_v3","neutral_playback_v3_contract_v1","sequenced_progress_v1"],"outcome":"playable","session_id":"allocated","playback_plan":{"plan_id":"plan","plan_attempt_key":"key","session_id":"allocated","delivery":"original_http","stream":{"url":"https://silo.test/stream/allocated","protocol":"http_progressive"},"decision_reason":"direct","requested_media_file_id":"41","effective_media_file_id":"41"}}"""
                    }
                    path == "/api/v2/playback/route-events" -> {
                        status = HttpStatusCode.Accepted
                        val event = SiloJson.parseToJsonElement(req.body.toByteArray().decodeToString()).jsonObject
                        """{"event_id":${event["event_id"]},"outcome":"accepted"}"""
                    }
                    req.method == HttpMethod.Delete && path == "/api/v2/playback/allocated" -> {
                        val stop = SiloJson.parseToJsonElement(req.body.toByteArray().decodeToString()).jsonObject
                        """{"stop_id":${stop["stop_id"]},"outcome":"stopped"}"""
                    }
                    // Only the start body is checked here; anything else the start reads is absent.
                    else -> { status = HttpStatusCode.NotFound; "{}" }
                }
                respond(body, status, headersOf(HttpHeaders.ContentType, "application/json"))
            }
        })) { install(ContentNegotiation) { json(SiloJson) } }
        try {
            val authorities = object : DurableLoginAuthorityProvider {
                override suspend fun snapshotDurableLoginAuthority() = tokens.metadataOwner?.let { DurableLoginAuthority("login-1", it) }
            }
            val sequenced = SequencedPlayback(PlaybackV2Api(client, ApiV2Gate.Unrestricted), tokens, authorities, StartupPlaybackJournal()) {
                java.util.UUID.randomUUID().toString()
            }
            val manager = PlaybackSessionManager(PlaybackRepository(sequenced), tokens)
            val lifecycle = PlaybackSessionLifecycle(manager, HealthApi(client), PersonalDataRepository(PersonalDataApi(client)), backgroundScope)
            val profiles = object : ProfileRepository(ProfileApi(client, ApiV2Gate.Unrestricted), tokens) {
                override suspend fun getActiveProfileId() = "profile"
                override suspend fun listProfiles(): ApiResult<List<Profile>> = ApiResult.Success(listOf(Profile(id = "profile", name = "Profile")))
            }
            val context = ApplicationProvider.getApplicationContext<Application>()
            val starter = TvVideoPlaybackStarter(
                CatalogRepository(CatalogApi(client, watchDetail = WatchDetailV2Api(client, tokens, ApiV2Gate.Unrestricted))), manager, profiles,
                PlaybackCapabilityDetector(context, AudioCapabilityManager(context), LibassBridge(false), SiloClientBuildIdentity(buildNumber = "5", channel = "release")),
                FakePlayerSettingsStore(), lifecycle,
                ServerReachabilityMonitor(ApiV2Probe(client)::probeFresh, backgroundScope, { null }), NoOpUserItemStatePort,
            )
            val request = VideoPlaybackStartRequest(contentId = "item", preferredFileId = 41, roomId = null, resumePositionOverride = null)
            if (handOff) ZidooSessionStart.handingOff { starter.start(request) } else starter.start(request)
        } finally {
            client.close()
        }
        return assertNotNull(sent, "The starter sent no playback start")
    }
}
