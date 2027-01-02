# Spec 003: a notification for each episode

Status: done
Owner OK on the spec: 2026-12-25 · Owner OK on the plan: 2026-12-25

## Problem

People who follow the season want to know when an episode of their favourites airs. Today they get one
summary around 10:00 with everything in the next 24 hours, so an episode at 16:00 is announced six
hours early and one at 09:30 almost a day early. They still have to remember the time themselves.

## Value

It is one of the most repeated requests in reviews of similar apps (`docs/knowledge/product.md`), and
it gives a reason to keep the app installed between visits. Verdict: **build a smaller version**: all
favourites, no per-anime switch yet, no database change.

How we will know: the app has no analytics, so the signals are the owner's test, reviews, and
uninstalls in Play Console.

## Research

In the code:
- `FavouritesAiringWorker` runs daily through WorkManager, refreshes the season if the cache is over 12
  hours old, and notifies. `FavouritesNotifier` has one channel, `fav_anime`, with high importance.
- `nextEpisodeAt` (`model/AnimeSchedule.kt`) computes the next weekly slot from the JST broadcast. It
  respects the start date but ignores `aired.to`, so a show whose finale has aired gets another
  "next episode" until the API marks it as finished.
- `user_anime_preferences.starredAt` already stores when each favourite was added.

In the data (Tenrai, measured on 2026-12-24):
- 41 of the 42 fall 2026 TV series now airing have day and time, but only 68 of all 136 titles airing
  do. The gap is mostly ONA (web releases), including popular ones such as Steel Ball Run.
- 68 of 70 winter 2027 TV series already have day and time; 57 premiere from 4 to 10 January.
- 25 of the 136 titles airing already have an end date.
- Nothing in the season data reports a delay or a week off.

In Android (official docs, read on 2026-12-24):

| Option | Precision | Cost |
|---|---|---|
| WorkManager | None promised; jobs are deferred in Doze and limited by usage | None |
| Inexact alarm, `setWindow` | 10-minute window at best, but waits for a maintenance window in Doze | None |
| Inexact alarm, `setAndAllowWhileIdle` | Never early; within one hour on Android 12+ unless battery restrictions apply; also fires in Doze | None |
| Exact, `SCHEDULE_EXACT_ALARM` | To the minute | Denied by default on new Android 14+ installs: the user must grant it in Settings |
| Exact, `USE_EXACT_ALARM` | To the minute | Google Play only accepts alarm or timer apps and calendar apps that show event notifications; others cannot publish |

- Allow-while-idle alarms fire at most once every nine minutes per app
  ([Doze](https://developer.android.com/training/monitoring-device-state/doze-standby)).
- Alarms are limited to 1 per hour for rarely used apps and 1 per day for restricted ones
  ([limits](https://developer.android.com/topic/performance/power/power-details)). An active widget
  exempts the app from the restricted group
  ([buckets](https://developer.android.com/topic/performance/appstandby)).
- Alarms are lost on shutdown and must be set again
  ([alarms](https://developer.android.com/develop/background-work/services/alarms)). On Android 15, a
  force stop cancels the app's pending intents
  ([changes](https://developer.android.com/about/versions/15/behavior-changes-all)).
- An app can lower the importance of an existing channel only if the user has not changed that channel
  ([reference](https://developer.android.com/reference/android/app/NotificationManager)).
- Withdrawing the permission stops the app and deletes its exact alarms, with no broadcast; granting it
  sends one that a manifest receiver can get
  ([AlarmManager](https://developer.android.com/reference/android/app/AlarmManager)). Even exact alarms
  can be spaced several minutes apart while the phone is idle.
- Exact-alarm rules: [Android 14](https://developer.android.com/about/versions/14/changes/schedule-exact-alarms),
  [Google Play](https://support.google.com/googleplay/android-developer/answer/16558241).

## Decisions

- Every favourite notifies. A per-anime switch would need a database change, so it is considered again
  with statuses, where "watching" may be the better filter (*owner, 2026-12-25*).
- The daily summary stays, without sound or pop-up, as a safety net (*owner, 2026-12-25*).
- The app asks for permission to be on time instead of accepting a delay (*owner, 2026-12-25*). It uses
  `SCHEDULE_EXACT_ALARM` with `setExactAndAllowWhileIdle`, never `USE_EXACT_ALARM`: that one needs no
  request, but if Google decided that the app is not a calendar it could not be published. Without the
  permission, alerts still arrive through `setAndAllowWhileIdle`.

## Assumptions

- On by default for existing users too: they chose their favourites and already accepted notifications.
- The alert comes at the broadcast time, not before it. Advance notice ("15 minutes before") is left out.
- No episode number: the season data does not have it, and counting weeks is wrong after a week off.
- The permission is offered once, with an explanation, when the user has a favourite and has allowed
  notifications: Android opens a settings screen, so asking without context would be confusing. After
  "Not now" it stays available in the drawer and is never offered by itself again.
- Controls are Android's own notification settings, one switch per type, opened from the drawer. This
  avoids building a settings screen for two switches.
- An alert is still worth showing up to 12 hours late (phone off overnight), because it states the
  scheduled time. Older ones are dropped.
- English texts in this spec are proposals; the glossary and tone of spec 002 win.

## Acceptance criteria

Alerts
- [ ] With notifications allowed, when a favourite reaches its scheduled broadcast time the user gets a
  notification for it, never before that time.
- [ ] The title is the anime's name. The text gives the scheduled time in the user's timezone, says it
  is the Japanese broadcast and that platforms may publish later. Text: "Scheduled on Japanese TV:
  16:00 (your time). Streaming platforms may have it later."
- [ ] No text says that the episode is out or available, and none shows an episode number.
- [ ] Tapping it opens that anime's detail, and Back leads to the main screen.
- [ ] Two favourites at the same time give two notifications, each opening its own anime.
- [ ] The same broadcast is never announced twice, including after a restart or a data refresh.

When there must be no alert
- [ ] Non-favourites, finished series, series before their start date, and slots after a known end date.
- [ ] Removing a favourite cancels its future alerts. Adding one never announces an earlier broadcast.
- [ ] Updating to this version does not announce broadcasts from before the update.
- [ ] A broadcast missed by more than 12 hours is not announced; one missed by less is announced once,
  with its scheduled time.

Reliability
- [ ] Alerts are scheduled again after a phone restart, an app update, a season refresh, opening the app
  and the daily check, without the user doing anything.
- [ ] Changing the phone's timezone does not move the moment of the alert; the text uses the new zone.
- [ ] Alerts work offline with the saved schedule.

Permission to be on time
- [ ] On Android 12 or later, a user with a favourite, notifications allowed and no exact-alarm permission
  sees one explanation with "Allow", which opens Android's screen for this app, and "Not now".
- [ ] It is not shown if the permission is already granted, on older Android versions, or a second time.
- [ ] With the permission, the alert is scheduled as an exact alarm that also fires while the phone is idle.
- [ ] Without it, or after the user withdraws it, alerts are still scheduled, only less precisely.
- [ ] Granting it applies to alerts already scheduled, without reopening the app.
- [ ] While it is missing, the drawer has an "On-time alerts" entry that opens Android's screen for it.
- [ ] The app does not declare `USE_EXACT_ALARM`.

Daily summary and controls
- [ ] The daily summary still arrives, without sound or pop-up, unless the user had changed its settings,
  which are respected.
- [ ] The daily summary is always set for the next 10:00, also after a late run and for users whose time had
  drifted. Android may still deliver it somewhat later (*added on 2027-01-02, owner's OK*).
- [ ] The drawer has a "Notifications" entry that opens Android's settings for the app, where episode
  alerts and the daily summary can be turned off separately.
- [ ] The detail of an unfinished favourite with no broadcast time says that there will be no alert.

Safety
- [ ] The database version and the user's favourites do not change.
- [ ] New texts are in `strings.xml`, and in every translated folder that exists by then.
- [ ] `scripts/check_all.sh` is green, with tests for the time rules above.

### What the owner tests on the phone

1. Update over the version already installed: the favourites are still there.
2. Accept the "on-time alerts" permission when it is offered. Add as favourites two or three series that air today or tomorrow. Check that each alert arrives, write
   down its arrival time and the scheduled one, and note whether the phone was in use or idle.
3. Restart the phone before one of those broadcasts, without opening the app: the alert still arrives.
4. Tap an alert: it opens that anime.
5. Remove a favourite before its time: nothing arrives.
6. Drawer → Notifications: turn off the daily summary and check that episode alerts still arrive.
7. Open a favourite without a time, such as Steel Ball Run: it says that there will be no alert.

8. Withdraw the on-time permission in Android's settings and open the app: alerts still arrive, maybe
   later. The permission can be given again from the drawer.

A debug build with a different signature cannot update the Play version, so step 1 needs a build signed
like the installed one, for example through a Play testing track.

## Out of scope

- Per-anime switch, advance notice, episode number, and quiet hours (Android's Do Not Disturb covers it).
- Asking the user to exempt the app from battery optimisation.
- Knowing about delays, weeks off or each platform's release time: there is no data for it.
- Promising delivery after a force stop, or on phones that block background apps, until the app is opened.
- Refreshing favourites from a future season before it starts; it belongs with the seasons feature.

## Plan

New code goes in `notifications/`. Tests are written first in each step.

| # | Step | Files | How it is checked | Criterion |
|---|---|---|---|---|
| 1 | Time rules: no slot after a known end date; which broadcasts are due since the last check (12-hour limit, not before the favourite was added); when the next one is | `model/AnimeSchedule.kt`, new `EpisodeAlerts.kt` | Unit tests with fixed dates: finale, premiere, two at once, first run, timezone change | When there must be no alert; never twice |
| 2 | The notification: "episode" channel, texts, one per anime, opens the detail with Back to the main screen; the summary channel becomes silent | `FavouritesNotifier.kt`, `strings.xml` | Robolectric: text, channel importance, intents | Alerts; daily summary |
| 3 | Scheduling: one alarm for the next broadcast, exact if allowed and inexact if not; a receiver notifies and sets the next one | new `EpisodeAlertScheduler.kt`, `EpisodeAlertReceiver.kt`, `AndroidManifest.xml` | Robolectric: alarm time and type, with and without the permission | Alerts; permission |
| 4 | Reschedule on favourite change, season refresh, app open, daily check, restart, app update and permission granted | `AnimeDbRepositoryImpl.kt`, `SeasonRefresher.kt`, `MainActivityViewModel.kt`, `FavouritesAiringWorker.kt`, `DatabaseModule.kt` | Robolectric: each event leaves the right alarm; existing favourites tests stay green | Reliability; favourites kept |
| 5 | Screens: the one-time explanation, the two drawer entries, the "no alert" message in the detail | `NotificationPermissionRequest.kt`, `MainActivity.kt`, `drawer_menu.xml`, `AnimeDetailFragment.kt`, `strings.xml` | Robolectric UI tests; screenshots in light and dark | Permission; controls |
| 6 | Knowledge, full checks, independent `verifier` | `docs/knowledge/` | `scripts/check_all.sh`, then the owner's test on the phone | All |

Change while implementing step 4: instead of calling the scheduler from each repository, one observer of
the favourites, started in `Application.kt`, reacts to every change in them or their schedules. The
behaviour is the same, and a change is not lost when the user leaves the screen.

Risks:
- Some manufacturers block background apps even with the permission. Only the test on a real phone shows
  it; the daily summary is the safety net.
- Withdrawing the permission deletes the alarms without warning the app, so alerts come back at the next
  daily check or when the app is opened.
- Spec 002 also edits `strings.xml`: merge `develop` before the pull request and translate the new texts.

## Verification

On 2026-12-25 the independent `verifier` ran all checks (green) and passed every criterion except one:
an unreleased series with a weekly slot but no full start date (2 of 439 upcoming titles) got an alert
every week. It is fixed in `AnimeSchedule.kt` with a test, and the full checks were run again, green.

- Spec 002 is integrated: the new texts are in English, Spanish and Portuguese, with its glossary.
- Not covered by a test: that opening the app sets the alarm (`Application.kt`).
- To test by the owner, because it depends on a real phone: the list under "What the owner tests on the
  phone", above all the arrival times with the phone idle and after a restart.
