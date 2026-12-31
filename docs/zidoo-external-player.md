# External Player: Zidoo via PlexToZidoo

This fork of the Silo **Android TV** app can play movies and episodes in the
Zidoo media player instead of Silo's built-in player. It uses
[PlexToZidoo](https://github.com/bowlingbeeg/PlexToZidoo) as the go-between,
the same way the ZidooPlexMod add-on for ZDMC does. The phone app is
unchanged.

Silo still tracks the playback:

- **Resume.** Playback starts at Silo's resume point. The Zidoo player
  sometimes starts a large file from the beginning instead, so for its first
  half minute of playback Silo moves it back to the resume point if it is
  short of it, and skips no marker until it is there. Silo saves your position
  every 10 seconds while the Zidoo player plays, and once more when it closes,
  so stopping or switching the box off resumes there next time. Past your
  server's watched threshold (90% unless changed), the title counts as
  watched, as it does in Silo's own player.
- **Skip intro and credits.** Silo reads the Zidoo player's position every
  second and jumps over the intro and credits using the server's markers, as
  Silo's own player does. A file can have more than one of each, such as two
  credits ranges around a scene in the middle of the credits. Each jump ends
  where its own range ends, so a scene between two ranges still plays. Each
  range is skipped once per playback, so seeking back into one plays it.
- **Audio and subtitles.** Your audio choice carries over. A subtitle carries
  over when it is embedded in the file; anything else is left to the Zidoo
  player's own language settings.
- **Up Next.** When an episode plays past the point where Silo's own player
  shows Up Next, Silo shows the next one, from this season or the next. That
  point is **Settings → Playback → Show Next Up**: 30 seconds before the end
  unless you change it, or the very end with **At end**. Stopping before it
  never offers Up Next, and neither does seeking past it. As in Silo's own
  player, a credits marker no longer brings Up Next forward, so if you stop
  during long end credits, choose a longer Show Next Up (1 or 2 minutes) or
  turn on credits skipping.
  With Settings → Playback → **Next episode** on **Auto-play**, it opens in the Zidoo
  player after a countdown, 10 seconds unless you change **Settings →
  External Player → Up Next Countdown** (right away, or 3 to 30 seconds).
  A ring beside the episode counts the seconds down, as in Silo's own player.
  **Play Now** starts it straight away and **Back** returns to the show. The Still Watching Prompt applies as in
  Silo's own player: after that many episodes in a row, Silo waits for Play
  Now. Pausing or seeking in the Zidoo player starts the count again, as it
  does in Silo's own player; Silo's own intro and credits skips don't. With
  **Ask** Up Next waits for Play Now, and with **Off** it isn't offered after
  an episode at all, as in Silo's own player.
- **Shuffle.** Shuffle on a show, a season or a library plays each pick in
  the Zidoo player. When a pick plays to its end, Silo shows **Up Next at
  Random** with the server's next random pick, a film or an episode, and the
  same countdown (none when Next episode is Off). **Pick Another** asks for a
  different pick, **Stop Shuffling** ends the shuffle, and **Back** returns to
  where you started.
  Stopping a pick partway ends there, as it does for Up Next.
- **The file as it is.** Silo asks the server to plan for the Zidoo player,
  not for Silo's own player, so the server sends the original file: DTS,
  TrueHD, Blu-ray `.m2ts`, VC-1 and Dolby Vision Profile 7 included. The
  Zidoo player then does what it always does, for example decoding DTS to PCM
  for a TV without DTS, as its own audio settings say.

Watch Party, casting from a phone and playback started or moved from a phone
with Silo's Remote keep using Silo's built-in player. If a
server administrator ends the session, or the server ends one left paused
longer than its administrator allows, Silo stops the Zidoo player and shows
the same notice as its own player ("Playback stopped because it was paused
for too long.").

Zidoo players report a lower screen density than other Android TV boxes,
which makes most apps look small. Silo lays itself out at the standard
Android TV size instead. To use the Zidoo's own size, turn off **Settings →
Interface Size → Fit Interface to TV**.

For Profile Selection ("Who's watching?"), playback in the Zidoo player
counts as using the profile, the way a phone's Cast session does: coming back
to Silo straight after a film does not ask, and a player left paused stops
counting. A fresh install asks every time until you accept Silo's offer to
remember the profile or change Profile Selection in Settings.

## Requirements

- A Zidoo player with firmware 6.4.42 or later (the new Zidoo player API).
- PlexToZidoo installed from its
  [releases page](https://github.com/bowlingbeeg/PlexToZidoo/releases).
- Zidoo *Quick settings → Playback → Play mode* set to **Single file**.

## Set up

1. In **Silo → Settings → External Player**, turn on **Play in Zidoo Player**,
   and choose whether to skip intros and credits automatically. Intro skipping
   starts on; credits skipping starts off, because on a film a credits marker
   that runs to the end of the file jumps past any scene after the credits. **Up Next Countdown** sets how long Up Next waits
   before the next episode.
2. Keep **Settings → Theme Music** off (see Known limits). While it is on,
   External Player shows a **Turn Off** button for it.
3. Play something.

That is all most setups need. The Zidoo player streams the original file from
your Silo server, as ZDMC streams from Plex, so PlexToZidoo needs no path
substitution rules.

### Optional: play from your network share

A PlexToZidoo path substitution makes the Zidoo player open the file over SMB
or NFS instead of streaming it from Silo. It is also the way to play a file
the server still converts (see Known limits). Rules
need a Silo account that can see file paths: an admin, or an account with the
Metadata curation permission.

In **PlexToZidoo → Settings → Substitutions**, add a rule that turns a path as
Silo reports it into a location the Zidoo box can open. Silo reports the path
inside its own container, so with Silo's standard Docker setup paths start with
`/mnt/media`. For example, *Part of the path to replace* `/mnt/media` and
*Replaced with* `smb://192.168.1.20/video`, where `video` is the NAS share that
Silo's media folder points to. Add the SMB username and password if the share
needs them. Silo's paths usually differ from Plex's, so rules made for Plex
won't match Silo's files, and those files keep streaming from Silo. To use both,
list them comma-separated in each field, or use *Add additional substitutions*.
The Plex settings in PlexToZidoo are not used.

### When it doesn't play

If the Zidoo player doesn't play the file, Silo says what it sent PlexToZidoo
(the file's path and the Silo server it streams from), what to check, and
offers a button that opens PlexToZidoo's settings. The Zidoo player saying it
cannot open `no-path-substitution-matched` means Silo had no stream to offer
and no rule matched. PlexToZidoo's *Debug data* setting shows what it plays
before playback starts: an `smb://` or `nfs://` location when a substitution
rule matched, and Silo's stream otherwise. That screen waits for its PLAY
button. Silo waits up to five minutes for the Zidoo player to show the video,
counting from when PlexToZidoo opens, so turn Debug data off again when you
are done with it.

If Silo's stream (`http://127.0.0.1:…`) doesn't play, the card also says what
Silo's relay saw: whether the Zidoo player asked it for the video, how long
your server took to answer, and what went wrong between Silo and the server.
To play anyway, turn on **Settings → External Player → Direct Stream Link**
and try again. The Zidoo player then
streams straight from your Silo server, as it does from Plex, instead of
through Silo on the box. That link contains your sign-in (unless **Send
Sign-in With Stream** is off), so PlexToZidoo's Debug data shows it, and it
can expire during a very long film, after which seeking fails.

### Send Sign-in With Stream

**Settings → External Player → Send Sign-in With Stream** is on by default:
the relay adds your Silo sign-in to every request for the video, which some
servers need. Turned off, neither the relay nor Direct Stream Link sends it;
the Zidoo player uses only the signed address your server gives each
playback, as Silo's Cast does, so your sign-in never leaves Silo. To try it,
turn it off and play something from each server you use, at home and away.
The Hand-off Log says "without your sign-in" on its Stream line. If a title
doesn't play (the card says the server refused the video), turn it back on.

**Settings → External Player → Hand-off Log** shows what happened during the
latest hand-off, step by step: the session, the stream, PlexToZidoo opening,
every request the Zidoo player made to Silo's relay and how the server
answered, and how it ended. It also shows how Silo's last runs ended (on
Android 11 and later: a crash, low memory, the firmware) and any crash. The
log survives Silo being closed, so open it after a title doesn't play or Silo
closes, and take a photo; Up and Down scroll it.

If Silo cannot hand off at all (PlexToZidoo missing, or neither a stream nor a
file path for the title), it says why and offers **Play in Silo**.

## Getting the APK, and staying up to date

The **Zidoo TV APK** workflow (`.github/workflows/zidoo-tv-apk.yml`) builds the
app on GitHub and publishes it as a release. The newest build is always at:

    https://github.com/<you>/silo-android/releases/latest/download/silo-tv-zidoo.apk

Type that address into the *Downloader* app on the Zidoo to install or update.

One-time setup on your fork:

1. Keep the fork's changes on its **main** branch. GitHub only runs scheduled
   workflows from the default branch.
2. Open the **Actions** tab and enable workflows.
3. Disable the upstream workflows you don't need in a fork: **Android
   Builds** and **Discord Commits** (open each workflow → "…" → Disable).
   Leave **Zidoo TV APK** on.

How updates arrive:

- On the 1st of every month the workflow fetches the newest Silo code, merges
  it into a temporary copy of your branch, runs the fork's unit tests,
  builds, and publishes a release. A month with no new commits builds nothing.
- Run it any time from **Actions → Zidoo TV APK → Run workflow**.
- The workflow never changes your branch. To bring the branch itself up to
  date, use **Sync fork** on the fork's main page; that also triggers a build.
- GitHub pauses scheduled workflows in a public repository after 60 days
  without activity. Each run resets that timer; if the Actions tab ever says
  the workflow was disabled anyway, re-enable it there.

The APK is a release build, the same kind as Silo's own sideload APK:
optimized and compiled ahead of time by Android, so it runs smoothly on a
Zidoo. (Builds before October 14, 2026 were debug builds, which run much
slower.) It carries the version of Silo's newest tester build, shown in
Settings as, for example, "Silo 1.0.0 (23)", and that build's versionCode,
which only goes up, so each APK installs over the last. As in Silo's own
release builds, Settings → Experimental → Watch Party starts off.

Every build is signed with the same debug key (`.github/zidoo-debug.keystore`),
so a new APK installs over the old one and keeps your sign-in. The build keeps
Silo's application ID, so the official Silo TV app has to be uninstalled once
before the first install. To build the same APK locally:

    SILO_RELEASE_KEYSTORE=$PWD/.github/zidoo-debug.keystore \
    SILO_RELEASE_KEYSTORE_PASSWORD=android SILO_RELEASE_KEY_ALIAS=androiddebugkey \
    ./gradlew :androidTvApp:assembleRelease -PsiloReleaseChannel=sideload \
      -PsiloVersionName=1.0.0 -PsiloBuildNumber=23 -PsiloVersionCode=110000023

using the version of Silo's newest `vX.Y.Z-beta.B` tag, with versionCode
`100000000 + (X*10000 + Y*100 + Z)*1000 + B`. A lower versionCode than the
installed app's won't install over it.

## When an update clashes

If upstream Silo changes lines the fork also changed, or code the fork uses,
the run fails and publishes nothing. [zidoo-updating.md](zidoo-updating.md)
explains how to fix it, on GitHub's website, with git, or with Claude, and has
the prompts to paste into a new Claude chat. Never press **Discard commits**
in **Sync fork**: it deletes the fork's changes.

## What the fork changes

New files (no clash possible):

| Part | File |
| --- | --- |
| PlexToZidoo launch URI (`PlexToZidoo-*` parameters) | `android-shared/.../player/external/PlexToZidooLaunch.kt` |
| Zidoo player HTTP API on `127.0.0.1:9529` | `android-shared/.../player/external/ZidooPlayerApi.kt` |
| Polling, skips, end-of-playback detection, viewer pauses and seeks | `android-shared/.../player/external/ZidooPlaybackMonitor.kt`, `ZidooSkipPlanner.kt`, `ZidooEndWatch.kt`, `ZidooViewerActivity.kt` |
| Session start that ignores learned bandwidth limits | `android-shared/.../player/external/ZidooSessionStart.kt` |
| Audio and subtitle index translation | `android-shared/.../player/external/ZidooTrackMapping.kt` |
| Settings store | `android-shared/.../player/external/ExternalPlayerSettings.kt` |
| Stream relay for the Zidoo player | `android-shared/.../player/external/ZidooStreamRelay.kt` |
| Capabilities the server plans for | `android-shared/.../player/external/ZidooPlayerCapabilities.kt`, `ZidooSessionStart.kt` |
| Interface size on low-density boxes | `androidTvApp/.../player/external/TvInterfaceScale.kt` |
| Hand-off log and its viewer | `android-shared/.../player/external/ZidooHandoffLog.kt`, `androidTvApp/.../player/external/TvHandoffLogDialog.kt` |
| Unit tests for all of the above | `android-shared/src/androidUnitTest/.../player/external/` |
| One hand-off, from server session to final save | `androidTvApp/.../player/external/ZidooHandoffCoordinator.kt` |
| Keeps Silo alive while the Zidoo player plays | `androidTvApp/.../player/external/ZidooHandoffService.kt` |
| Screen behind the Zidoo player | `androidTvApp/.../player/external/TvExternalPlayerScreen.kt` |
| Route switch, settings group, wiring | `androidTvApp/.../player/external/TvExternalPlayerRoute.kt`, `TvExternalPlayerSettingsGroup.kt`, `ExternalPlayerTvModule.kt`, `PlexToZidooAvailability.kt` |
| Build and release workflow, debug key | `.github/workflows/zidoo-tv-apk.yml`, `.github/zidoo-debug.keystore` |
| Launcher links that name their server and profile | `androidTvApp/.../tv/profiles/TvLinkAccount.kt`, test `TvLinkAccountTest.kt` |
| How to bring in Silo updates | `docs/zidoo-updating.md` |

Edits to Silo's own files, each marked `[zidoo-fork]` (`git grep "\[zidoo-fork\]"`):

| File | Change |
| --- | --- |
| `androidTvApp/.../tv/MainTvActivity.kt` | Silo's `attachBaseContext` also applies `TvInterfaceScale.overrideConfiguration(baseContext)`, after Silo's app-language wrapper |
| `androidTvApp/src/androidMain/AndroidManifest.xml` | `<queries>` for PlexToZidoo; the foreground service |
| `androidTvApp/.../tv/di/AndroidTvModule.kt` | `includes(externalPlayerTvModule)`; `isCasting = ZidooHandoffCoordinator::isHandingOffNow` on the profile tracker, so Zidoo playback counts as using the profile |
| `android-shared/.../common/di/PlayerInfraModule.kt` | `bufferingQualityMode = { ZidooSessionStart.bufferingQualityMode { ... } }` on the video session manager, so a hand-off's start ignores learned bandwidth limits and every other start keeps the profile's setting |
| `androidTvApp/.../tv/ui/screens/player/TvVideoPlaybackStarter.kt` | While a hand-off starts, the starter sends the Zidoo player's capabilities and playback context (`ZidooPlayerCapabilities.capabilitiesForHandOff` and `playbackContextForHandOff`) and `headerAuthenticatedMedia = false`, so the session is planned for the Zidoo player and never on Silo Direct |
| `androidTvApp/.../tv/ui/navigation/TvAppNavigation.kt` | `handOffToZidooIfEnabled(...)` in the `TvRoute.Player` destination, just before Silo's player is composed; its `onPlayNext` opens the next episode's or shuffle pick's `TvRoute.Player` (with the shuffle id) in place of this one |
| `androidTvApp/.../tv/ui/screens/settings/TvSettingsScreen.kt` | `item { TvExternalPlayerSettingsGroup() }` at the end of the General pane |
| `androidTvApp/.../tv/ui/navigation/TvAppNavigation.kt` | [Launcher links](#launcher-links): the deep-link collector opens the account a link names before the title, and passes Play from Start to the player |
| `androidTvApp/.../tv/ui/navigation/TvAudiobookRouting.kt` | Play from Start: `startFromBeginning=true` on `silo://play` links |

## How it works

A hand-off starts a normal Silo playback session (on Auto quality, which is
how Silo asks for the source, whatever Silo's own player is set to), because
that session is how Silo records progress. The request tells the server to
ignore any bandwidth limit it learned from Silo's own player buffering on this
box (Settings → Playback → Lower quality when buffering), since the Zidoo
player cannot be given a transcode. The session is
planned for the Zidoo player: Silo's detected capabilities, widened to every
common audio codec with no channel limit, the Blu-ray and DVD codecs and
containers, and the server's `client_managed_dynamic_range_v1` claim (the
player presents HDR and Dolby Vision itself). Without that, the server would
plan for Silo's own player and the TV's audio input, and convert for example
a 5.1 DTS track for a TV that takes only stereo PCM.

The session never uses Silo Direct. Silo Direct (December 2026) connects
Silo's own player to the server through a gateway inside the app, on
addresses such as `http://127.0.0.1:<port>/d/<token>/` that change or close
whenever Silo replans. Like Silo's Cast, a hand-off leaves out the request
that turns it on, so the server gives the stream's usual signed address.

Silo then opens PlexToZidoo in its ZDMC mode with the file's server path and a
stream address on the box itself, `http://127.0.0.1:<port>/<random>/video.mkv`
(with the file's own extension). Behind that address is a small relay in
Silo that forwards each request to the session's stream on your server,
signed with Silo's current access token, the way Silo's own player signs
its requests (unless Send Sign-in With Stream is off: then the signed stream
address alone). It connects as Silo's own player does, through that player's
connection pool, so connections are reused instead of opened for every
request, and to your server's local address while the box is at home (when
Silo shows "Connected on your local network"). It tries a server's IPv4
address before its IPv6 one, because a home server's IPv6 address often
answers only inside the home. The token never appears in the address, so PlexToZidoo's debug
screen and the Zidoo player's history don't hold it, and a token the app
renews during a long film is used from the next request. PlexToZidoo plays
the share location when one of its substitution rules matches the path, and
the relay's address otherwise. With **Direct Stream Link** on, or on a box
where the relay cannot start, Silo gives the Zidoo player the server's stream
address with `token=` instead, as Plex links carry `X-Plex-Token`.

Silo polls `http://127.0.0.1:9529/ZidooVideoPlay/getPlayStatus` once a
second, seeks with `ZidooVideoPlay/seekTo` to skip markers, reports progress
to the session, and stops the session and the relay when the Zidoo player
closes. While the episode plays, Silo looks up the next one the way its own
player does, so Up Next is ready when the Zidoo player closes; choosing it
opens a new hand-off. A foreground service keeps Silo's process alive in the meantime,
because Zidoo firmware only lets a couple of apps stay in the background.

## Launcher links

SJF Launcher, the owner's home screen, opens titles with `silo://item/{id}`
and `silo://play/{id}?type=` links, as Android TV's Watch Next row does. The
fork reads three more things on them:

- `startFromBeginning=true` on a play link plays from 0:00, as Start Over
  does, instead of resuming.
- `server=<deployment id>` (from `GET /api/v2/system/identity`),
  `serverUrl=<address>` and `profile=<profile id>` say which server and
  profile the title is on, because the launcher can show titles from several
  servers. Silo finds the saved server by its identity, or by address when
  none is recorded, and opens the account there that lists the profile. A
  profile opens straight away if the account already holds it or it has no
  PIN; otherwise Silo shows the profile picker, says the profile needs its
  PIN, and opens the title once one is chosen. With no signed-in account on
  that server, Silo says so and drops the link. During a Watch Party, or while
  the TV plays for another device, a link for another account is dropped.

Stock Silo ignores all of these: it resumes, and opens the title on the
account in use.

## Known limits

- Up Next appears once the Zidoo player has closed, not over the credits
  while they play.
- **Theme music.** Once Silo has played any sound since it started, a theme
  song on a detail page included, the Zidoo firmware force-stops Silo whenever
  the Zidoo player starts. Through the relay the title then doesn't play ("Can't
  play video"); by Direct Stream Link it plays, but no progress is saved. This
  lasts until Silo is opened again. Keep **Settings → Theme Music** off while
  you use the Zidoo player; Settings → External Player offers to turn it off.
  Playing something in Silo's own player probably has the same effect until
  Silo is opened again. Nothing in Silo avoids it: stopping the theme early,
  waiting, changing or dropping the keep-alive service and playing without
  audio focus were all tried. ZidooPlexMod plays theme music in ZDMC because
  the firmware spares Zidoo's own apps.
- The interface size is set when Silo opens. If the box changes its interface
  resolution while Silo is open, reopen Silo.
- A multi-part film (CD1/CD2 files) plays only the part you start in.
- Subtitles embedded in the file always work. Sidecar subtitle files next to
  the video reach the Zidoo player only when it plays from the share through a
  path substitution, not when it streams from Silo. Subtitles Silo downloaded
  on the server are not available to it.
- If Silo's process is killed during playback despite the foreground service,
  the resume point is the last one saved, at most about ten seconds earlier,
  and a film streaming through the relay stops, because the relay lives in
  Silo. A film playing by Direct Stream Link, or from the share through a
  path substitution, carries on.
- The server can still convert a file the Zidoo player could play: when
  Settings → Playback → Maximum Bitrate caps it, for a codec outside the list
  above (AV1 or VP9 on a box whose decoder Silo didn't detect), or when the
  server's administrator settings force it. There is then no original-file
  stream to send, so the file plays only through a PlexToZidoo path
  substitution, and Silo says so. The transcode the server starts is never
  used; its throttling pauses it after about five minutes of output, but it
  holds one of your server's transcode slots until playback ends.
- Away from home, builds before October 31, 2026 failed to play a 4K remux
  through the relay that played with **Direct Stream Link** on. The relay now
  tries IPv4 first and reuses connections; if it still fails, the failure card
  says what it saw, and Direct Stream Link plays around it.
- Streaming through the relay goes through Silo on the box, which copies the
  film's bytes from your server to the Zidoo player. A Zidoo handles a 4K
  remux's bitrate easily, but it is one more hop than playing from the share.
