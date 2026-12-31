# Updating the Zidoo fork from Silo

This fork is Silo's Android TV app plus External Player support (playing in
the Zidoo player through PlexToZidoo). This page explains how to bring in new
Silo releases without losing that support, and what to ask Claude when you
want help. The feature itself is described in
[zidoo-external-player.md](zidoo-external-player.md).

**Most updates need nothing from you.** On the 1st of every month the
**Zidoo TV APK** workflow merges the newest Silo code, runs the External Player
tests, builds the APK and publishes it at the same Downloader address:

    https://github.com/Basche1490/silo-android/releases/latest/download/silo-tv-zidoo.apk

You only need to step in when a run fails.

## Rules that keep Zidoo support

- Work only in **Basche1490/silo-android**, on its **main** branch. Never push
  to Silo-Server/silo-android and never open a pull request there.
- **Never press "Discard commits"** when GitHub's **Sync fork** offers it. It
  replaces your branch with Silo's and deletes every Zidoo change.
- Keep every line marked `[zidoo-fork]` and every file listed under
  [What the fork adds](#what-the-fork-adds). When Silo changes the same lines,
  keep Silo's change *and* the `[zidoo-fork]` lines.
- Leave `.github/zidoo-debug.keystore` as it is. A different key makes the new
  APK refuse to install over the old one.
- Keep the application ID `org.siloserver.silo` and never ship a lower
  versionCode than the installed app. The workflow checks both.

## Getting updates

| You want to | Do this |
| --- | --- |
| Wait for the monthly build | Nothing. Install from the Downloader address when you like. |
| Build with the newest Silo code now | **Actions → Zidoo TV APK → Run workflow**. Takes about 15 minutes. |
| Build only the fork's own code | **Run workflow** with **Merge the newest Silo code into the build** unticked. Use it to try a fork fix without also bringing in Silo changes nobody has checked yet. |
| Bring the fork's own code up to date | **Sync fork → Update branch** on the fork's main page. This also starts a build. |
| Get a fix or a new feature | Ask Claude with the prompt under [Asking Claude for a fix or a new feature](#asking-claude-for-a-fix-or-a-new-feature). |
| Delete old releases | On the fork's **Releases** page, open an old release and press **Delete**. Never delete the one marked **Latest**: the Downloader address serves it. |

The workflow merges Silo into a temporary copy, so the APK has the newest
Silo code but the fork's branch only changes when you sync it or someone
pushes. The further the branch falls behind, the bigger the merge when it
finally happens, so bring the branch up to date every month or so: press
**Sync fork**, or ask Claude with the prompt under
[Option A](#option-a-ask-claude-to-do-it-recommended).

A clean build does not prove the Zidoo behaves as before. Silo sometimes
changes how playback works without breaking the build; this happened when
Silo retired Original quality. After each update, run the
[checks on the Zidoo](#after-an-update-check-on-the-zidoo).

## When a run fails

Open the failed run (**Actions → Zidoo TV APK**) and see which step failed:

| Failed step | What it means | What to do |
| --- | --- | --- |
| **Report a clash with upstream Silo** | Silo changed lines the fork also changed. The run summary lists the files, and an issue opens if the fork has issues turned on. | Resolve the clash (below). |
| **Run the fork's unit tests** or **Build the TV APK** | The merge worked, but Silo changed code the fork uses, for example renamed a function. | Adapt the fork code. Ask Claude (option A). |
| **Pick the version to stamp** | Silo changed how it tags releases. | Ask Claude to update that step. |
| **Check the APK is signed…** or **Check the APK's version…** | The APK would not install over the current one, so it was not released. | Ask Claude. Do not change the key. |

A failed run publishes nothing, so the APK on the Downloader address stays the
last good one.

**No run started at all.** If a push, **Sync fork** or the 1st of the month
passes without a new **Zidoo TV APK** run, GitHub Actions is probably off for
the fork. Open **Settings → Actions → General**, choose **Allow all actions and
reusable workflows** and save, then **Actions → Zidoo TV APK → Run workflow**.
Turning Actions on does not build earlier pushes by itself. GitHub pauses a
public repository's scheduled workflows after 60 days without activity; each
run resets that timer (its first step, **Keep the monthly schedule active**),
but if the **Actions** tab ever says the workflow was disabled, re-enable it
there.

## Fixing it

### Option A: ask Claude to do it (recommended)

Use this for a routine update as well as a failed run. It needs a Claude
that can work on GitHub for you: Claude Code on the web (claude.ai/code) or
in the desktop app, with **Basche1490/silo-android** selected as the
repository. Start a new session and paste the prompt below as it is. It
needs no earlier chat history: the guide it points to holds the rest.

```
Please update my Silo Android TV fork, github.com/Basche1490/silo-android, with the newest code from github.com/Silo-Server/silo-android (main branch).

Rules: only push to my fork's main branch, even if this session was set up with a different working branch. Never push to Silo-Server/silo-android and never open a pull request there. Don't change .github/zidoo-debug.keystore or the application ID.

My fork adds Zidoo external-player support: playing in the Zidoo player through PlexToZidoo, with Silo tracking resume progress, auto-skipping every intro and credits range, Up Next with a countdown (including "Up Next at Random" for shuffles), streaming through Silo's relay (with a Direct Stream Link option), and Fit Interface to TV for the Zidoo's screen density. I want the app to stay as close to stock Silo as possible, with the Zidoo support on top. First read docs/zidoo-updating.md and docs/zidoo-external-player.md in my fork; they list every file the fork adds, every [zidoo-fork] edit to Silo's own files, the Silo code the fork depends on, and the behaviour the fork must keep.

Please:
1. Merge Silo-Server/silo-android main into my fork's main. Resolve any conflicts keeping both Silo's change and every [zidoo-fork] edit. Afterwards every [zidoo-fork] edit the guide lists must still be there. Don't add new edits to Silo's files unless a feature needs one.
2. Check what Silo changed in the code the fork depends on. Adapt the fork's files so they still build and behave as before, including changes that build cleanly but alter playback, such as quality, bandwidth limits, network routing, sessions, intro and credits markers, Up Next or settings. Keep every point under "Behaviour the fork must keep"; it also records fixes that were tried and failed, such as for theme music, so don't repeat them. Where Silo changed how its own player does the same thing, follow Silo. Update the two docs if you add or change a [zidoo-fork] edit, a dependency or a behaviour.
3. Run the External Player unit tests. If your environment can't build Android, run the ones the guide's "Testing without the Android SDK" section describes, and say which ran. Push to main and wait for the "Zidoo TV APK" GitHub Action to pass. If no run starts within a few minutes, check whether GitHub Actions is turned off for my fork, tell me how to turn it on, and then start the workflow manually.
4. From the run's log, confirm the APK is a non-debuggable release build signed with my fork's key, and that its versionCode is no lower than the previous release's, so it installs over my current app. Confirm the new release is marked Latest.
5. Tell me in plain language what changed in Silo, what you changed in the fork, and what I should test on the Zidoo. If I then report a title that doesn't play, ask me for a photo of Settings → External Player → Hand-off Log before changing anything.
```

### Option B: fix it with a Claude chat that can't reach GitHub

Use this in a normal chat where Claude can't run commands or push. You make
the changes on GitHub's website and paste what Claude asks for. Paste:

```
I have a fork of the Silo Android TV app at github.com/Basche1490/silo-android that adds Zidoo external-player support. Every fork edit to Silo's own files is marked [zidoo-fork], and docs/zidoo-updating.md in the fork lists what the fork adds. Its "Zidoo TV APK" GitHub Action merges the newest code from github.com/Silo-Server/silo-android every month, and it just failed at this step: [paste the failed step's name]. The run summary says: [paste the summary or the error lines].

Walk me through fixing it step by step using only GitHub's website. I'll paste each conflicting section or error as you ask. For each conflict, tell me exactly what the result should be, keeping both Silo's change and every [zidoo-fork] line. Never have me press "Discard commits", push to Silo-Server/silo-android, or open a pull request there. Afterwards, tell me how to run the Zidoo TV APK action and confirm it passed.
```

On GitHub's website a clash is resolved roughly like this:

1. On the fork's main page press **Sync fork**. With a clash, GitHub offers
   to open a pull request instead of updating. Press **Open pull request**,
   never **Discard commits**.
2. Check the pull request goes **into Basche1490/silo-android main** (the
   "base repository"). If it says Silo-Server, change it before creating.
3. In the pull request press **Resolve conflicts**. For each conflict, edit
   the text so it keeps Silo's new lines and the `[zidoo-fork]` lines, then
   delete the `<<<<<<<`, `=======` and `>>>>>>>` markers.
4. Press **Mark as resolved**, then **Commit merge**, then **Merge pull
   request**. The merge starts a new Zidoo TV APK build.

If GitHub says the conflicts are too complex to resolve on the web, use option
A or C.

### Option C: fix it yourself with git

On a computer with git:

    git clone https://github.com/Basche1490/silo-android && cd silo-android
    git remote add upstream https://github.com/Silo-Server/silo-android.git
    git fetch upstream
    git merge upstream/main
    # Resolve each file git lists, keeping Silo's change and the [zidoo-fork] lines.
    git grep -n "\[zidoo-fork\]"    # should still list all the edits below
    git commit
    git push origin main

## Asking Claude for a fix or a new feature

For anything other than bringing in Silo's updates, such as something that
misbehaves on the Zidoo or a feature you'd like, start a new Claude Code
session on **Basche1490/silo-android** as for Option A and paste this, with
your description in the brackets. It builds only the fork's own code, so a
fix never brings in Silo changes nobody has checked yet.

```
Please make a change to my Silo Android TV fork, github.com/Basche1490/silo-android: [describe what you see on the Zidoo, or the feature you want].

Rules: only push to my fork's main branch, even if this session was set up with a different working branch. Never push to Silo-Server/silo-android and never open a pull request there. Don't change .github/zidoo-debug.keystore or the application ID. Keep the app as close to stock Silo as possible: put the change in the fork's own files where you can, and don't add new edits to Silo's files unless the change needs one. Where Silo's own player already does the same thing, follow it.

First read docs/zidoo-updating.md and docs/zidoo-external-player.md in my fork. Check "Behaviour the fork must keep" before changing anything: it records what each fix was for and what was tried and failed. For a playback problem, ask me for a photo of Settings → External Player → Hand-off Log first.

When the change is ready: run the External Player unit tests (the guide's "Testing without the Android SDK" section says how if your environment can't build Android), push to main with [skip ci] in the commit message, then start the "Zidoo TV APK" workflow by hand with "Merge the newest Silo code into the build" unticked. Confirm from the run's log that the APK is a non-debuggable release build signed with my fork's key, that its versionCode is no lower than the previous release's, and that the new release is marked Latest. Update the two docs if the change adds or alters behaviour. Then tell me in plain language what you changed and what to test on the Zidoo.
```

## What the fork adds

### New files

These exist only in the fork, so Silo's updates never clash with them. Keep
them all.

| Part | Files |
| --- | --- |
| PlexToZidoo launch, Zidoo control API, playback monitor, skips, Up Next end rule, viewer pauses and seeks, learned-limit opt-out, track mapping, stream relay, capabilities, settings | `android-shared/src/androidMain/kotlin/org/siloserver/silo/common/player/external/` |
| Their unit tests | `android-shared/src/androidUnitTest/kotlin/org/siloserver/silo/common/player/external/` |
| Hand-off, foreground service, screens, Up Next, settings group, interface scale, wiring | `androidTvApp/src/androidMain/kotlin/org/siloserver/silo/tv/ui/screens/player/external/` |
| Build and release workflow, signing key | `.github/workflows/zidoo-tv-apk.yml`, `.github/zidoo-debug.keystore` |
| Test of a hand-off's start through Silo's TV starter | `androidTvApp/src/androidUnitTest/kotlin/org/siloserver/silo/tv/ui/screens/player/ZidooHandoffStartTest.kt` |
| Launcher links that name their server and profile, and its test | `androidTvApp/src/androidMain/kotlin/org/siloserver/silo/tv/profiles/TvLinkAccount.kt`, `androidTvApp/src/androidUnitTest/kotlin/org/siloserver/silo/tv/profiles/TvLinkAccountTest.kt` |
| Documentation | `docs/zidoo-external-player.md`, `docs/zidoo-updating.md` |

### Edits to Silo's own files

These are the only places a clash can happen. Each edit is marked
`[zidoo-fork]`; after an update, `git grep -n "\[zidoo-fork\]"` should still
find all of them.

**`androidTvApp/src/androidMain/AndroidManifest.xml`**, before `<application`:

```xml
<!-- [zidoo-fork] External Player: lets Settings see whether PlexToZidoo is installed. -->
<queries>
    <package android:name="com.hpn789.plextozidoo" />
</queries>
```

and inside `<application>`, with the other services:

```xml
<!-- [zidoo-fork] External Player: keeps Silo alive while the Zidoo player
     plays, so resume progress and marker skips keep working. -->
<service
    android:name=".ui.screens.player.external.ZidooHandoffService"
    android:exported="false"
    android:foregroundServiceType="mediaPlayback" />
```

**`androidTvApp/src/androidMain/kotlin/org/siloserver/silo/tv/MainTvActivity.kt`**,
inside Silo's own `attachBaseContext`, after its `super.attachBaseContext(AppLocales.wrap(newBase))`:

```kotlin
// [zidoo-fork] Zidoo players report a low screen density, which shrinks the
// whole interface; lay it out at Android TV's standard size instead.
org.siloserver.silo.tv.ui.screens.player.external.TvInterfaceScale.overrideConfiguration(baseContext)
    ?.let(::applyOverrideConfiguration)
```

Until December 2026 the fork added its own `attachBaseContext`. Silo then
added one for its app language, and two overrides don't compile, so the
fork's lines now go inside Silo's. They read `baseContext`, the context
Silo's language wrapper made, and `TvInterfaceScale` repeats that context's
language in its override, because an activity's override does not build on
its base context's override (on Android 11 the language would otherwise be
lost).

**`androidTvApp/src/androidMain/kotlin/org/siloserver/silo/tv/di/AndroidTvModule.kt`**,
inside `val androidTvModule = module { … }`:

```kotlin
// [zidoo-fork] Settings → External Player (Zidoo via PlexToZidoo).
includes(org.siloserver.silo.tv.ui.screens.player.external.externalPlayerTvModule)
```

and as an argument where the module builds `ProfileAwayTracker(…)`:

```kotlin
// [zidoo-fork] Playback in the Zidoo player is playback on another screen.
isCasting = org.siloserver.silo.tv.ui.screens.player.external.ZidooHandoffCoordinator::isHandingOffNow,
```

**`android-shared/src/androidMain/kotlin/org/siloserver/silo/common/di/PlayerInfraModule.kt`**,
as the `bufferingQualityMode` argument where the module builds the video
`PlaybackSessionManager(…)` (the unqualified one, not the audiobook one in
`AndroidTvModule.kt`):

```kotlin
// [zidoo-fork] A Zidoo hand-off ignores bandwidth limits learned from Silo's own player.
bufferingQualityMode = { org.siloserver.silo.common.player.external.ZidooSessionStart.bufferingQualityMode { playerSettings.bufferingQualityModeFlow.first() } },
```

It wraps Silo's own value (`playerSettings.bufferingQualityModeFlow.first()`).
If Silo changes that value, keep Silo's new one inside the braces. Until
December 2026 this edit sat on the audiobook session manager in
`AndroidTvModule.kt`, where it never reached a video start.

**`androidTvApp/src/androidMain/kotlin/org/siloserver/silo/tv/ui/screens/player/TvVideoPlaybackStarter.kt`**,
in `start`, where Silo works out the capabilities and playback context it
sends:

```kotlin
// [zidoo-fork] A Zidoo hand-off is planned for the Zidoo player (see ZidooSessionStart).
val playbackContext = capabilityDetector.detectPlaybackContext(…)
    .let(org.siloserver.silo.common.player.external.ZidooPlayerCapabilities::playbackContextForHandOff)
val capabilities = org.siloserver.silo.common.player.external.ZidooPlayerCapabilities.capabilitiesForHandOff(precomputedCapabilities)
    ?: precomputedCapabilities.forVideoSource(version)
```

and as the `headerAuthenticatedMedia` argument of the `startVideoSessionV3(`
call:

```kotlin
// [zidoo-fork] Like Cast, a hand-off keeps signed stream addresses and never asks Silo Direct.
headerAuthenticatedMedia = !org.siloserver.silo.common.player.external.ZidooSessionStart.isStarting(),
```

While a hand-off starts, the first lines widen Silo's own detection to the
Zidoo player's (`ZidooPlayerCapabilities`); every other start gets Silo's
values unchanged. Until December 2026 the hand-off passed the Zidoo player's
capabilities in `recoveryStartParams`, and the starter used them. Silo then
made the starter detect capabilities afresh on every start, so this edit puts
them back for a hand-off only. Without the second edit, Silo would plan the
hand-off on Silo Direct, whose addresses play only inside Silo (see
[Behaviour the fork must keep](#behaviour-the-fork-must-keep)). If Silo
changes these lines, keep Silo's new detection call in front of
`.let(…playbackContextForHandOff)`, Silo's new capabilities after `?:`, and
Silo's new value behind the `!isStarting()` check. `ZidooHandoffStartTest`
runs the real starter and fails if the edit stops taking effect.

**`shared/src/androidMain/kotlin/org/siloserver/silo/network/SecureSharedPrefs.kt`**,
in `createSecureSharedPrefs`, ahead of Silo's own code, which moved into
`openSecurePrefs`:

```kotlin
// [zidoo-fork] A lost or corrupt Keystore key ... start signed out.
repeat(3) { attempt -> if (attempt > 0) Thread.sleep(500); try { return openSecurePrefs(appContext) } catch (e: Exception) { failure = e } }
Log.w("SecureSharedPrefs", "Saved sign-ins could not be opened; clearing them", failure)
appContext.deleteSharedPreferences(SECURE_PREFS_NAME)
// then delete MasterKey.DEFAULT_MASTER_KEY_ALIAS from the AndroidKeyStore
return openSecurePrefs(appContext)
```

Without it, a Keystore key that Android lost or corrupted (some TV boxes after
a firmware update) crashes the app on every launch until its data is cleared.
With it, the app tries three times, half a second apart, in case the Keystore
was only busy, and then opens signed out: saved servers and sign-ins are gone
and have to be added again, and launcher links only match servers that are
saved. The wipe is logged as `SecureSharedPrefs` in the system log. If
Silo changes the body of `createSecureSharedPrefs`, keep Silo's new body inside
`openSecurePrefs` and keep the retry above it.

**`androidTvApp/src/androidMain/kotlin/org/siloserver/silo/tv/ui/navigation/TvAppNavigation.kt`**,
two imports:

```kotlin
import org.siloserver.silo.tv.ui.screens.player.external.ZidooHandoffArgs // [zidoo-fork]
import org.siloserver.silo.tv.ui.screens.player.external.handOffToZidooIfEnabled // [zidoo-fork]
```

and, in the `TvRoute.Player` destination, a block just before Silo's own
player is composed (before the `TvPlayerScreen(` call and the playback-display
binding that precedes it). It passes the destination's values (content id,
file, whether the viewer picked that version on the title page
(`versionChosen`), quality, resume position, tracks, room, cast launch, whether a phone's
Remote started it (`remoteStart = remoteStart != null`), shuffle, auto-advance
count) to `handOffToZidooIfEnabled`, returns from the destination
when it took over, and, for Up Next, opens the next episode's or shuffle
pick's `TvRoute.Player`, passing the shuffle id on (`onPlayNext`).
If a merge removed it, copy it back from the fork's version before the merge:
during a merge, `git show HEAD:androidTvApp/src/androidMain/kotlin/org/siloserver/silo/tv/ui/navigation/TvAppNavigation.kt`
prints it, and on GitHub the file's **History** shows it.

The same file also takes links from SJF Launcher, the owner's home-screen
launcher (see [Launcher links](zidoo-external-player.md#launcher-links)):

- five imports from `org.siloserver.silo.tv.profiles` (`TvLinkAccountStep`,
  `openTvLinkAccount`, `parseTvLinkTarget`, `tvLinkAccountStep`,
  `tvLinkServerIds`), each marked `// [zidoo-fork]`;
- near the top of `TvAppNavigation`, after `playbackLifecycle`, a block
  between `// [zidoo-fork]` and `// [zidoo-fork] end` that injects
  `ServerIdentityRepository` as `serverIdentities` and reads `LocalContext`
  as `deepLinkContext`;
- in the Watch Next deep-link `LaunchedEffect`, `var askedProfileFor: Uri? = null`
  after `val attempts = DeepLinkAttempts()`, and, right after `contentId` is read and before
  Silo's Watch Party check, a block between `// [zidoo-fork]` and
  `// [zidoo-fork] end` that opens the link's account through
  `tvLinkAccountStep` and `openTvLinkAccount`, then lands on Main (or the
  profile picker) with the link still queued;
- for Play from Start, `currentStartPosition = …` in the
  `tvPlaybackDeepLinkArrived(` call and
  `resumePositionSeconds = requested.startPositionSeconds` in the
  `tvPlayDestinationFor(` call, each under a `// [zidoo-fork]` comment.

**`androidTvApp/src/androidMain/kotlin/org/siloserver/silo/tv/ui/navigation/TvAudiobookRouting.kt`**,
for Play from Start: the `isExplicitStartOver` import, `startFromBeginning`
and `startPositionSeconds` on `TvPlaybackDeepLinkArgs`, its parse in
`parseTvPlaybackDeepLinkArgs` with the `START_FROM_BEGINNING` constant, and
the `currentStartPosition` parameter and start-over check in
`tvPlaybackDeepLinkArrived`. Each line is marked `[zidoo-fork]`; the unit
tests in `TvAudiobookRoutingTest.kt` cover them. Silo deleted its own tests
from that file in December 2026, so it now holds only the fork's two. If a
merge deletes it again, keep the fork's copy.

**`androidTvApp/src/androidMain/kotlin/org/siloserver/silo/tv/ui/screens/settings/TvSettingsScreen.kt`**,
one import:

```kotlin
import org.siloserver.silo.tv.ui.screens.player.external.TvExternalPlayerSettingsGroup // [zidoo-fork]
```

and one list item at the end of the General settings pane, after Silo's
Features group (Silo's December 2026 settings redesign removed the
Experimental group it used to sit above):

```kotlin
// [zidoo-fork] Settings → External Player (Zidoo via PlexToZidoo).
item { TvExternalPlayerSettingsGroup() }
```

### Silo code the fork depends on

A clean merge can still break the fork if Silo renames or reshapes code the
fork calls. The build step then fails with errors in the fork's files. These
are the dependencies to check:

- **Playback start:** `TvVideoPlaybackStarter` (Koin name
  `tvVideoPlaybackStarter`; its `capabilityDetector` calls and its
  `headerAuthenticatedMedia` argument, which the `[zidoo-fork]` edit there
  replaces for a hand-off), `VideoPlaybackStartRequest` (including
  `resumePositionOverride`) and
  `VideoPlaybackStartResult.Ready` (session id, file and versions, stream URL
  and headers, delivery and play method, `sourceStartPositionSeconds`, the
  `intro`, `credits`, `recap`, `preview` and `markerSegments` markers, series,
  season and episode numbers, access token).
- **Markers:** `MarkerTimeline.resolve`, `ranges(MarkerKind.Intro)` and
  `ranges(MarkerKind.Credits)`. Silo's own player reads markers through them,
  so the hand-off skips the same ranges. A server can list each kind more than
  once in `marker_segments`; the singular fields hold only the first.
- **Sessions and progress:** `PlaybackSessionLifecycle` (`reportPosition`,
  `stop`, `settlePendingPublicationIfCurrent`, `retireUnpublishedSession`, and
  `sessionEndedEvents`, whose `PlaybackSessionEnded` carries the session id
  and a `PlaybackServerEnd` (`ADMIN` or `PAUSED_TIMEOUT`) with its
  `exitNotice`) and `PlaybackSessionManager` (`getAccessToken`,
  `confirmVideoSessionPublication`, `rollbackUnpublishedVideoSession`,
  `abandonActiveVideoSessionIfCurrent`, and the video manager's
  `bufferingQualityMode` constructor parameter with
  `BufferingQualityMode.NEVER`, which `ZidooSessionStart` feeds). The TV
  starter sends `pausedTimeout = true`, so a hand-off's session, like Silo's
  own, can be ended by the server when it stays paused too long.
- **Quality:** `PLAYBACK_QUALITY_AUTO` as the way to ask for the source, and
  the starter's `preferredQualityOverride` and `playbackQualityIntent`.
- **Streaming:** `resolvePlaybackStreamUrl`, the server accepting the access
  token as `Authorization: Bearer` (the relay) and as a `token` query
  parameter on the stream address (Direct Stream Link), and, with Send
  Sign-in With Stream off, the server's signed stream address (`st=`) playing
  without either, as Silo's Cast plays it. The relay sends its
  requests through Silo's video player client (`PLAYER_TRANSPORT_OKHTTP_QUALIFIER`)
  and marks them for the local route as Silo's player does
  (`LocalRoutes.state`, `LocalRouteHeaders.MEDIA`, `httpOrigin`).
- **Capabilities:** `PlaybackCapabilityDetector` and the playback context
  models the server plans with (`ClientCodecCapabilities`,
  `ClientPlaybackContext`, the `original_http` delivery).
- **Silo Direct:** `SequencedPlayback` asks Silo Direct only for a start that
  carries `header_authenticated_media_v1`, which the TV starter adds when
  `headerAuthenticatedMedia` is true. Cast and audiobook starts leave it out
  and keep signed addresses; a hand-off does the same. If Silo starts asking
  Direct some other way, keep hand-offs off it.
- **Remote:** `TvRoute.Player`'s `remote_command` saved state and
  `remoteDevices.pendingStart`, which the navigation block reads to keep a
  phone's Remote on Silo's player.
- **Up Next:** `CatalogRepository.getEpisodes` and `getSeasons`,
  `nextEpisodeAfter`, `PlayerSettingsStore.autoPlayNextFlow`,
  `nextUpEnabledFlow` (Next episode Off, December 2026),
  `passOutThresholdFlow` and `nextUpPromptSecondsFlow`, and `TvRoute.Player`'s
  arguments. As in `TvPlayerViewModel`'s `skipAutomaticNextUp` and
  `autoPlayNextEnabled`, Next episode Off offers no next episode and stops
  every countdown; a shuffle still shows its next pick. `ZidooEndWatch` follows the rule in `TvPlayerViewModel` that
  offers Up Next when playback crosses Show Next Up's point,
  `NextUpPrompt.crossesPromptPoint` (since December 2026 credits markers no
  longer move it); if Silo changes that rule, follow it. The still-watching
  count resets on a viewer pause or seek, as `TvPlayerViewModel`'s
  `resetPassOutStreak` does; `ZidooViewerActivity` spots those. Episode labels
  come from `EpisodeLabel.englishText` with the start result's `episodeLabels`
  and `airDate` (sports show an air date instead of S01E02).
- **Shuffle:** `ShuffleFeatureStore.playback`, and `ShufflePlayback`'s
  `refresh`, `nextPickAfter`, `advance`, `pickAnother`, `stopInBackground`,
  `exhausted` and `scopeLabel` (a `ShuffleScopeLabel` since December 2026; the
  coordinator turns it into text with `seasonLabel`). The shuffle Up Next follows Silo's own
  (`TvPlayerViewModel`'s `advanceShuffle`, `pickAnotherShuffle` and
  `stopShuffling`); if Silo changes how a shuffle moves on, follow it.
- **Profiles:** `ProfileAwayTracker`'s `isCasting` parameter and
  `onRemotePlaybackChanged`.
- **Screens and settings:** `TvDialogCard`, `TvPlayerChrome`, `TvPlayerType`,
  `SettingsGroup`, `SettingsToggleRow`, `SettingsValueRow`,
  `SettingsFooterText`, `TvSettingsPickerSheet` and `PickerOption`, and
  `PlayerSettingsStore.themeMusicEnabledFlow` and `setThemeMusicEnabled` for the
  theme music warning.
- **Build:** the `siloVersionName`, `siloBuildNumber`, `siloVersionCode` and
  `siloReleaseChannel` Gradle properties, the `SILO_RELEASE_KEYSTORE*`
  signing variables, Silo's versionCode formula and its `vX.Y.Z-beta.B` tags,
  which the workflow's **Pick the version to stamp** step reads.

### Behaviour the fork must keep

Each of these fixed a real problem on the Zidoo. A merge or an adaptation must
not undo them; the unit tests named in brackets guard the ones they can.

- **Hand-offs get the original file.** The session asks for Auto quality
  (`PLAYBACK_QUALITY_AUTO`; Silo retired Original and turns it into Auto), is
  planned for the Zidoo player's capabilities (`ZidooPlayerCapabilities`,
  the `[zidoo-fork]` edit in `TvVideoPlaybackStarter.kt`,
  `ZidooHandoffStartTest`), keeps the version the viewer picked on the title
  page (`versionChosen`), and sends `learned_limit: ignore` while a
  hand-off starts (`ZidooSessionStart`, the `[zidoo-fork]` edit in
  `PlayerInfraModule.kt`), so a bandwidth limit Silo's own player learned on
  the box never turns a hand-off into a transcode (`ZidooSessionStartTest`).
- **Hand-offs never use Silo Direct.** Silo Direct, added in December 2026,
  serves Silo's own player from a gateway inside the app, on
  `http://127.0.0.1:<port>/d/<token>/` addresses that change or close when
  Silo replans. The Zidoo player can't follow that, so a hand-off asks for
  signed addresses on the regular connection, as Silo's Cast does
  (`ZidooSessionStart.isStarting`, `ZidooHandoffStartTest`).
- **Watch Party, phone casts and a phone's Remote stay on Silo's player.**
  They drive Silo's player directly (`handOffToZidooIfEnabled`).
- **The relay connects as Silo's own player does.** It uses the player
  transport client (`PLAYER_TRANSPORT_OKHTTP_QUALIFIER`) over HTTP/1.1, tries
  IPv4 before IPv6 (`Ipv4FirstDns`), and carries Silo's local-route marker at
  home. Android's `HttpURLConnection` failed away from home, most likely on a
  home server's unreachable IPv6 address. The relay reports what it saw on the
  "Couldn't play" card (`ZidooStreamRelayTest`).
- **The sign-in stays on by default.** One shared server played only once
  the relay sent Silo's access token, so **Send Sign-in With Stream**
  (`ExternalPlayerSettings.streamSignIn`) starts on and sends it exactly as
  before. Off is the owner's test of the signed address alone: the relay and
  Direct Stream Link send no token, with no automatic fallback, and the
  Hand-off Log's Stream line says "without your sign-in". Keep both paths
  until the owner has tested Off. The owner signs in to several servers, some
  shared, and reaches their own by its web address, from home and away, so
  don't tie the relay to one server or to a local address
  (`ZidooStreamRelayTest`, `ExternalPlayerSettingsTest`).
- **Direct Stream Link stays a setting, off by default.** It gives the Zidoo
  player the stream address with `token=`, as Plex links carry their token.
  The relay is the default because it keeps the token out of the address and
  renews it during long films.
- **Each intro and credits range is skipped to its own end.** With several
  ranges of one kind, a jump never spans the content between two of them, so a
  mid-credits scene plays; each range skips once, and a jump stops a second
  short of the end of the file (`ZidooSkipPlannerTest`). This follows Silo's
  own player since Silo added `marker_segments`.
- **Up Next only at the real end.** It appears only when playback crossed
  Show Next Up's point (Settings → Playback → Show Next Up, 30 seconds before
  the end by default) while playing, or reached the end. With **At end** it
  appears only at the end. Stopping partway, seeking past that point and
  resuming past it never trigger it (`ZidooEndWatchTest`). This follows Silo's
  own player, which since December 2026 no longer opens Up Next at the credits
  marker.
- **Pauses and seeks reset the still-watching count.** A pause the Zidoo
  player reports twice in a row after playback started, or a jump the viewer
  made, starts the count again, as in Silo's own player. Silo's own seeks
  (resume correction, intro and credits skips) don't (`ZidooViewerActivityTest`).
- **The server ending a session stops the Zidoo player.** When the server ends
  the session (an administrator, or paused too long), Silo stops the Zidoo
  player and shows Silo's own exit notice for that reason.
- **Shuffle plays in the Zidoo player.** A shuffle pick hands off like any
  title, and its Up Next is the shuffle's next pick, read from the server when
  the pick ends, as Silo's own player does. Before, a shuffle fell back to
  Silo's own player, which also meant Silo played sound and the Zidoo
  firmware then closed Silo on the next hand-off (see theme music below).
- **No Playing card flash when the Zidoo player closes.** Silo comes back to
  the front a moment before the run's next status check sees that playback
  ended, so for that moment the run still says Playing. The screen behind the
  Zidoo player shows its "Checking the Zidoo player…" spinner then, and shows
  the Playing card (Back, Stop playback) only once Silo has stayed in front
  for five seconds with the Zidoo player still playing
  (`PLAYING_CARD_DELAY_MS` in `TvExternalPlayerScreen.kt`).
- **Silo waits long enough for the Zidoo player.** It waits up to five
  minutes (`PLAYER_START_TIMEOUT_MS`) for the player to report the video,
  counting from when PlexToZidoo opens. PlexToZidoo's Debug data screen waits
  for its PLAY button, and a 4K remux from a server across the internet takes
  a while to open. With the old one-minute wait, Silo gave up first: it shut
  the relay before the player asked for the video, or, by Direct Stream Link,
  stopped tracking a film that went on playing, so nothing was saved. A
  player that closes without playing still ends the wait within seconds.
- **Theme music stays off while the Zidoo player is used.** Once Silo has
  played any sound since it started, the Zidoo firmware force-stops Silo,
  keep-alive service included, about two seconds after the Zidoo player starts.
  The Hand-off Log showed it ("force-stopped … due to from pid …" by a system
  process) on every title after a theme song had played, however long ago, and
  never after Silo was opened again with Theme Music off. None of these changed
  it, each tested on a Z9X 8K (Android 11) in November 2026: releasing the
  theme's audio just before the hand-off; waiting over a minute after the theme
  stopped; running the keep-alive service as data sync instead of media
  playback, or running none; playing the theme without audio focus. ZidooPlexMod
  in ZDMC plays theme music and keeps working only because ZDMC is Zidoo's own
  app; the add-on hands off exactly as Silo does. So the fork doesn't change
  Silo's theme music code; Settings → External Player warns while Theme Music is
  on and offers to turn it off. Don't spend another update on it unless Zidoo
  firmware changes.
- **Resume lands on the resume point.** The Zidoo player can start a large
  file at 0:00; the monitor moves it to the resume point and saves nothing
  short of it (`ZidooPlaybackMonitorTest`).
- **Launcher links open on their own server.** A `silo://` link with
  `server=` opens the account on that server that lists the link's
  `profile=`, before the title opens, and a link without it opens on the
  account in use (`TvLinkAccountTest`). `startFromBeginning=true` plays from
  0:00 (`TvAudiobookRoutingTest`).

### Testing without the Android SDK

Claude's cloud sessions may not be able to download the Android SDK. Most of
the External Player tests are plain Kotlin and can still run there, outside
the repository. Copy into one folder:

- from `android-shared/src/androidMain/.../player/external/`: every file
  except `ZidooPlayerCapabilities.kt`;
- Silo's `NextUpPrompt.kt` and `BufferingQualityMode.kt` from
  `shared/src/commonMain/.../domain/player/`;
- a stub `android.util.Log` object with `w`, `i`, `e` and `d` functions;
- the matching tests from `android-shared/src/androidUnitTest/.../player/external/`.

**With downloads** (a small Gradle project, with the versions in
`gradle/libs.versions.toml`): depend on `kotlinx-coroutines-core`,
`kotlinx-serialization-json`, `kotlin("test-junit")` and, for the relay,
`com.squareup.okhttp3:okhttp`, then run `gradle test`.

**Without downloads**, the jars bundled with Gradle in `/opt/gradle/lib` are
enough: the Kotlin compiler (`kotlin-compiler-embeddable`, `kotlin-stdlib`,
`kotlin-reflect`, `kotlin-script-runtime`, `kotlin-daemon-embeddable`,
`trove4j`, `annotations`, plus `kotlinx-coroutines-core-jvm`, which the
compiler itself needs), `kotlinx-serialization-*-jvm`, `junit-4.13.2` and
`hamcrest-core`. For the relay, also fetch `okhttp-jvm` (the version in
`gradle/libs.versions.toml`) and the `okio-jvm` its POM names from
`repo1.maven.org`; they need a newer `kotlin-stdlib` at run time (2.2.x from
the same place), while the compiler keeps Gradle's. There is no `kotlin-test`
jar, so add a small `kotlin.test` file that maps `Test` to `org.junit.Test`
and `assertEquals`, `assertTrue`, `assertContentEquals`, `assertFailsWith` and
the other asserts to `org.junit.Assert` (keep `assertEquals` generic,
`fun <T> assertEquals(expected: T, actual: T)`, or `90_000` and `90_000L`
compare unequal). Compile with
`java -cp <compiler jars> org.jetbrains.kotlin.cli.jvm.K2JVMCompiler -Xallow-kotlin-package -Xskip-metadata-version-check -no-stdlib -no-reflect -cp <kotlin-stdlib and the library jars> -d out <sources>`
and run `java -cp out:<jars> org.junit.runner.JUnitCore <test classes>`. In
December 2026 this ran 83 tests: every External Player test class except
`ZidooPlayerCapabilitiesTest` (needs Silo's serializable playback models).

To check how the coordinator feeds Silo's markers to the skips, also copy
Silo's `shared/.../domain/player/MarkerTimeline.kt`, with stub
`TimeRange(start, end)` and `MarkerSegment(kind, startSeconds, endSeconds)`
data classes in `org.siloserver.silo.model.catalog`.

The tests that cannot run this way, `ZidooPlayerCapabilitiesTest` and the
Robolectric `ZidooHandoffStartTest`, run in the GitHub Action.

## After an update: check on the Zidoo

Install the new APK from the Downloader address, then check:

1. A movie opens in the Zidoo player and plays.
2. Stopping partway and resuming starts where you stopped. A large 4K remux
   may start at 0:00 for a few seconds and then jump there.
3. An episode with an intro skips it, if Skip Intros is on.
4. At the end of an episode, Up Next counts down and plays the next one. It
   appears once playback passes Settings → Playback → Show Next Up's point (30
   seconds before the end unless changed), not when the credits start.
5. Silo's menus are full size (Settings → Interface Size → Fit Interface to
   TV).
6. Settings → External Player still lists Play in Zidoo Player, the skip
   options, Up Next Countdown, Direct Stream Link and Send Sign-in With Stream
   (on).
7. Settings → Playback → Maximum Bitrate is set to no limit. A cap makes the
   server convert large files, which the Zidoo player can't be given.
8. With Direct Stream Link off, a 4K remux plays through the relay both at
   home and away from home. If it doesn't, the "Couldn't play" card says what
   the relay saw; Direct Stream Link on plays around it.
9. Stopping an episode partway returns to the show with no Up Next countdown.
10. Shuffle on a show, a season or a library plays in the Zidoo player, and at
    the end of each pick "Up Next at Random" counts down to the next one.
11. Stopping a film goes back to Silo without the "Playing in the Zidoo
    player" card (Back, Stop playback) flashing up.
12. With Skip Credits Automatically on, the credits are skipped at the end of
    an episode, not right after its intro. Where the server marks two credits
    ranges, the scene between them plays.
13. Seeking more than an hour into a long film still works.
14. Settings → Theme Music is off, and Settings → External Player shows its
    Theme Music warning when you turn it on.
15. Settings → External Player → Hand-off Log opens and lists the latest
    hand-off. When a title doesn't play, a photo of it is the quickest way to
    show Claude what happened.
16. With Still Watching Prompt set to a small number, pausing during an
    episode starts the count again: the Hand-off Log says "Viewer paused or
    seeked", and the next Up Next still counts down.
17. With Settings → Playback → Next episode set to Off, an episode that plays
    to its end returns to the show with no Up Next.
18. Playing a title on the Zidoo from a phone's Silo Remote plays it in
    Silo's own player, not the Zidoo player.
19. On a title with two versions (for example 4K and 1080p), picking the other
    version on the title page plays that version in the Zidoo player.
20. With Send Sign-in With Stream off, a title from each server plays, and the
    Hand-off Log's Stream line says "without your sign-in". If one doesn't
    play, turn the setting back on.
