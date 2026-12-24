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
- Dates and times are shown in the user's timezone and locale, from the broadcast time in JST.
- Every screen works in light and dark (`app/src/main/res/values-night`).
