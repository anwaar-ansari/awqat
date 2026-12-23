# Adhkar — daily adhkar timeline (Android)

[![Android build](https://github.com/anwaar-ansari/adhkar/actions/workflows/android.yml/badge.svg)](https://github.com/anwaar-ansari/adhkar/actions/workflows/android.yml)
[![License: MIT](https://img.shields.io/badge/license-MIT-5b8cff.svg)](LICENSE)
[![Latest release](https://img.shields.io/github/v/release/anwaar-ansari/adhkar?color=5b8cff)](https://github.com/anwaar-ansari/adhkar/releases)

A native Android app that guides a Muslim through the day, from waking to
sleep, as a timeline of adhkar and duas anchored to prayer times. Offline
first, no account, no tracking — the app requests no INTERNET permission.

**Download:** [Releases](https://github.com/anwaar-ansari/adhkar/releases) —
`Adhkar-android-0.1.0-debug.apk` (debug-signed, Android 8.0+; SHA-256 in the
release notes).

**Status:** all five build phases are complete. The bundled content is
imported from **OpenDua dataset v0.0.5** (248 Hisn al-Muslim duas, becoming
266 seed entries after the morning/evening split duplicates the 18
both-times duas into both windows) and recitation from **OpenDua audio
v0.0.3**. The seed was marked **verified by the owner** on 2026-12-23.
Gradings and virtue notes are not supplied by the bundled source and
remain empty. No Play Store release is planned; the project is distributed
from this repository.

## Get the app

There is no store listing. Pick one of:

1. **Download the APK from Releases:** grab
   `Adhkar-android-0.1.0-debug.apk` from the
   [latest release](https://github.com/anwaar-ansari/adhkar/releases/latest)
   and open it on an Android 8.0+ phone (allow "install unknown apps" for
   your browser/file manager). Debug builds are signed with the standard
   debug key and are fine for personal use.
2. **Download the CI artifact:** open the latest *Android build* workflow
   run (Actions tab → main → latest run) and download the
   `adhkar-debug-apk` artifact.
3. **Build from source** (requires JDK 17 and the Android SDK with
   platform 36):
   ```
   ./gradlew :app:assembleDebug        # Windows: .\gradlew.bat :app:assembleDebug
   ```
   The APK lands in `app/build/outputs/apk/debug/app-debug.apk`.
   The test JVM needs Java 21; Gradle provisions it automatically on first
   run (foojay resolver). A release build (`:app:assembleRelease`) is
   unsigned; sign it with your own keystore if you want a release APK.

## Features

- **Timeline anchored to prayer times** — on-device calculation (Adhan
  Kotlin; 11 calculation methods + Standard/Hanafi Asr in Settings), manual
  city list or one-shot coarse location. Sky gradient shifts from pre-dawn
  to night with the window. The eight windows: waking · last third of night ·
  Fajr & morning · Duha, leaving home & day · Dhuhr & meals · Asr & evening ·
  Maghrib, home & children · Isha, witr & sleep.
- **Now card** — one dua at a time, swipe to next, tap to count (repeat
  counter), digital tasbih, Essential/Full reading modes, favourite heart,
  share-as-image, RTL Arabic, transliteration, translation, source line.
- **Recitation audio** — 228 recordings bundled offline; 1× / 0.75× / 0.5×
  speeds, repeat toggle, progress.
- **Beginner & regular-reader tools** — 30-day path (one new dua a day),
  memorise mode (words hidden gradually, tap to peek), tap an Arabic word
  for its meaning (from seed `wordMeanings` when supplied), custom routines
  with reordering and a continuous one-tap reader.
- **Search & Saved** — Arabic (diacritic-insensitive), transliteration
  (accent-insensitive) or translation search; favourites; private duas
  (surfaced after salah and in the last third of night); private progress
  calendar and quiet end-of-day recap.
- **Situational & seasonal** (floating button) — travel, rain, illness,
  anxiety, exams, "I have 2 minutes", Ramadan, Friday, Dhul Hijjah,
  Hajj & Umrah, a day without salah.
- **Modes** — gentle per-window reminders, masjid (silent) mode, commute
  mode (large text, auto-advancing audio), hands-free audio queue, family
  mode for children.
- **Widget** — home-screen (and lock-screen where the launcher supports it)
  Glance widget showing the current window and its first dua.

## Credits & licences

All third-party attribution (OpenDua CC BY 4.0 dataset attribution and audio
credit, MIT notice for the Seen-Arabic cross-check database, Unlicense note
for hadith-api) is in [`CREDITS.md`](CREDITS.md) and in the in-app
**Settings → Sources and licences** screen.

## Content rules

- The app never writes, completes or translates Arabic text, hadith, sources
  or gradings from its own knowledge. All content comes from the OpenDua
  catalogue or a seed supplied/approved by the owner.
- **Release builds show only entries with `verified = true`** (filtered in
  `AdhkarRepository`). On 2026-12-23 the owner signed off every imported
  entry as verified; the flag stays per-entry so new imports must set it
  explicitly through review.
- Everything is reproducible from the pinned catalogue: `tools-importer/`
  (developer machine only) has commands to download/analyse, cross-check,
  produce a review sheet and apply it.
  ```
  ./gradlew :tools-importer:run --args="dry-run"         # import report
  ./gradlew :tools-importer:run --args="emit-seed"       # tools/output/seed_from_opendua.json
  ./gradlew :tools-importer:run --args="crosscheck"      # MIT morning/evening DB + hadith-ref report
  ./gradlew :tools-importer:run --args="review-sheet"    # tools/output/review-sheet.csv
  ./gradlew :tools-importer:run --args="prefill-review"  # sourced prefills + owner sign-off
  ./gradlew :tools-importer:run --args="apply-review tools/output/review-sheet-prefilled.csv"
  ```
  `apply-review` writes `tools/output/seed_reviewed.json`; it is never
  copied into the app automatically.
- Cross-check reports and the review workflow are described in
  [`docs/content-review/`](docs/content-review/README.md): the MIT
  morning/evening DB (`main @ 39d422f`) matched 26 of 30 morning/evening
  duas identically, 4 near, 0 unmatched; 12 identical matches contributed
  their repeat counts from that source. OpenDua v0.0.5 ships no structured
  hadith references, so the hadith-api check had nothing to compare.
- SunnahSource and UmmahAPI remain comparison-only; no data from them is
  bundled or cached.

## Build & test

```
./gradlew :app:testDebugUnitTest :tools-importer:test   # unit tests
./gradlew :app:assembleDebug                            # debug APK
./gradlew :app:assembleRelease                          # unsigned, minified release APK
```

CI: `.github/workflows/android.yml` runs both test suites and builds the
debug APK on every push to `main` (and on pull requests), uploading it as a
workflow artifact.

Manual QA: [`docs/qa/device-checklist.md`](docs/qa/device-checklist.md).
Runtime behaviour (audio, reminders, widget, share sheet, gestures) has not
been exercised on a physical device in this repo yet — run through the
checklist after installing.

## Project layout

```
app/                       the Android app (single module)
  core/model               AdhkarWindow, AdhkarEntry, SourceInfo
  core/db                  Room: entries, seed loader, favourites, routines, progress, private duas
  core/prayer              Adhan wrapper, calculation methods, city catalog
  core/timeline            WindowEngine (pure) — the tested heart of the timeline
  core/reminders           ReminderPlanner + AlarmManager/WorkManager scheduling
  core/search              SearchText (Arabic/Latin normalisation)
  core/situational, core/path, core/calendar, core/audio, core/share
  data/                    repositories
  ui/                      Compose screens: timeline, path, search, saved, settings, routines, queue…
  assets/seed              adhkar_seed.json (OpenDua v0.0.5, reviewed)
  assets/audio             hisn/v0.0.3 MP3s + OpenDua README
  assets/sources           sources.json (drives the Sources screen)
tools-importer/            developer-only Kotlin tool: import, cross-check, review sheet
docs/content-review/       dry-run, cross-check, reference notes, workflow
docs/qa/                   device QA checklist
CREDITS.md                 attribution and licence notices
```
