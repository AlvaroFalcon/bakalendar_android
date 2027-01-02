---
paths:
  - "app/src/main/java/com/frostfel/animelist/data/**"
  - "app/src/main/java/com/frostfel/animelist/model/**"
  - "app/schemas/**"
---

# data

Before changing these files, read `docs/knowledge/data.md`.

- Favourites are user data stored only on the device (plus Android's own backup): a Room schema change needs a version bump, a
  migration, its exported schema and a test like `MigrationTest`. Never use a destructive migration.
- Keep the values the API returns as they are (status, genres, days are compared in English);
  translate only when showing them.
- `anime.page` means position in the current season; 0 is a favourite from another season. Don't store
  other seasons there without changing how `SeasonRefresher` cleans up.
- Every new request counts against the public limit per IP (4/s, 120/min).
