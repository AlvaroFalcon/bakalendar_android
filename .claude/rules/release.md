---
paths:
  - ".github/workflows/**"
  - "app/build.gradle"
  - "build.gradle"
  - "keystore/**"
---

# release

Before changing these files, read `docs/knowledge/release.md`.

- A push to `master` publishes a release: only the owner merges there.
- Never print, copy or commit signing passwords or tokens; they live in GitHub secrets.
- Bump `versionCode` with every release; Google Play rejects a repeated one.
