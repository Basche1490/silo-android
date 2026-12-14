package org.siloserver.silo.tv.profiles

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import org.siloserver.silo.model.server.AccountEntry
import org.siloserver.silo.model.server.CachedProfile

/** [zidoo-fork] Which account and profile a launcher link that names its server opens. */
class TvLinkAccountTest {

    private val home = AccountEntry(
        localAccountId = "home-acct",
        serverId = "home",
        profileId = "1",
        cachedProfiles = listOf(CachedProfile("1", "Sam"), CachedProfile("3", "Kids", hasPin = true)),
        lastUsedAtEpochMs = 20,
    )
    private val friend = AccountEntry(
        localAccountId = "friend-acct",
        serverId = "friend",
        profileId = "21",
        cachedProfiles = listOf(CachedProfile("21", "Sam B.", hasPin = true), CachedProfile("22", "Guest")),
        lastUsedAtEpochMs = 10,
    )
    private val accounts = listOf(home, friend)

    private fun step(
        profile: String?,
        servers: Set<String>,
        active: String? = "home-acct",
        current: String? = "1",
        chosen: Boolean = false,
        saved: List<AccountEntry> = accounts,
    ) = tvLinkAccountStep(TvLinkTarget("id", "https://x", profile), servers, saved, active, current, chosen)

    @Test
    fun parsesOnlyLinksThatNameAServer() {
        assertNull(parseTvLinkTarget { if (it == "type") "movie" else null })
        assertEquals(
            TvLinkTarget("dep-1", null, "21"),
            parseTvLinkTarget(mapOf("server" to " dep-1 ", "profile" to "21", "serverUrl" to " ")::get),
        )
    }

    @Test
    fun theAccountAndProfileInUseNeedNothing() {
        assertEquals(TvLinkAccountStep.Ready, step(profile = "1", servers = setOf("home")))
    }

    @Test
    fun anotherServersRememberedProfileOpensWithoutThePicker() {
        assertEquals(TvLinkAccountStep.Switch(friend, "21", ask = false), step(profile = "21", servers = setOf("friend")))
    }

    @Test
    fun aProfileWithoutPinOpensDirectly() {
        assertEquals(TvLinkAccountStep.Switch(friend, "22", ask = false), step(profile = "22", servers = setOf("friend")))
    }

    @Test
    fun aPinProfileTheAccountDoesNotHoldAsksThePicker() {
        assertEquals(TvLinkAccountStep.Switch(home, "3", ask = true), step(profile = "3", servers = setOf("home")))
    }

    @Test
    fun afterThePickerTheChoiceStands() {
        assertEquals(TvLinkAccountStep.Ready, step(profile = "3", servers = setOf("home"), current = "1", chosen = true))
        assertEquals(TvLinkAccountStep.Declined, step(profile = "21", servers = setOf("friend"), chosen = true))
    }

    @Test
    fun noSignedInAccountOnTheServerIsReported() {
        assertEquals(TvLinkAccountStep.NoAccount(expired = false), step(profile = "1", servers = setOf("elsewhere")))
        assertEquals(
            TvLinkAccountStep.NoAccount(expired = true),
            step(profile = "21", servers = setOf("friend"), saved = listOf(home, friend.copy(needsSignIn = true))),
        )
    }

    @Test
    fun aProfileNoAccountListsKeepsTheAccountsOwn() {
        assertEquals(TvLinkAccountStep.Ready, step(profile = "99", servers = setOf("home")))
        assertEquals(TvLinkAccountStep.Switch(friend, "21", ask = false), step(profile = "99", servers = setOf("friend")))
    }
}
