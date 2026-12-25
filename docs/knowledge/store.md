# Knowledge: store (Google Play listing and organic growth)

Facts about the store that are not obvious from the code. Each bullet states one fact with concrete
numbers or identifiers and says where it comes from. Update a fact in place when it changes; don't
append contradictions.

Sources: *measured on YYYY-MM-DD* · *official docs* (link) · *owner decision on YYYY-MM-DD*. Volatile
facts end with "re-check before relying on it".

## Current listing
- Package `com.frostfel.animelist`, title "BaKalendar - Anime calendar" in English in every language;
  category Entertainment; version 1.8, live since 2026-10-08; no public rating (*measured on
  2026-12-24*).
- Spanish has its own descriptions; Portuguese has no listing and Google shows an automatic translation
  of the English one (*measured on 2026-12-24*).
- The 4 screenshots and the feature graphic show the interface before 1.8 and covers of real anime
  (*seen on 2026-12-24*).
- Absent from 42 generic searches in the US, Spain, Mexico and Brazil, listed in
  [spec 001](../specs/001-store-listing.md), including "anime calendar", which is in its title. It does
  appear for "bakalendar" (*measured on 2026-12-24; re-check before relying on it*).
- `python3 scripts/store_rank.py rank` repeats those searches and saves them in `docs/store/`; `listing`
  compares the public texts with the spec. Both read public pages whose format may change (*verified on
  2026-12-25*).
- "calendario", "horario" and "schedule" searches show small calendar apps, some with under 1,000
  installs; "estrenos", "temporada" and "lançamentos" show mostly streaming apps (*measured on
  2026-12-24; re-check before relying on it*).
- LiveChart has 5,491 ratings for 693,865 installs and MeronPan 85 for 9,224: 0.8–0.9 per 100 installs
  (*measured on 2026-12-24*).
- The data safety section declares that no data is collected or shared; adding analytics or a
  translation SDK means reviewing it and `policy.md` (*measured on 2026-12-24*).

## Rules
- Title up to 30 characters, short description up to 80; no repeated or unrelated keywords and no
  ranking or price claims
  ([Play Console Help](https://support.google.com/googleplay/android-developer/answer/13393723?hl=en),
  read 2026-12-24).
- The listing must use own or licensed content; modifying protected content may still be a violation
  ([Play Console Help](https://support.google.com/googleplay/android-developer/answer/9888072?hl=en),
  read 2026-12-24).
- At least 4 phone screenshots of 1080×1920 are needed to be eligible for recommendations with images
  ([Play Console Help](https://support.google.com/googleplay/android-developer/answer/9866151?hl=en),
  read 2026-12-24).
- In-app reviews: ask after enough use, never ask an opinion first ("do you like the app?"), don't
  trigger them from a button, and expect a quota
  ([Android docs](https://developer.android.com/guide/playcore/in-app-review), read 2026-12-24).
- ASO guides agree that retention weighs more and more in ranking, but Google publishes no weights
  (*vendor blogs, 2026-12-24; treat as opinion*).
- r/anime allows self-promotion only with the moderators' permission, according to a third-party
  summary ([Thread Otter](https://www.threadotter.com/subreddit-rules/anime), read 2026-12-24).
- r/androidapps sends self-promotion to r/droidappshowcase, according to third parties
  ([Okara](https://okara.ai/blog/subreddits-that-allow-self-promotion), seen in search results on
  2026-12-24); read the rules in the subreddit before posting.
