# Spec 002: app texts in English, Spanish and Brazilian Portuguese

Status: done
Owner OK on the spec: 2026-12-25 · Owner OK on the plan: 2026-12-25

## Problem

The interface is only in English. Spanish and Portuguese speakers, who already see the Play listing
in their language, open the app and find English menus, notifications, genres and synopses. Some of
the English texts also read oddly ("Prepare yourself!", "Search something…").

## Value

About 1 in 5 Spanish and Portuguese reviews of similar apps mention the language, almost always to
ask for it (`docs/knowledge/product.md`). We will know it worked if installs and retention in
Spanish- and Portuguese-speaking countries improve in Play Console, which only the owner sees, and if
no review asks for the language.

Product verdict: **build a smaller version**. Translate the interface and the closed API lists (most
of the value, no new dependency, size M), and hand the synopsis over to Google Translate instead of
embedding a translator. An embedded one is reconsidered if users ask for it.

## Research

### Inventory: where each text comes from

| Origin | What | Today | Proposal |
|---|---|---|---|
| `values/strings.xml` | 88 texts (each plural form counted) | English | Translate, see the table below |
| API, closed lists | genres, themes, demographics, type, status, season, source, age rating, relation | English, shown raw | Translate when shown (137 values) |
| API, text with a pattern | `aired.string`, `broadcast.string`, `duration` | English, shown raw | Rebuild from the structured fields |
| API, free text | synopsis, in the detail and also in list cards and rows | English | Button in the detail; lists stay in English |
| API, names | anime, episode, studio and platform names | As they come | Stay as they come |
| Android and Java | dates, times, weekday names, thousands | Device locale, even when the texts are in English | Same language as the texts |
| Layouts and menus | nothing loose: every `android:text` uses a resource (`tools:text` is never shipped) | – | – |

Text assembled in Kotlin, which ignores word order and grammar:

- `AnimeSchedule.kt`: the countdown joins two parts with a fixed comma.
- `AnimeDetailFragment.kt`: "Fall 2026" is the capitalised API value plus the year.
- `EpisodesAdapter.kt`: the date pattern `EEE d MMM, HH:mm` is fixed, so it is always 24-hour and
  day-first, whatever the user's language.
- `RelatedAdapter.kt`: the screen reader description is `"$relation: $name"`, so in "You might also
  like", which has no relation, it reads ": Name".
- `FavouritesNotifier.kt`: the time is "16:00" or "Sat 01:05", which gives "coming out at Sat 01:05".

Found on the way:

- **Translating the genre chips as they are would break the filter**: `SeasonAnimeFragment.renderGenres`
  uses the chip's visible text as the genre's key. The API value has to be kept apart from the label.
- The star in the lists always says "Add to favorites" to a screen reader, even when it would remove it.
- `getNextBroadcastString` shows `broadcast.string` raw when there is no next episode, so the lists
  can show "Fridays at 23:00 (JST)" or "Not scheduled once per week" in English.

### Measured on 2026-12-24

- In a sample of 322 anime from the current season and three past ones, every type, source, status, season, rating,
  genre, theme and demographic is in the tables below; `/genres/anime` lists 78 genres, themes and
  demographics, all covered. Source and type also include the values the API documentation lists but the
  sample did not. Relation values come from the app's own ordering list; related manga formats are the
  usual MyAnimeList ones and were not checked against the API.
- `duration` always follows "N hr N min per ep", "N min", "N sec" or "Unknown". `broadcast.string` is a
  day and time in JST, "Not scheduled once per week", "Sundays at Unknown" or null.
- The current season, with continuing series, has 247 anime and 86,462 characters of synopsis.
- The ML Kit translation library (17.0.3, the latest, August 2024) carries a native library of 16 MB for
  64-bit ARM, about 6.8 MB compressed. The whole signed bundle of the latest releases is 5.1 MB.

### Synopsis: options

| | Google Translate app (recommended) | ML Kit in the app | AI on a server | TMDB |
|---|---|---|---|---|
| What the user sees | A button opens Google Translate with the text; the original stays in the app | "Translate" / "View original" in place | Already translated | Already translated, when there is a translation |
| Quality | That of the Google Translate app, normally with a connection | That of Google Translate's offline mode; Google calls it "casual and simple" [1] | Best expected, not measured | Written by people, but coverage of new series is unknown, and it is not the same text |
| App size | Nothing | About +7 MB of download, more than the app today | Nothing | Nothing |
| Language download | None by us | About 30 MB per language model, Wi-Fi recommended [2] | None | None |
| Privacy | No SDK. The synopsis, which is public, goes to another app when the user taps | The text stays on the phone, but the SDK sends device, app and usage data and an installation identifier to Google [3]: "no data collected" stops being true | No user data needed, but one more server sees requests | One more service sees requests |
| Rights and terms | The user translates for themselves | "Powered by Google Translate" badge and disclaimer required [4] | We would publish translated copies of texts whose rights Tenrai does not license | Free only for non-commercial use; logo and notice; an API key in a public repository; forbids use with AI applications [5] |
| Upkeep | Very low | Library updates and model management | Server, scheduled job, cost and failures. The volume is small: two languages are about 173,000 characters | Matching MyAnimeList seasons to TMDB, which often groups them in one show |

[1] [ML Kit translation](https://developers.google.com/ml-kit/language/translation) ·
[2] [Android guide](https://developers.google.com/ml-kit/language/translation/android) ·
[3] [Data disclosure](https://developers.google.com/ml-kit/android-data-disclosure) and
[terms](https://developers.google.com/ml-kit/terms) ·
[4] [Usage guidelines](https://developers.google.com/ml-kit/language/translation/translation-terms) and
[attribution](https://cloud.google.com/translate/attribution) ·
[5] [TMDB terms](https://www.themoviedb.org/api-terms-of-use). All read on 2026-12-24.

**Recommendation: open Google Translate.** It gives Spanish and Portuguese speakers a way to read the
synopsis without growing the app or changing the data safety form. The price is that the
translation is not shown inside the app. Android has a standard way to pass text to another app
(`ACTION_PROCESS_TEXT`); without Google Translate installed, the button opens its website. Neither
path has been tried on a phone yet, so that is the first thing to check when implementing it.

ML Kit is the second choice, if reading the translation inside the app is worth the size and the
change in the Play form. No translation quality was measured for any option.

### Choosing the language

- Android picks the language from the system by itself once the translations exist.
- On Android 13 or later, the per-app selector in the system settings only needs
  `generateLocaleConfig` in Gradle and a file naming the default language
  ([docs](https://developer.android.com/guide/topics/resources/app-languages), read 2026-12-24). It is
  worth it: nearly free, no new screen, and useful for people who keep the phone in English.
- A selector inside the app would also reach Android 8 to 12, but needs a newer AppCompat (1.6 or
  later; the app has 1.4.1) and a settings screen that does not exist. Not worth it now.

## Decisions

- Interface texts live in Android resources; API values are translated only when shown, and an
  unknown one is shown as it comes (*owner's starting idea, 2026-12-24*).
- Anime titles stay as they come (*owner's starting idea, 2026-12-24*).
- This spec owns the glossary and the tone for the store and feature sessions (*owner, 2026-12-24*).

- The synopsis opens in Google Translate; ML Kit is not embedded (*owner, 2026-12-25*).
- The glossary, with the terms marked [D1] to [D10], and the new English texts are approved as in the
  tables (*owner, 2026-12-25*).
- After a review of the screens: shorter countdown in lists, "(tu hora)" as in the alerts, "Avisos a su
  hora" instead of "Avisos puntuales" (which also means "occasional"), and English types, statuses and
  relations with only the first word capitalised (the tables keep the API value) (*owner, 2027-01-02*).

## Glossary and tone

- Spanish: informal "tú", never "vosotros" or "ustedes" (use the singular), and words that work in both
  Spain and Latin America. Portuguese: "você", Brazilian vocabulary.
- Short, friendly sentences without exclamation marks. Say what happened and what to do next.
- Only the first word of a title or button is capitalised.
- Words that fans leave in Japanese or English stay (isekai, seinen, OVA, spin-off).

| Mark | Term | Chosen | Alternative and why it is in doubt |
|---|---|---|---|
| D1 | episode (es) | episodio | "capítulo" is as common in speech, but also means a manga chapter |
| D2 | trailer (es) | tráiler | "avance"; "tráiler" is understood everywhere |
| D3 | seasons | invierno, primavera, verano, otoño | They are Japan's seasons, reversed in South America; press in Spanish and Portuguese uses them this way ("temporada de otoño 2025", "Temporada de Outono 2025"). Alternative: months |
| D4 | Slice of Life | Vida cotidiana / Cotidiano | "Recuentos de la vida" is known in Latin America and odd in Spain; "Slice of life" untranslated |
| D5 | Suspense (es) | Intriga | "Suspense" in Spain, "suspenso" in Latin America; "intriga" works in both |
| D6 | CGDCT, Mahou Shoujo | Chicas adorables, Chicas mágicas / Garotas fofas, Garotas mágicas | Leave the original terms, which fans know |
| D7 | Crossdressing | Crossdressing | "Travestismo" can sound judgemental |
| D8 | Delinquents (es) | Pandilleros | "Delincuentes" suggests criminals, not rebellious students |
| D9 | to add (es) | añadir | "agregar" is more common in Latin America; both are understood |
| D10 | Novel (pt) | Romance (livro) | "Romance" alone is the correct word, but reads as the genre |

### Interface texts

"=" means the English text does not change; changes are in bold (22 of 88).

| Resource | English now | English after | Spanish | Brazilian Portuguese |
|---|---|---|---|---|
| `app_name` | BaKalendar | = | BaKalendar | BaKalendar |
| `all_tab_title` | All | = | Todos | Todos |
| `favorites_tab_title` | Favorites | = | Favoritos | Favoritos |
| `menu_open` | Open menu | = | Abrir menú | Abrir menu |
| `menu_season` | This season | = | Esta temporada | Esta temporada |
| `menu_calendar` | Weekly calendar | = | Calendario semanal | Calendário semanal |
| `drawer_subtitle` | Anime season calendar | **Your anime season calendar** | Tu calendario de la temporada de anime | Seu calendário da temporada de animes |
| `back` | Back | = | Atrás | Voltar |
| `search_view_placeholder` | Search something… | **Search by title** | Buscar por título | Buscar por título |
| `search_clear` | Clear search | = | Borrar búsqueda | Limpar busca |
| `search_no_results` | No anime matches your search or filter. | **No anime matches your search or filters.** | Ningún anime coincide con tu búsqueda o tus filtros. | Nenhum anime corresponde à sua busca ou aos filtros. |
| `favorites_empty` | Tap the star on an anime to add it to your favorites. | = | Toca la estrella de un anime para añadirlo a tus favoritos. | Toque na estrela de um anime para adicioná-lo aos favoritos. |
| `show_as_list` | Show as list | = | Ver como lista | Ver como lista |
| `show_as_cards` | Show as cards | = | Ver como tarjetas | Ver como cartões |
| `filters` | Filters | = | Filtros | Filtros |
| `filters_clear` | Clear | **Reset** | Restablecer | Limpar |
| `sort_by` | Sort by | = | Ordenar por | Ordenar por |
| `sort_popularity` | Popularity | = | Popularidad | Popularidade |
| `sort_next_episode` | Next episode | = | Próximo episodio [D1] | Próximo episódio |
| `genres` | Genres | = | Géneros | Gêneros |
| `airing_days.one` | %d day | = | %d día | %d dia |
| `airing_days.other` | %d days | = | %d días | %d dias |
| `airing_hours.one` | %d hour | = | %d hora | %d hora |
| `airing_hours.other` | %d hours | = | %d horas | %d horas |
| `airing_minutes.one` | %d minute | = | %d minuto | %d minuto |
| `airing_minutes.other` | %d minutes | = | %d minutos | %d minutos |
| `one_value_airing` | Next Episode in %1$s | **Next in %1$s** | Próximo en %1$s | Próximo em %1$s |
| `two_values_airing` | Next episode in %1$s, %2$s | **Next in %1$s, %2$s** | Próximo en %1$s y %2$s | Próximo em %1$s e %2$s |
| `season_load_error` | Couldn't load this season. Check your connection and try again. | **Couldn't load the season. Check your connection and try again.** | No se pudo cargar la temporada. Revisa tu conexión e inténtalo de nuevo. | Não foi possível carregar a temporada. Verifique sua conexão e tente de novo. |
| `detail_load_error` | Couldn't load this anime. Check your connection and try again. | = | No se pudo cargar este anime. Revisa tu conexión e inténtalo de nuevo. | Não foi possível carregar este anime. Verifique sua conexão e tente de novo. |
| `episodes_error` | Couldn't load the episodes. Check your connection and try again. | = | No se pudieron cargar los episodios. Revisa tu conexión e inténtalo de nuevo. | Não foi possível carregar os episódios. Verifique sua conexão e tente de novo. |
| `offline_showing_cached` | No connection. Showing saved data. | **You're offline. Showing saved data.** | Sin conexión. Mostrando datos guardados. | Sem conexão. Mostrando dados salvos. |
| `retry` | Retry | **Try again** | Reintentar | Tentar de novo |
| `notification_title` | Prepare yourself! | **(one) New episode coming up / (other) New episodes coming up** | (one) Nuevo episodio en camino / (other) Nuevos episodios en camino | (one) Novo episódio a caminho / (other) Novos episódios a caminho |
| `notification_text.one` | A new episode of %1$s is coming out at %2$s! | **%1$s · %2$s** | %1$s · %2$s | %1$s · %2$s |
| `notification_text.other` | %3$d of your favorite anime have new episodes in the next 24 hours | **%d of your favorites have a new episode in the next 24 hours** | %d de tus favoritos tienen episodio nuevo en las próximas 24 horas | %d dos seus favoritos têm episódio novo nas próximas 24 horas |
| `notification_line` | %1$s · %2$s | = | %1$s · %2$s | %1$s · %2$s |
| `notification_channel_name` | Favorite anime airing | **New episodes of your favorites** | Episodios nuevos de tus favoritos | Episódios novos dos seus favoritos |
| `notification_channel_description` | Daily reminder of your favorite anime airing in the next 24 hours | **Daily reminder of the favorites airing in the next 24 hours** | Aviso diario con los favoritos que se emiten en las próximas 24 horas | Aviso diário com os favoritos que vão ao ar nas próximas 24 horas |
| `calendar_title` | Weekly calendar | = | Calendario semanal | Calendário semanal |
| `calendar_favorites_only` | Favorites only | = | Solo favoritos | Só favoritos |
| `calendar_empty_day` | Nothing airs this day. | **Nothing airs on this day.** | No se emite nada este día. | Nada vai ao ar neste dia. |
| `calendar_empty_day_favorites` | None of your favorites airs this day. | **None of your favorites air on this day.** | Ninguno de tus favoritos se emite este día. | Nenhum dos seus favoritos vai ao ar neste dia. |
| `anime_image_content_desc` | Anime image | **Cover image** | Imagen de portada | Imagem de capa |
| `favorite_button_content_desc` | Add to favorites | = | Añadir a favoritos | Adicionar aos favoritos |
| `detail_add_favorite` | Add to favorites | = | Añadir a favoritos [D9] | Adicionar aos favoritos |
| `detail_in_favorites` | In favorites | = | En favoritos | Nos favoritos |
| `detail_tab_overview` | Overview | = | Resumen | Visão geral |
| `detail_tab_episodes` | Episodes | = | Episodios | Episódios |
| `detail_next_episode` | Next episode | = | Próximo episodio | Próximo episódio |
| `detail_starts` | Premieres | = | Estreno | Estreia |
| `detail_when_local` | %1$s · %2$s your time | **%1$s · %2$s (your time)** | %1$s · %2$s (tu hora) | %1$s · %2$s (seu horário) |
| `detail_synopsis` | Synopsis | = | Sinopsis | Sinopse |
| `detail_no_synopsis` | No synopsis yet. | = | Aún no hay sinopsis. | Ainda não há sinopse. |
| `detail_read_more` | Read more | = | Leer más | Ler mais |
| `detail_read_less` | Show less | = | Mostrar menos | Mostrar menos |
| `detail_related` | Related | = | Relacionados | Relacionados |
| `detail_recommendations` | You might also like | = | También te puede gustar | Você também pode gostar |
| `detail_information` | Information | = | Información | Informações |
| `detail_open_mal` | View on MyAnimeList | = | Ver en MyAnimeList | Ver no MyAnimeList |
| `detail_score` | %1$.2f | = | %1$.2f | %1$.2f |
| `detail_rank` | #%1$d | = | #%1$d | #%1$d |
| `detail_episodes.one` | %d episode | = | %d episodio | %d episódio |
| `detail_episodes.other` | %d episodes | = | %d episodios | %d episódios |
| `watch_trailer` | Watch trailer | = | Ver tráiler [D2] | Ver trailer |
| `episodes_empty` | No episodes have aired yet. | = | Aún no se ha emitido ningún episodio. | Nenhum episódio foi ao ar ainda. |
| `episode_number` | EP | = | EP | EP |
| `episode_untitled` | Episode %1$d | = | Episodio %1$d | Episódio %1$d |
| `episode_expected` | Expected %1$s | = | Previsto: %1$s | Previsto: %1$s |
| `episode_filler` | Filler | = | Relleno | Filler |
| `episode_recap` | Recap | = | Recapitulación | Recapitulação |
| `watch_where_title` | Episode %1$d | = | Episodio %1$d | Episódio %1$d |
| `watch_where_subtitle` | Where to watch | = | Dónde ver | Onde assistir |
| `watch_where_note` | Availability depends on your country. | = | La disponibilidad depende de tu país. | A disponibilidade depende do seu país. |
| `watch_where_none` | No streaming platforms listed for this anime. | **No streaming platforms listed for this anime yet.** | Aún no hay plataformas de streaming para este anime. | Ainda não há plataformas de streaming para este anime. |
| `watch_on_mal` | View episode on MyAnimeList | = | Ver episodio en MyAnimeList | Ver episódio no MyAnimeList |
| `info_english_title` | English title | = | Título en inglés | Título em inglês |
| `info_japanese_title` | Japanese title | = | Título en japonés | Título em japonês |
| `info_status` | Status | = | Estado | Status |
| `info_aired` | Aired | **Air dates** | Emisión | Exibição |
| `info_broadcast` | Broadcast | **Japanese schedule** | Horario en Japón | Horário no Japão |
| `info_studios` | Studios | = | Estudios | Estúdios |
| `info_source` | Source | = | Origen | Origem |
| `info_duration` | Duration | = | Duración | Duração |
| `info_rating` | Rating | **Age rating** | Clasificación por edad | Classificação indicativa |
| `info_themes` | Themes | = | Temas | Temas |
| `info_demographic` | Demographic | = | Demografía | Demografia |
| `info_members` | Members | **MyAnimeList users** | Usuarios en MyAnimeList | Usuários no MyAnimeList |

`notification_title` becomes two texts, for one and for several episodes: Lint does not allow a plural
without its number in Portuguese, where "one" also covers zero. The two forms of `notification_text`
also become separate, because they take different values.

New texts:

| Use | English | Spanish | Brazilian Portuguese |
|---|---|---|---|
| Star, when it is already a favourite | Remove from favorites | Quitar de favoritos | Remover dos favoritos |
| Synopsis button (not shown in English) | – | Traducir con Google | Traduzir com o Google |
| Countdown with two parts | %1$s, %2$s | %1$s y %2$s | %1$s e %2$s |
| Season and year | %1$s %2$s | %1$s %2$s | %1$s %2$s |
| Dates, still airing | From %1$s | Desde el %1$s | Desde %1$s |
| Dates, still airing, without the day | From %1$s | Desde %1$s | Desde %1$s |
| Dates, finished | %1$s – %2$s | %1$s – %2$s | %1$s – %2$s |
| Schedule in Japan | %1$s, %2$s (Japan time) | %1$s, %2$s (hora de Japón) | %1$s, %2$s (horário do Japão) |
| Schedule without a time | %1$s, time to be confirmed | %1$s, hora por confirmar | %1$s, horário a confirmar |
| No weekly schedule | No fixed weekly schedule | Sin horario semanal fijo | Sem horário semanal fixo |
| Duration per episode | %1$s per episode | %1$s por episodio | %1$s por episódio |
| Duration units | %1$d h · %1$d min · %1$d s | %1$d h · %1$d min · %1$d s | %1$d h · %1$d min · %1$d s |

### API values

In English they are shown as the API sends them, with the season capitalised as today and only the first
word of types, statuses and relations capitalised.

**Type (`type`, and `media_type` of related entries)**

| API value | Spanish | Brazilian Portuguese |
|---|---|---|
| TV | TV | TV |
| Movie | Película | Filme |
| OVA | OVA | OVA |
| ONA | ONA | ONA |
| Special | Especial | Especial |
| TV Special | Especial de TV | Especial de TV |
| Music | Videoclip | Videoclipe |
| CM | Anuncio | Comercial |
| PV | Avance | Vídeo promocional |
| Manga | Manga | Mangá |
| Light Novel | Novela ligera | Light novel |
| Novel | Novela | Romance (livro) [D10] |
| One-shot | One-shot | One-shot |
| Doujinshi | Doujinshi | Doujinshi |
| Manhwa | Manhwa | Manhwa |
| Manhua | Manhua | Manhua |

**Status (`status`)**

| API value | Spanish | Brazilian Portuguese |
|---|---|---|
| Currently Airing | En emisión | Em exibição |
| Finished Airing | Finalizado | Finalizado |
| Not yet aired | Sin estrenar | Ainda não estreou |

**Season (`season`), shown as "Otoño 2026" / "Outono 2026"**

| API value | Spanish | Brazilian Portuguese |
|---|---|---|
| winter | Invierno [D3] | Inverno [D3] |
| spring | Primavera [D3] | Primavera [D3] |
| summer | Verano [D3] | Verão [D3] |
| fall | Otoño [D3] | Outono [D3] |

**Source (`source`)**

| API value | Spanish | Brazilian Portuguese |
|---|---|---|
| Original | Original | Original |
| Manga | Manga | Mangá |
| 4-koma manga | Manga 4-koma | Mangá 4-koma |
| Web manga | Manga web | Web mangá |
| Digital manga | Manga digital | Mangá digital |
| Novel | Novela | Romance (livro) [D10] |
| Light novel | Novela ligera | Light novel |
| Web novel | Novela web | Web novel |
| Visual novel | Novela visual | Visual novel |
| Game | Videojuego | Jogo |
| Card game | Juego de cartas | Jogo de cartas |
| Book | Libro | Livro |
| Picture book | Libro ilustrado | Livro ilustrado |
| Radio | Radio | Rádio |
| Music | Música | Música |
| Mixed media | Proyecto multimedia | Projeto multimídia |
| Other | Otro | Outro |
| Unknown | Desconocido | Desconhecido |

**Age rating (`rating`)**

| API value | Spanish | Brazilian Portuguese |
|---|---|---|
| G - All Ages | G · Todas las edades | G · Todas as idades |
| PG - Children | PG · Infantil | PG · Infantil |
| PG-13 - Teens 13 or older | PG-13 · A partir de 13 años | PG-13 · A partir de 13 anos |
| R - 17+ (violence & profanity) | R · A partir de 17 años (violencia y lenguaje fuerte) | R · A partir de 17 anos (violência e linguagem forte) |
| R+ - Mild Nudity | R+ · Desnudez leve | R+ · Nudez leve |
| Rx - Hentai | Rx · Hentai | Rx · Hentai |

**Relation (`relation`)**

| API value | Spanish | Brazilian Portuguese |
|---|---|---|
| Prequel | Precuela | Prequela |
| Sequel | Secuela | Sequência |
| Parent Story | Historia principal | História principal |
| Full Story | Historia completa | História completa |
| Side Story | Historia paralela | História paralela |
| Summary | Resumen | Resumo |
| Alternative Version | Versión alternativa | Versão alternativa |
| Alternative Setting | Universo alternativo | Universo alternativo |
| Spin-Off | Spin-off | Spin-off |
| Character | Personajes en común | Personagens em comum |
| Adaptation | Adaptación | Adaptação |
| Other | Otro | Outro |

**Genres (`genres`, `explicit_genres`)**

| API value | Spanish | Brazilian Portuguese |
|---|---|---|
| Action | Acción | Ação |
| Adventure | Aventura | Aventura |
| Avant Garde | Vanguardia | Vanguarda |
| Award Winning | Premiado | Premiado |
| Boys Love | Boys Love | Boys Love |
| Comedy | Comedia | Comédia |
| Drama | Drama | Drama |
| Fantasy | Fantasía | Fantasia |
| Girls Love | Girls Love | Girls Love |
| Gourmet | Gastronomía | Gastronomia |
| Horror | Terror | Terror |
| Mystery | Misterio | Mistério |
| Romance | Romance | Romance |
| Sci-Fi | Ciencia ficción | Ficção científica |
| Slice of Life | Vida cotidiana [D4] | Cotidiano [D4] |
| Sports | Deportes | Esportes |
| Supernatural | Sobrenatural | Sobrenatural |
| Suspense | Intriga [D5] | Suspense |
| Ecchi | Ecchi | Ecchi |
| Erotica | Erótico | Erótico |
| Hentai | Hentai | Hentai |

**Themes (`themes`)**

| API value | Spanish | Brazilian Portuguese |
|---|---|---|
| Adult Cast | Protagonistas adultos | Protagonistas adultos |
| Anthropomorphic | Antropomorfismo | Antropomorfismo |
| CGDCT | Chicas adorables [D6] | Garotas fofas [D6] |
| Childcare | Crianza | Cuidado infantil |
| Combat Sports | Deportes de combate | Esportes de combate |
| Crossdressing | Crossdressing [D7] | Crossdressing [D7] |
| Delinquents | Pandilleros [D8] | Delinquentes |
| Detective | Detectives | Detetives |
| Educational | Educativo | Educativo |
| Gag Humor | Humor absurdo | Humor absurdo |
| Gore | Gore | Gore |
| Harem | Harem | Harém |
| High Stakes Game | Juegos de alto riesgo | Jogos de alto risco |
| Historical | Histórico | Histórico |
| Idols (Female) | Idols (chicas) | Idols (garotas) |
| Idols (Male) | Idols (chicos) | Idols (garotos) |
| Isekai | Isekai | Isekai |
| Iyashikei | Iyashikei | Iyashikei |
| Love Polygon | Polígono amoroso | Polígono amoroso |
| Love Status Quo | Romance sin avances | Romance sem avanços |
| Magical Sex Shift | Cambio de sexo mágico | Mudança de sexo mágica |
| Mahou Shoujo | Chicas mágicas [D6] | Garotas mágicas [D6] |
| Martial Arts | Artes marciales | Artes marciais |
| Mecha | Mecha | Mecha |
| Medical | Medicina | Medicina |
| Military | Militar | Militar |
| Music | Música | Música |
| Mythology | Mitología | Mitologia |
| Organized Crime | Crimen organizado | Crime organizado |
| Otaku Culture | Cultura otaku | Cultura otaku |
| Parody | Parodia | Paródia |
| Performing Arts | Artes escénicas | Artes cênicas |
| Pets | Mascotas | Animais de estimação |
| Psychological | Psicológico | Psicológico |
| Racing | Carreras | Corridas |
| Reincarnation | Reencarnación | Reencarnação |
| Reverse Harem | Harem inverso | Harém inverso |
| Samurai | Samuráis | Samurais |
| School | Vida escolar | Vida escolar |
| Showbiz | Mundo del espectáculo | Mundo do entretenimento |
| Space | Espacio | Espaço |
| Strategy Game | Juegos de estrategia | Jogos de estratégia |
| Super Power | Superpoderes | Superpoderes |
| Survival | Supervivencia | Sobrevivência |
| Team Sports | Deportes de equipo | Esportes coletivos |
| Time Travel | Viajes en el tiempo | Viagem no tempo |
| Urban Fantasy | Fantasía urbana | Fantasia urbana |
| Vampire | Vampiros | Vampiros |
| Video Game | Videojuegos | Videogames |
| Villainess | Villana | Vilã |
| Visual Arts | Artes visuales | Artes visuais |
| Workplace | Vida laboral | Vida profissional |

**Demographics (`demographics`)**

| API value | Spanish | Brazilian Portuguese |
|---|---|---|
| Josei | Josei | Josei |
| Kids | Infantil | Infantil |
| Seinen | Seinen | Seinen |
| Shoujo | Shoujo | Shoujo |
| Shounen | Shounen | Shounen |

## Assumptions

- Spanish goes in `values-es`, one version for every country, and Portuguese in `values-pt`, so that
  users in Portugal read Brazilian Portuguese rather than English.
- Dates, times and numbers follow the language of the texts: on a phone in French, everything is in
  English. Times follow the phone's 12 or 24-hour setting.
- The countdown leaves out a second part that is zero ("2 days", not "2 days, 0 hours"). Besides
  reading better, it avoids "0 hour" on phones in French, where Android applies French plural rules to
  the English text.
- The search keeps matching the title only, so its hint says so.
- List cards keep the English synopsis: translating them would mean one tap per card.
- The synopsis button appears only when the app is not shown in English and there is a synopsis.
- "BaKalendar", store texts and `policy.md` do not change here. With the recommended option the data
  safety form does not need to change; this is a reading of Play's rules, for the owner to confirm.
- The translations were written by Claude. The owner reviews the Spanish; a Brazilian speaker should
  read the Portuguese before the release.

## Acceptance criteria

- [x] With the phone in Spanish (Spain, Mexico or Argentina), every interface text, menu, message and
      notification is in Spanish; in Portuguese (Brazil or Portugal), in Brazilian Portuguese.
- [x] With the phone in any other language everything is in English, dates and weekdays included.
- [ ] On Android 13 or later, the system settings offer English, Spanish and Portuguese for BaKalendar,
      and the choice applies to texts, dates and notifications.
- [x] Every value in the API tables is shown translated in lists, filters and detail, and an unknown
      value is shown as the API sends it, without failing.
- [x] Filtering by a genre in Spanish or Portuguese gives the same anime as in English.
- [x] Dates, broadcast time, duration and season contain no English in Spanish or Portuguese, also
      when the API sends them incomplete or null.
- [x] Counts of 0, 1 and 2 days, hours, minutes and episodes read correctly in the three languages.
- [ ] In Spanish and Portuguese the detail offers the synopsis button; it opens Google Translate with
      the text, or its website if the app is missing. In English there is no button.
- [x] The English texts are those of the "English after" column.
- [x] A screen reader says "Remove from favorites" on a favourite, in the user's language.
- [x] The check fails if a translation is missing, a placeholder does not match or a text is written
      directly in a layout.
- [x] Favourites and the database schema do not change, and the stored API values stay in English.
- [x] No text is cut off in Spanish or Portuguese on a 360 dp wide screen with the default font size.

How each one is tested:

- **Missing translations**: Android Lint, already part of `scripts/check_all.sh`, with
  `MissingTranslation`, `ExtraTranslation`, `MissingQuantity`, `ImpliedQuantity`, `StringFormatMatches`, `HardcodedText`
  and `SetTextI18n` set as errors. Verified by removing one translation and seeing the check fail.
- **API lists**: a unit test that goes through every known value and fails if one has no translation,
  plus one unknown value.
- **Screens**: the current Robolectric tests repeated with `es`, `es-MX`, `pt-BR`, `pt-PT` and `fr`,
  including the genre filter and the notification.
- **By the owner, on a phone**: the language selector, the notification, the synopsis button, and
  a read-through of every screen in Spanish. Screenshots of the main screens go in the chat.

## Out of scope

- Translating the store listing (spec 001) and any new feature (spec 003).
- Titles in Spanish or Portuguese, and searching by the English title.
- Translating the synopsis inside the app or in the lists.
- A language selector inside the app, and languages other than these three.

## Plan

Checked on 2026-12-25 in a throwaway copy of the project: the 64 existing tests pass; phones in `es-ES`,
`es-MX` and `es-AR` load `values-es`, `pt-BR` and `pt-PT` load `values-pt`, and `fr-FR` stays in English;
the build generates the language list for the selector; Lint also requires the plural form `many` in
Spanish and Portuguese, which will repeat the text of `other`.

| # | Step | Files | How it is checked | Criterion |
|---|---|---|---|---|
| 1 | New English texts, and text assembled in code moved to resources: countdown, "Related" description, star that says "Remove from favorites", notification | `values/strings.xml`, `AnimeSchedule.kt`, `RelatedAdapter.kt`, `AnimeRowBinder.kt`, `AnimeListAdapter.kt`, `FavouritesNotifier.kt` | New tests for the countdown (0, 1, 2), the star and the notification | English texts, counts, screen reader |
| 2 | API values become labels only when shown, and the genre filter keeps the API value as its key | new `views/utils/ApiLabels.kt`, `SeasonAnimeFragment.kt`, `GenreListAdapter.kt`, `AnimeDetailFragment.kt`, `RelatedAdapter.kt`, `values/strings.xml` | A test over all 137 known values and an unknown one; the filter test with translated labels in step 4 | API values, filter, stored data |
| 3 | Season, air dates, Japanese schedule, duration, dates and times rebuilt in the language of the texts and the phone's 12 or 24-hour setting | new `views/utils/DateTexts.kt`, `AnimeDetailFragment.kt`, `EpisodesAdapter.kt`, `CalendarActivity.kt`, `CalendarDayAdapter.kt`, `AnimeSchedule.kt`, `FavouritesNotifier.kt` | Tests with complete, partial and null dates, no schedule and each duration pattern | Dates without English |
| 4 | Spanish and Portuguese, language selector, and Lint errors for missing or loose texts | new `values-es/strings.xml`, `values-pt/strings.xml`, `res/resources.properties`, `app/build.gradle` | Screen tests in `es`, `es-MX`, `pt-BR`, `pt-PT` and `fr`; removing one translation must make Lint fail | Languages, selector, missing translations |
| 5 | Synopsis button: Google Translate, or its website when missing | `fragment_anime_detail.xml`, `AnimeDetailFragment.kt`, `AndroidManifest.xml` | Tests with and without the app installed, and in English | Synopsis button |
| 6 | Full check and independent review, with images of the main screens in the three languages at 360 dp | knowledge files, this spec | `scripts/check_all.sh`, `verifier`, images in the chat | No text cut off, and all the rest |

Risks:

- **Spec 003 (episode notifications) changes the same notification code and adds texts.** This spec should
  land first; 003 then adds its texts in the three languages, and Lint fails if it forgets one. If 003
  lands first, its texts are translated here in step 4.
- **Google Translate may not accept the text the way expected.** It can only be confirmed on a phone. If it
  does not, the button always opens the website.
- **Images made without a phone may not match a real one.** The owner's check on a phone decides.

## Verification

Independent review on 2026-12-25, against `scripts/check_all.sh`, the tests and its own probes. Its first pass
failed on digits and plurals in Arabic, Persian and Japanese phones and on placeholders missing from a plural,
and found "Desde el oct 2026"; all three were fixed and passed the second time.

- Pass: all the criteria marked above. All 137 API labels and every interface text match the tables. Nothing is
  cut off in images at 360 dp of the list, cards, filters, menu, detail, episodes and calendar; the "where to
  watch" sheet and the error messages were not rendered.
- Not verifiable here: the language selector (the built app declares English, Spanish and Portuguese) and
  Google Translate receiving the text (the button's logic is tested, the real app is not).
- To test by the owner, on a phone:
  1. Settings → Apps → BaKalendar → Language: choose each one and check texts, dates and calendar days.
  2. "Traducir con Google" in a synopsis, with Google Translate and with it disabled.
  3. The daily notification, with a favourite airing in the next 24 hours.
  4. The 12 and 24-hour setting, and TalkBack on the star of a favourite.
  5. A read-through of every screen in Spanish, including "Dónde ver" and the app without connection. A
     Brazilian speaker should read the Portuguese before the release.
