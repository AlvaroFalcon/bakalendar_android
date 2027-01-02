# Knowledge: product (users, goals and priorities)

What the product check of `project-kit:feature` needs to judge whether a request is worth it. Each
bullet states one fact and says where it comes from. Update a fact in place when it changes; don't
append contradictions.

Sources: *owner decision on YYYY-MM-DD* · *measured on YYYY-MM-DD* · *user feedback on YYYY-MM-DD*
· *official docs* (link).

"Review analysis" below means 2,820 Google Play reviews with text of 9 competing apps (LiveChart,
MyAnimeList, MoeList, AniHyou, MeronPan, AnimeOshi, Anime Countdown, AniTime, Akira) in English,
Spanish and Portuguese, newest first, matched by keywords. They span several years, so some requests
may already be solved, and the counts are approximate.

## Users
- People who follow the current anime season and want to know when the next episode airs in their
  own timezone (*README*).
- About 255 real installs and no public rating (*measured on Google Play, 2026-12-24; re-check
  before relying on it*). Retention is unknown: only the owner sees Play Console.

## What users of this kind of app ask for
- The app in their language: about 1 in 5 Spanish and Portuguese reviews (314 of 1,451) mention
  language, almost always to ask for it; most are about MyAnimeList (*review analysis, 2026-12-24*).
- A notification when an episode airs is one of the most repeated requests (*review analysis,
  2026-12-24*).
- A home screen widget with what airs today; LiveChart's and MoeList's also get complaints for
  breaking (*review analysis, 2026-12-24*).
- Watching statuses, watched episodes and statistics; dub release dates; importing a MyAnimeList
  list; manga (*review analysis, 2026-12-24*).
- Ads and login problems are frequent complaints about the MyAnimeList app (*review analysis,
  2026-12-24*).

## Gaps in the app
- The interface is in English, Spanish and Brazilian Portuguese since spec 002; synopses are in English
  and open in Google Translate (*verified in the code, 2026-12-25*).
- Only the current season is shown; there is no widget, sharing or in-app review (*verified in the
  code, 2026-12-24*).

## Order of the app features
- Per-episode notification, widget, statuses and watched episodes, upcoming and past seasons, share "my
  season" as an image. Statuses go before seasons unless they slip past February, because the upcoming
  season matters again in mid-March (*owner decision on 2026-12-25*). Language advances in parallel, in
  its own session. Each feature still gets its own spec.

## Decisions
- The app is always light, also on a phone in dark mode. The screens have fixed light colours, so the
  filters and "Where to watch" panels showed black text on dark grey (contrast 1.7). A real dark mode would
  be its own feature (*owner decision on 2027-01-02*).
- The blue of texts and buttons is `#4A5FD0`, 5.5 to 1 against white; the earlier `#7489F4` reached 3.2
  (*measured, owner decision on 2027-01-02*). White on the orange background is 1.9 and stays as it is for now.
- Work advances in separate sessions per area (store, texts, app features), each starting with a
  proposal the owner reviews (*owner decision on 2026-12-24*).
