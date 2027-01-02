# Knowledge: release (build, CI and versions)

Facts about building and releasing that are not obvious from the code. Each bullet states one fact
and says where it comes from. Update a fact in place when it changes; don't append contradictions.

Sources: *official docs* (link) · *verified in local tests / CI run* · *owner decision on
YYYY-MM-DD*.

## Flow
- Features go to `develop` by pull request; `develop` → `master` is a release, and a push to `master`
  builds the signed bundle and publishes a GitHub release (*git history and
  `.github/workflows/signed_aab.yml`*). Uploading to Google Play is not automated.
- The last run on `master` (2026-10-08) built and signed the bundle, then failed to create the GitHub
  release with "Bad credentials": the `GH_PAT` secret needs renewing (*CI run log, 2026-12-24*).
- `versionCode` and `versionName` are in `app/build.gradle`; the last ones published are 18 and 1.8, and the
  next release is 19 and 1.9 (*2026-12-27*).

- The bundle installs every language on every phone (`bundle.language.enableSplit = false`), and
  `localeFilters` keeps only en, es and pt, libraries included: a new language must be added there too
  (`app/build.gradle`, 2026-12-25).

## Building in a cloud session
- The container has no Android SDK. Install the command line tools from dl.google.com, then
  `platform-tools`, `platforms;android-36` and `build-tools;35.0.0`, and export `ANDROID_HOME`
  (*verified on 2026-12-24*).
- `gradlew` is not executable in git: run `sh gradlew` (*verified on 2026-12-24*).
- Maven Central can answer 429 to a cloud session, which breaks the build and makes about half of the
  tests fail with "Failed to fetch maven artifact org.robolectric". This script in
  `~/.gradle/init.d/mirror.gradle` uses Google's public mirror; never commit it to the repo
  (*verified on 2026-12-24, 64 of 64 tests passing*):

```groovy
def M = 'https://maven-central.storage-download.googleapis.com/maven2/'
beforeSettings { s ->
  s.pluginManagement.repositories { google(); maven { url M }; gradlePluginPortal(); mavenCentral() }
}
settingsEvaluated { s ->
  def fix = { r -> if (r instanceof MavenArtifactRepository && r.url.toString().startsWith('https://repo.maven.apache.org')) r.url = uri(M) }
  s.pluginManagement.repositories.all fix
  s.dependencyResolutionManagement.repositories.all fix
}
allprojects { tasks.withType(Test).configureEach { systemProperty 'robolectric.dependency.repo.url', M } }
```

## Background work
- WorkManager counts each period of a periodic job from the end of the previous run, so delays add up:
  the daily summary of 1.8, set for 10:00, arrived at 0:27 on the owner's phone. The time is now set again
  on every run with `setNextScheduleTimeOverride` (*user feedback on 2027-01-02, and WorkManager 2.9.1
  sources*).
- An episode alert arrived on the minute (0:30) on the owner's Samsung, with Do Not Disturb on (*measured on 2027-01-02*).
