# Spec 001: Store listing and organic growth

Status: in progress
Owner OK on the spec: 2026-12-25 · Owner OK on the plan: 2026-12-25

## Problem

People who look for an anime calendar on Google Play do not find BaKalendar: it has about 255
installs, no public rating and is missing from every generic search we tried. Those who do reach the
listing see a generic text, and images of an interface that no longer exists.

## Value

More of the right people find the app and know what they are installing. It worked if BaKalendar
appears in generic searches and the listing converts better than its baseline (see Measurement).
Product verdict: **build it**, starting with the texts, which need no app release.

## Research

Measured on 2026-12-24 on the public store unless noted.

### Current listing

- Version 1.8, published on 2026-10-08, is the live one and the one in `app/build.gradle`, so the
  code read for this spec is what users have.
- Spanish has its own text. Portuguese does not: Google shows an automatic translation.
- The 4 screenshots and the feature graphic show the old interface and covers of real anime
  (Demon Slayer, Mashle, Tonikawa, Overlord and others).

### Searches

36 different queries, 42 counting countries (listed at the end): BaKalendar is in none of the 10 to 50
results each one returned, and it does appear for "bakalendar". What matters for choosing words:

| Query | What Google Play shows first |
|---|---|
| "calendario anime" (ES, MX), "calendário anime" (BR) | Calendars like ours: Anime Calendar (797 installs), MeronPan (9,224), MangaNews (266) |
| "horario anime" (ES, MX) | Calendars and clocks: Anime Calendar, MeronPan, AniTime |
| "anime schedule", "anime airing schedule" (US) | Mostly schedules: Akira (1,386 installs), AniDex (319), after MyAnimeList |
| "anime calendar" (US) | Small calendars, mixed with unrelated apps |
| "estrenos anime", "temporada anime" (ES, MX) | Crunchyroll and streaming apps |
| "lançamentos anime", "animes da temporada" (BR) | Streaming apps of 1–2 million installs; LiveChart is third in the second one |
| "lista anime", "anime tracker", "seguimiento anime" | List managers; BaKalendar is not one |

- Small apps do rank in calendar searches, so size alone does not keep us out.
- **The current title already says "Anime calendar" and does not rank for it in the US.** A new title
  is necessary in Spanish and Portuguese, but no title guarantees a position.
- Google web autocomplete completes "calendario anime", "estrenos anime", "calendário de animes" and
  "anime schedule" with a season, month or year ("calendario anime invierno 2027"). It shows how
  people search, not how many.

### Policies

- Title, icon and developer name cannot mention price or ranking, and descriptions cannot repeat
  keywords ([metadata](https://support.google.com/googleplay/android-developer/answer/9898842?hl=en)).
- The listing must use own or licensed content; "the safest approach is to create something that's
  original", and modifying protected content may still be a violation
  ([intellectual property](https://support.google.com/googleplay/android-developer/answer/9888072?hl=en)).
- 2 to 8 phone screenshots; at least 4 of 1080×1920 to be eligible for recommendations with images
  ([preview assets](https://support.google.com/googleplay/android-developer/answer/9866151?hl=en)).
- In-app review: after enough use, no question before it, no button that triggers it; the quota is
  not public and may hide the dialog
  ([Android docs](https://developer.android.com/guide/playcore/in-app-review)).

### Is what the listing says true?

| Claim | Evidence |
|---|---|
| Weekly calendar, own timezone, favourites only | `model/WeekSchedule.kt`, `views/calendar/CalendarViewModel.kt` |
| Whole season, continuing series, countdown | `data/season/SeasonRefresher.kt`, `model/AnimeSchedule.kt` |
| Search by title, genre filter, two orders, two views | `model/GenreFilter.kt`, `views/season_list/SeasonAnimeFragment.kt` |
| One daily reminder with the next 24 hours, only when a favourite airs | `notifications/FavouritesAiringWorker.kt`, `FavouritesNotifier.kt` |
| Favourites survive the end of the season | `SeasonRefresher.refreshSeason` |
| Trailer, related, recommendations, episodes, platforms | `views/anime_detail/AnimeDetailFragment.kt` |
| Season and calendar offline | Room cache; related, recommendations and episodes need a connection |
| No ads, no account | No ads, analytics or login dependency in `app/build.gradle` |

Left out on purpose because it is not true or not certain: "alert for each episode", "at 10:00" (the
system may delay it), "search in your language" (only the main title is searched), "all platforms in
your country" and "we collect no data" (`policy.md` is a generic template that does not say so).

## Decisions

- Nothing is published without the owner's OK (*`CLAUDE.md`, rule 2*).
- The listing does not promise the app in Spanish or Portuguese until that version is published
  (*owner's brief, 2026-12-24*).
- The texts are published first, without waiting for the images or the translation (*owner, 2026-12-25*).
- The Spanish and Portuguese texts say that the app is still in English (*owner, 2026-12-25*).
- The drawn character of the icon and the backgrounds may stay: the owner paid an artist for it (*owner,
  2026-12-25*). The written permission for commercial use is still to be located.
- The screenshots show real anime with their covers, accepting the risk that Google rejects them or a
  rights holder complains (*owner, 2026-12-25*). Own covers and invented titles were the recommendation.
- A spec for the season website follows the listing (*owner, 2026-12-25*).

## Proposal

### 1. Keywords

| Language | Title | Short description and text | Why |
|---|---|---|---|
| Spanish | calendario, anime | horarios, estrenos, temporada, en emisión, próximo episodio | "calendario" and "horario" bring up apps like ours; "estrenos" and "temporada" belong to streaming apps, so they are secondary |
| English | anime, schedule | seasonal anime, calendar, countdown, airing, reminder | "schedule" searches show more real schedule apps than "calendar"; "calendar" stays in the short description |
| Portuguese | calendário, anime | animes da temporada, horários, lançamentos, contagem regressiva | "calendário" has direct rivals; "lançamentos" is dominated by streaming apps |

Discarded: "BaKalendar: Calendario de Anime" (31 characters) and "BaKalendar: Calendário de Animes"
(32) do not fit; "BaKalendar: Guia de Animes" fits, but that search shows trackers and streaming
apps; "tracker", "lista" and "ver anime" describe something the app does not do.

### 2. Texts

### Spanish (upload to es-ES and es-419)

Title (28/30):

```text
BaKalendar: Calendario Anime
```

Short description (79/80):

```text
Horarios de anime en tu hora local, estrenos de temporada y recordatorio diario
```

Full description (1577/4000, version for today):

```text
BaKalendar es un calendario de anime sencillo: mira qué series están en emisión esta temporada, qué día sale el próximo episodio y a qué hora es donde vives.

Calendario semanal
Los episodios de los próximos siete días, de lunes a domingo y ordenados por hora. Puedes ver todas las series o solo tus favoritas.

Toda la temporada en una lista
• Estrenos de la temporada y series que continúan de temporadas anteriores
• Cuenta atrás hasta el próximo episodio
• Búsqueda por título, filtro por género y orden por popularidad o por próximo episodio
• Vista de tarjetas o lista compacta

Recordatorio diario de tus favoritos
Marca tus series con la estrella y permite las notificaciones: recibirás un único aviso al día con los favoritos que tienen episodio en las próximas 24 horas y su hora. Tus favoritos se conservan cuando acaba la temporada.

Ficha de cada anime
Sinopsis, puntuación, estudio, tráiler, series relacionadas y recomendaciones. En la lista de episodios verás los ya emitidos, la fecha prevista de los siguientes y en qué plataformas está la serie.

Sin anuncios y sin crear una cuenta
La temporada se guarda en el móvil, así que puedes consultar el calendario sin conexión.

Conviene saber
• De momento la app está en inglés.
• Las horas son las de la emisión en Japón, convertidas a tu zona horaria. Cada plataforma puede publicar el episodio más tarde.
• BaKalendar no reproduce episodios: te dice cuándo salen y dónde encontrarlos.
• Los datos proceden de MyAnimeList a través de Tenrai, una API no oficial. BaKalendar no está afiliada a ninguno de los dos.
```

**Depends on the translation.** Once the app is published in this language, replace "De momento la app está en inglés." with the line below (1614/4000 in total). Its second sentence is provisional: it depends on whether spec 002 ends up translating genres and synopses:

```text
La app está en español. Las sinopsis y los géneros aparecen en inglés.
```

### English (en-US, the default)

Title (26/30):

```text
BaKalendar: Anime Schedule
```

Short description (77/80):

```text
Seasonal anime calendar: episode countdowns in your time and a daily reminder
```

Full description (1389/4000):

```text
BaKalendar is a simple anime schedule: see which shows are airing this season, which day the next episode comes out and what time that is where you live.

Weekly anime calendar
The episodes of the next seven days, Monday to Sunday, sorted by time. See every show or only your favorites.

The whole season in one list
• New shows of the season and series continuing from earlier ones
• Countdown to the next episode
• Search by title, filter by genre, and sort by popularity or by next episode
• Big cards or a compact list

A daily reminder for your favorites
Star your shows and allow notifications: you will get a single notification a day with the favorites that have an episode in the next 24 hours, and when. Your favorites stay when the season ends.

A page for every anime
Synopsis, score, studio, trailer, related series and recommendations. The episode list shows what has aired, the expected dates of what is next and which platforms have the series.

No ads and no account
The season is saved on your phone, so you can check the calendar offline.

Good to know
• Times are those of the Japanese broadcast, converted to your timezone. Each platform may release the episode later.
• BaKalendar does not play episodes: it tells you when they come out and where to find them.
• Data comes from MyAnimeList through Tenrai, an unofficial API. BaKalendar is not affiliated with either.
```

### Brazilian Portuguese (pt-BR)

Title (28/30):

```text
BaKalendar: Calendário Anime
```

Short description (73/80):

```text
Animes da temporada, horários no seu fuso e lembrete diário dos favoritos
```

Full description (1557/4000, version for today):

```text
O BaKalendar é um calendário de animes simples: veja quais séries estão em exibição nesta temporada, em que dia sai o próximo episódio e a que horas é aí onde você mora.

Calendário semanal
Os episódios dos próximos sete dias, de segunda a domingo e em ordem de horário. Veja todas as séries ou só as suas favoritas.

A temporada inteira em uma lista
• Lançamentos da temporada e séries que continuam de temporadas anteriores
• Contagem regressiva até o próximo episódio
• Busca por título, filtro por gênero e ordenação por popularidade ou por próximo episódio
• Cartões grandes ou lista compacta

Lembrete diário dos seus favoritos
Marque suas séries com a estrela e permita as notificações: você recebe um único aviso por dia com os favoritos que têm episódio nas próximas 24 horas e o horário. Seus favoritos continuam salvos quando a temporada termina.

Página de cada anime
Sinopse, nota, estúdio, trailer, séries relacionadas e recomendações. Na lista de episódios você vê os que já foram ao ar, a data prevista dos próximos e em quais plataformas a série está.

Sem anúncios e sem criar conta
A temporada fica salva no celular, então você pode consultar o calendário sem conexão.

Bom saber
• Por enquanto, o app está em inglês.
• Os horários são os da exibição no Japão, convertidos para o seu fuso. Cada plataforma pode lançar o episódio mais tarde.
• O BaKalendar não reproduz episódios: ele diz quando saem e onde encontrá-los.
• Os dados vêm do MyAnimeList por meio da Tenrai, uma API não oficial. O BaKalendar não é afiliado a nenhum dos dois.
```

**Depends on the translation.** Once the app is published in this language, replace "Por enquanto, o app está em inglês." with the line below (1591/4000 in total). Its second sentence is provisional: it depends on whether spec 002 ends up translating genres and synopses:

```text
O app está em português. As sinopses e os gêneros aparecem em inglês.
```

### 3. Screenshots

Six portrait screenshots of 1080×1920 with a short caption above the real interface of the published
version, with real anime of the current season. To limit the risk, covers appear only inside the interface,
never cut out, enlarged or used as decoration, and the feature graphic is redone without covers. If Google
or a rights holder objects, the images are replaced with invented titles and our own covers.

| # | Screen | Spanish | English | Portuguese |
|---|---|---|---|---|
| 1 | Weekly calendar, today's tab | ¿Qué anime sale hoy? | What anime airs today? | Que anime sai hoje? |
| 2 | Season in compact list, with countdowns | Toda la temporada, con cuenta atrás | The whole season, with countdowns | A temporada toda, com contagem regressiva |
| 3 | Daily notification with three favourites | Un aviso al día con tus favoritos | One daily reminder for your favorites | Um aviso por dia com seus favoritos |
| 4 | Detail, next episode card | El próximo episodio, en tu hora | The next episode, in your time | O próximo episódio, no seu horário |
| 5 | Detail, Episodes tab | Episodios emitidos y fechas previstas | Aired episodes and expected dates | Episódios exibidos e datas previstas |
| 6 | Filters sheet | Filtra por género y ordena a tu gusto | Filter by genre, sort your way | Filtre por gênero e ordene como quiser |

**Depends on the translation:** until it is published, the Spanish and Portuguese sets have a
translated caption over the English interface. They are captured again when the app is translated.

### 4. In-app review (design only)

- **When:** on coming back to the season list after closing the weekly calendar or a detail, once the
  user has at least 3 favourites, has opened the app on at least 5 different days and installed it at
  least 14 days ago.
- **Never:** in the first session, right after starring (the notification permission may appear),
  when the app was opened from the notification, or if that session showed a loading error.
- **How often:** our own limit of one attempt every 120 days, on top of Google's quota.
- **How:** Google's dialog as it is, with no question before it. The app cannot know whether it was
  shown or what the user did, and must carry on the same way.
- The menu may also have "Rate BaKalendar", which opens the store listing, not the dialog.
- It needs Google's review library, local counters in preferences (no database change) and a new look at
  the data safety form.
- **Expectation:** LiveChart and MeronPan have about 0.8–0.9 ratings per 100 installs. With 255
  installs that is 2 or 3 ratings: the dialog helps once installs grow, not before.

### 5. Organic actions outside the store

| Order | Action | Impact | Effort | Notes |
|---|---|---|---|---|
| 1 | Season calendar website in three languages, one page per season, linking to the app | High, slow | M | Matches how people search. Static page with titles, days and times, no covers or synopses, built from Tenrai a few times a day. `bakalendar.github.io` answers 404, so it may be free to use. Own spec. Ready by early March for the spring 2027 season |
| 2 | Link to Google Play from the README, and app directories such as AlternativeTo | Low | S | Once, after the new listing is live |
| 3 | Communities: r/droidappshowcase, and Spanish and Brazilian anime Discords or forums | Medium, short-lived | S per post | Published by the owner, with each community's rules read that day and moderators asked first. r/androidapps sends promotion to r/droidappshowcase according to third parties; r/anime needs permission |
| 4 | Share "my season" as an image from the app | Medium | M | Belongs to spec 003 |
| 5 | Instagram | Low at first | L | Median reach under 1,000 followers is 23–134 per post (`docs/knowledge/instagram.md`) |

### 6. Measurement

- **Searches:** repeat the 42 searches on the day of the change and 2, 4 and 8 weeks later, from the same
  kind of connection.
- **Play Console:** compare the 28 days before with days 29–56 after, by country and by traffic source.
- **Targets at 8 weeks:** in the first 30 results of at least one generic search per language; store
  listing conversion above the baseline; day-30 retention no worse. If no search improves, the next lever
  is retention and installs from outside, not another title.
- No A/B test yet: telling 25% from 30% conversion takes about 1,250 visitors per variant.

Needed from the owner, last 90 days unless noted:

1. Store listing visitors, installs and conversion, by country, language and traffic source.
2. Search terms that bring visitors, if Play Console shows any.
3. Active devices now, and installs and uninstalls per month.
4. Retention on days 1, 7 and 30.
5. Ratings and reviews, including those without a public average.
6. Crash and ANR rates of version 1.8.
7. Languages with a listing of their own, and the tags chosen.

## Assumptions

- The text says that the app is in English. It may cost some installs, but language is a common complaint
  in reviews of similar apps and a surprise costs a bad rating.
- "Free" is not mentioned: Google Play already shows it, and the policy restricts price claims.
- The same Spanish text serves Spain and Latin America; it is uploaded to both languages so that neither
  depends on a fallback.
- The category stays Entertainment. Tags are reviewed in Play Console, whose list is not public.
- Texts and images may be published at different times; texts go first because the winter season starts in
  January.
- The review thresholds (3 favourites, 5 days, 14 days, 120 days) are our judgement; there is no usage
  data to derive them from.

## Acceptance criteria

- [ ] The public listing in Spanish (Spain and Latin America), English and Brazilian Portuguese shows the
      agreed title, short and full description, with no automatic translation notice.
- [ ] Titles have at most 30 characters, short descriptions 80 and full descriptions 4,000.
- [ ] Every feature named in the listing works in the version published at that moment.
- [ ] No text or image offers the app in Spanish or Portuguese before that version is published; when it
      is, the marked line and the screenshots of that language are replaced.
- [ ] Each language has at least 4 screenshots of 1080×1920 of the current interface with its captions.
- [ ] Covers appear in the screenshots only as part of the app's interface, and the feature graphic has none.
- [ ] The Play Console baseline and the results of the 42 searches are saved before the change, and compared at
      8 weeks.
- [ ] The in-app review has an agreed design, ready for its own implementation spec.

## Out of scope

- Implementing the in-app review, the translation (spec 002) and app features (spec 003).
- Building the website, posting in communities and the Instagram account.
- Paid ads, and buying or exchanging reviews.
- Rewriting `policy.md`, although its generic text should be reviewed.

## Plan

| # | Step | Files | How it is checked | Criterion |
|---|---|---|---|---|
| 1 | Script that repeats the 42 searches, and its first result saved as the baseline | `scripts/store_rank.py`, `docs/store/` | It finds BaKalendar for "bakalendar" and reproduces the 42 searches | Baseline |
| 2 | Owner sends the Play Console data; the baseline goes to knowledge | `docs/knowledge/store.md` | The seven items are there or marked as not available | Baseline |
| 3 | Owner pastes the texts in Play Console and publishes them, with exact steps from Claude | none | The script reads the public listing in the four languages and compares it with this spec | Texts, lengths, true features, no translation promise |
| 4 | Six screenshots per language and the feature graphic, shown to the owner before use | `docs/store/` | 1080×1920; current interface; covers only inside it | Images |
| 5 | Owner uploads the images | none | The public listing shows the new images in each language | Images |
| 6 | Spec for the in-app review and spec for the season website | `docs/specs/` | The owner's OK on each | Review design |
| 7 | Repeat the searches at 2, 4 and 8 weeks, and compare Play Console at 8 | `docs/store/`, `docs/knowledge/store.md` | Results next to the baseline | Baseline |

When spec 002 is published, the marked lines and the Spanish and Portuguese screenshots are replaced.

Risks: Google may reject the images or, in the worst case, suspend the app; texts and images are therefore
sent separately, so that a rejection of the images does not hold back the texts. The new title may not
improve the position.

## Verification

Pending.

## Appendix: the 42 searches

- United States, in English: anime schedule, anime calendar, anime tracker, seasonal anime, anime countdown, anime release dates, anime airing, upcoming anime, anime episode reminder, anime notifications, simulcast, anime release schedule, anime airing schedule.
- Spain, in Spanish: calendario anime, calendario de anime, estrenos anime, horario anime, seguimiento anime, temporada anime, anime en emision, proximos episodios anime, lista anime, recordatorio anime, guia anime, calendario animes.
- Mexico, in Spanish: calendario anime, estrenos anime, horario anime, temporada anime.
- Brazil, in Portuguese: calendário anime, calendario anime, calendário de animes, lançamentos anime, temporada anime, animes da temporada, horário anime, lista de animes, próximos episódios anime, acompanhar animes, guia de animes, animes lançamentos, calendário animes.
