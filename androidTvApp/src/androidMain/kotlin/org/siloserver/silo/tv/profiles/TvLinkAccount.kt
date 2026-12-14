package org.siloserver.silo.tv.profiles

import kotlinx.coroutines.CancellationException
import org.siloserver.silo.model.server.AccountEntry
import org.siloserver.silo.model.server.ServerEntry
import org.siloserver.silo.network.AndroidServerRegistry
import org.siloserver.silo.network.ServerRegistry
import org.siloserver.silo.network.TokenManager
import org.siloserver.silo.repository.AuthRepository
import org.siloserver.silo.repository.ProfileCommitResult
import org.siloserver.silo.repository.ProfileRepository
import org.siloserver.silo.repository.ServerIdentityRepository
import org.siloserver.silo.tv.watchnext.WatchNextSeeder

/**
 * The server and profile a launcher link names. A home-screen launcher that
 * shows titles from several Silo servers adds them to `silo://item` and
 * `silo://play` links: `server` is the deployment id from
 * `GET /api/v2/system/identity`, `serverUrl` the address it used and
 * `profile` the Silo profile id on that server. A link without them opens on
 * the account in use, as before.
 */
internal data class TvLinkTarget(
    val serverId: String?,
    val serverUrl: String?,
    val profileId: String?,
)

internal fun parseTvLinkTarget(param: (String) -> String?): TvLinkTarget? {
    fun read(name: String) = param(name)?.trim()?.takeIf { it.isNotEmpty() }
    val serverId = read("server")
    val serverUrl = read("serverUrl")
    if (serverId == null && serverUrl == null) return null
    return TvLinkTarget(serverId, serverUrl, read("profile"))
}

/** What opening a link's account asks of this TV. */
internal sealed interface TvLinkAccountStep {
    /** The account and profile in use are the link's. */
    data object Ready : TvLinkAccountStep

    /** No account is signed in on the link's server; [expired]: one is saved but must sign in again. */
    data class NoAccount(val expired: Boolean) : TvLinkAccountStep

    /** The picker already asked for this link and another account was chosen there: leave the link. */
    data object Declined : TvLinkAccountStep

    /**
     * Open [account] with [profileId]. [ask]: the profile needs its PIN (or
     * the account remembers none), so the picker chooses.
     */
    data class Switch(val account: AccountEntry, val profileId: String?, val ask: Boolean) : TvLinkAccountStep
}

/**
 * The saved servers a link's target names: by deployment identity first, then
 * by address among servers with no other identity on record.
 */
internal suspend fun tvLinkServerIds(
    target: TvLinkTarget,
    entries: List<ServerEntry>,
    identities: ServerIdentityRepository,
): Set<String> {
    val byIdentity = target.serverId?.let { identities.entriesFor(it, entries) }.orEmpty()
    if (byIdentity.isNotEmpty()) return byIdentity.mapTo(HashSet()) { it.id }
    val url = target.serverUrl?.let(AndroidServerRegistry::normalizeUrl) ?: return emptySet()
    return entries
        .filter { target.serverId == null || it.verifiedServerId.isNullOrBlank() }
        .filter { AndroidServerRegistry.normalizeUrl(it.url) == url }
        .mapTo(HashSet()) { it.id }
}

/**
 * Which account on [serverIds] opens the link, and whether its profile needs
 * the picker. The account that lists the link's profile wins, the one in use
 * first. A profile opens directly where the account still holds it with its
 * PIN proof, or where it has no PIN. [profileChosen]: the picker already
 * asked for this link, so the profile chosen there stands.
 */
internal fun tvLinkAccountStep(
    target: TvLinkTarget,
    serverIds: Set<String>,
    accounts: List<AccountEntry>,
    activeAccountId: String?,
    currentProfileId: String?,
    profileChosen: Boolean,
): TvLinkAccountStep {
    val onServer = accounts.filter { it.serverId in serverIds }
    val signedIn = onServer.filter { !it.needsSignIn }
    if (signedIn.isEmpty()) return TvLinkAccountStep.NoAccount(expired = onServer.isNotEmpty())
    val wanted = target.profileId
    val holders = if (wanted == null) {
        emptyList()
    } else {
        signedIn.filter { account -> account.profileId == wanted || account.cachedProfiles.any { it.id == wanted } }
    }
    val pool = holders.ifEmpty { signedIn }
    val account = pool.firstOrNull { it.localAccountId == activeAccountId } ?: pool.maxBy { it.lastUsedAtEpochMs }
    val active = account.localAccountId == activeAccountId
    if (profileChosen) return if (active) TvLinkAccountStep.Ready else TvLinkAccountStep.Declined
    // A profile the account does not list is not asked for: its own stands.
    val profile = wanted?.takeIf { holders.isNotEmpty() }
    if (active && (profile == null || profile == currentProfileId)) return TvLinkAccountStep.Ready
    val opening = profile ?: account.profileId
    val remembered = !active && opening != null && account.profileId == opening
    val withoutPin = account.cachedProfiles.firstOrNull { it.id == opening }?.hasPin == false
    return TvLinkAccountStep.Switch(account, opening, ask = opening == null || !(remembered || withoutPin))
}

/**
 * Carries out [step]: the departing profile's caches go first, then the
 * account opens, then its profile, or none when the picker must ask. Watch
 * Next is seeded for a profile opened here; the picker seeds its own.
 * False when the account or profile could not be opened.
 */
internal suspend fun openTvLinkAccount(
    step: TvLinkAccountStep.Switch,
    registry: ServerRegistry,
    tokenManager: TokenManager,
    authRepository: AuthRepository,
    profileRepository: ProfileRepository,
    profileReset: TvActiveProfileReset,
    watchNextSeeder: WatchNextSeeder,
): Boolean {
    val account = step.account
    try {
        profileReset.clearProfileCaches()
        if (registry.activeAccountId.value != account.localAccountId) {
            authRepository.switchToAccount(account.serverId, account.localAccountId)
            if (registry.activeAccountId.value != account.localAccountId) return false
        }
        if (step.ask) {
            profileReset.clearActiveProfile()
            return true
        }
        val profile = step.profileId
        if (profile != null && tokenManager.getProfileId() != profile) {
            if (profileRepository.selectProfile(profile) != ProfileCommitResult.Committed) return false
        }
        watchNextSeeder.seedNow()
        watchNextSeeder.enqueuePeriodic()
        return true
    } catch (e: CancellationException) {
        throw e
    } catch (_: Exception) {
        return false
    }
}
