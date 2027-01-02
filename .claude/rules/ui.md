---
paths:
  - "app/src/main/res/**"
  - "app/src/main/java/com/frostfel/animelist/views/**"
  - "app/src/main/java/com/frostfel/animelist/notifications/**"
---

# ui

Before changing these files, read `docs/knowledge/product.md`.

- No user-visible text in Kotlin or layouts: it goes in `app/src/main/res/values/strings.xml`, with
  plurals for quantities, and in every translated `values-<language>` folder that exists.
- Tone and glossary for the three languages: "Glossary and tone" in `docs/specs/002-app-translations.md`.
  Spanish and Portuguese plurals also need `many` (same text as `other`), or Lint fails.
- Show API values through `ApiLabels`, never as they come; keep comparing the API value.
- Dates, times and numbers go through `TextFormats` (language of the texts, 12 or 24-hour setting), in the
  user's timezone, from the broadcast time in JST. `Locale.getDefault()` mixes languages on a phone in a
  language the app is not translated to.
- The app is always light, also on a phone in dark mode: no `values-night`, no `DayNight` theme.
