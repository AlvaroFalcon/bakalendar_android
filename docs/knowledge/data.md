# Knowledge: data (API, cache and content rights)

Facts about data that are not obvious from the code. Each bullet states one fact with concrete
numbers or identifiers and says where it comes from. Update a fact in place when it changes; don't
append contradictions.

Sources: *measured on YYYY-MM-DD* · *official docs* (link) · *verified in local tests / CI run* ·
*owner decision on YYYY-MM-DD*. Volatile facts (prices, limits, third-party behaviour) end with
"re-check before relying on it".

## Tenrai (the only source)
- All data comes from Tenrai, an unofficial MyAnimeList API with the Jikan v4 schema. The app does
  not use AniList (*verified in the code, 2026-12-24*). Migration notes:
  [MIGRATION_JIKAN_TO_TENRAI](../MIGRATION_JIKAN_TO_TENRAI.md).
- Public limits: 4 requests/s, 120/min, 40,000/day per IP; a 429 carries `Retry-After`. Server keys
  are not allowed in client apps (*official docs, read 2026-10; re-check before relying on it*).
- `seasons/upcoming` and `seasons/{year}/{season}` (tried `seasons/2027/winter`) answer 200 with data
  (*measured on 2026-12-24*).
- Text is only in English: `lang`, `language`, `locale` and `Accept-Language: es` all return the
  English synopsis. Of 100 current-season anime none had a Spanish title; 86 had an English one
  (*measured on 2026-12-24*).
- `/genres/anime` lists 78 genres, themes and demographics. `broadcast.string` can also be "Not scheduled
  once per week", "Sundays at Unknown" or null, and `duration` follows "N hr N min per ep" or "Unknown"
  (*measured on 2026-12-24*).
- Personal and commercial use, caching and display are allowed. From 2027-01-01 the data may not be
  used to train AI models. Artwork and descriptions belong to their owners and are not licensed by
  Tenrai. The service can stop without notice ([terms](https://tenrai.org/terms), read 2026-12-24;
  re-check before relying on it).

## Alternatives
- AniList forbids its API in competing anime list or tracker services, so it is not a fallback
  without written permission ([terms](https://docs.anilist.co/guide/terms-of-use), read 2026-12-24).
- The official MyAnimeList API needs a client ID and restricts commercial apps
  ([agreement](https://myanimelist.net/static/apiagreement.html), read 2026-12-24).
- TMDB has translated data and is free for non-commercial use with attribution
  ([FAQ](https://developer.themoviedb.org/docs/faq), read 2026-12-24); matching its entries to
  MyAnimeList ids is not solved.
- TMDB also forbids using its content with AI applications and caching it for more than 6 months
  ([terms](https://www.themoviedb.org/api-terms-of-use), read 2026-12-24).
- ML Kit translation keeps the text on the phone but sends device, app and usage data and an
  installation identifier to Google, so "no data collected" would stop being true
  ([data disclosure](https://developers.google.com/ml-kit/android-data-disclosure), read 2026-12-24).
- ML Kit translation 17.0.3 adds about 6.8 MB compressed on 64-bit ARM, against a 5.1 MB signed bundle
  (*measured on 2026-12-24*), plus about 30 MB per language model
  ([docs](https://developers.google.com/ml-kit/language/translation/android), read 2026-12-24).

## Schedules and cache
- `anime.page` is not an API page: it is the position in the season, and `page = 0` marks a favourite
  kept from outside the current season (*verified in the code, 2026-12-24*).
- `SeasonRefresher` deletes everything outside the current season except favourites, so any other
  season stored in the `anime` table would be wiped on the next refresh (*verified in the code,
  2026-12-24*).
- MyAnimeList broadcast times are JST, and describe the Japanese broadcast, not when a streaming
  platform publishes the episode (*verified in the code, 2026-12-24*).
- Broadcast day and time exist for 41 of the 42 fall 2026 TV series now airing, but for only 68 of all
  136 titles airing: ONA releases usually have none. 68 of 70 winter 2027 TV series already have them
  (*measured on 2026-12-24*).
- `status` stays "Currently Airing" for a while after the finale, so `nextEpisodeAt` also stops at
  `aired.to`, which 25 of the 136 titles airing already have (*verified in the code and measured,
  2026-12-25*).
- Removing a favourite deletes its whole row in `user_anime_preferences`, and adding one replaces it:
  any other user data stored there would be lost (*verified in the code, 2026-12-24*).
- `status` is compared as English text ("Finished Airing", "Not yet aired"), so API values must be
  translated only when displayed, never when stored (*verified in the code, 2026-12-24*).
