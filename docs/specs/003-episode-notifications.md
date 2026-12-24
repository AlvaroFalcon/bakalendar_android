# Spec 003: a notification for each episode

Status: draft
Owner OK on the spec: pending · Owner OK on the plan: pending

## Problem

People who follow the season want to know when an episode of their favourites airs. Today they get one
summary around 10:00 with everything in the next 24 hours, so an episode at 16:00 is announced six
hours early and one at 09:30 almost a day early. They still have to remember the time themselves.

## Value

It is one of the most repeated requests in reviews of similar apps (`docs/knowledge/product.md`), and
it gives a reason to keep the app installed between visits. Verdict: **build a smaller version**: all
favourites, no per-anime switch yet, no special permission, no database change.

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
- Exact-alarm rules: [Android 14](https://developer.android.com/about/versions/14/changes/schedule-exact-alarms),
  [Google Play](https://support.google.com/googleplay/android-developer/answer/16558241).

## Decisions

Waiting for the owner; the recommended answer is the one the criteria below assume.

1. **Which anime notify?** Recommended: every favourite. A per-anime switch needs a database change,
   so it would come with statuses, where "watching" may be the better filter.
2. **What happens to the daily summary?** Recommended: keep it, without sound or pop-up. It is the
   safety net if the phone holds back an alert. Alternatives: remove it, or leave it as it is.
3. **Is a possible delay acceptable?** Recommended: yes, use `setAndAllowWhileIdle` with no special
   permission. The time is the Japanese broadcast, so precision to the minute would not mean that
   the episode can be watched then. An exact mode can be added if the owner's test shows long delays.

## Assumptions

- On by default for existing users too: they chose their favourites and already accepted notifications.
- The alert comes at the broadcast time, not before it. Advance notice ("15 minutes before") is left out.
- No episode number: the season data does not have it, and counting weeks is wrong after a week off.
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
  is the Japanese broadcast and that platforms may publish later. Proposed: "Scheduled for 16:00 on
  Japanese TV. Streaming platforms may have it later."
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
- [ ] The app requests no exact-alarm permission.

Daily summary and controls
- [ ] The daily summary still arrives, without sound or pop-up, unless the user had changed its settings,
  which are respected.
- [ ] The drawer has a "Notifications" entry that opens Android's settings for the app, where episode
  alerts and the daily summary can be turned off separately.
- [ ] The detail of an unfinished favourite with no broadcast time says that there will be no alert.

Safety
- [ ] The database version and the user's favourites do not change.
- [ ] New texts are in `strings.xml`, and in every translated folder that exists by then.
- [ ] `scripts/check_all.sh` is green, with tests for the time rules above.

### What the owner tests on the phone

1. Update over the version already installed: the favourites are still there.
2. Add as favourites two or three series that air today or tomorrow. Check that each alert arrives, write
   down its arrival time and the scheduled one, and note whether the phone was in use or idle.
3. Restart the phone before one of those broadcasts, without opening the app: the alert still arrives.
4. Tap an alert: it opens that anime.
5. Remove a favourite before its time: nothing arrives.
6. Drawer → Notifications: turn off the daily summary and check that episode alerts still arrive.
7. Open a favourite without a time, such as Steel Ball Run: it says that there will be no alert.

A debug build with a different signature cannot update the Play version, so step 1 needs a build signed
like the installed one, for example through a Play testing track.

## Out of scope

- Per-anime switch, advance notice, episode number, and quiet hours (Android's Do Not Disturb covers it).
- Exact alarms and asking the user to exempt the app from battery optimisation.
- Knowing about delays, weeks off or each platform's release time: there is no data for it.
- Promising delivery after a force stop, or on phones that block background apps, until the app is opened.
- Refreshing favourites from a future season before it starts; it belongs with the seasons feature.

## Plan

To be written after the owner's OK on the spec.

## Verification

Pending.
