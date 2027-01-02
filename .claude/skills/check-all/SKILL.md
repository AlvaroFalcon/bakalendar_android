---
name: check-all
description: Run the project's checks (docs and knowledge links, unit tests, debug APK, Android Lint) with one summary. Use before every commit/push and whenever the user asks if things are green.
---

# check-all

Run from the repo root:

```bash
scripts/check_all.sh
```

- The Gradle checks need `ANDROID_HOME` (platform 36, build-tools 35.0.0) or a `local.properties`.
  Without them they show as SKIPPED, which is not green: say so. Setting up a cloud session is
  described in `docs/knowledge/release.md`.
- CI runs the docs check, the unit tests and the debug APK on pull requests to `develop`. Lint
  runs only here.
- The exit code is non-zero if anything failed. The tail of each failing check is printed above
  the summary.

When reporting, paste the summary table. If something fails, fix the cause; never skip or weaken a
test to get green. Don't push with a red summary.
