# Adhkar — daily adhkar timeline (Android)

A native Android app that guides a Muslim through the day, from waking to
sleep, as a timeline of adhkar and duas anchored to prayer times. Offline
first, no account, no tracking.

**Status: Phase 1 (of 5) — foundations.** See “Build order” below.

## Stack

Kotlin · Jetpack Compose · Material 3 · MVVM · Coroutines/Flow · Room ·
DataStore · Adhan Kotlin (on-device prayer times) · WorkManager/AlarmManager
(reminders, later phases) · Glance (widgets, later phases).

## Build order (approval-gated)

1. **Phase 1** — project setup, data model, seed import tooling, prayer
   times (manual city or device location). *(done — OpenDua v0.0.5 seed
   imported on approval; entries unverified pending scholar review)*
2. **Phase 2** — Now card (one dua at a time, swipe, tap counter, digital
   tasbih), Essential/Full reading modes, gentle per-window reminders.
   *(done)*
3. **Phase 3** — search (Arabic without diacritics, transliteration,
   translation), favourites, bundled OpenDua recitation audio (1× / 0.75× /
   0.5× speeds, repeat, plays from assets), display settings (hide
   transliteration / translation), home + lock-screen widget. *(done)*
4. **Phase 4** — 30-day path (one new dua a day), memorise mode (words
   hidden gradually, tap to peek), tap-an-Arabic-word meanings (data-driven
   from seed `wordMeanings`), custom routines with reordering, continuous
   one-tap routine reader. *(done)*
5. **Phase 5** — situational floating button (travel, rain, illness,
   anxiety, exams, "I have 2 minutes", Ramadan, Friday, Dhul Hijjah, Hajj &
   Umrah, a day without salah), masjid mode, commute mode + hands-free audio
   queue, private duas surfaced after salah and in the last third, private
   progress calendar + end-of-day recap, family mode, shareable dua cards.
   *(done)*

## Content rules (read before touching content)

- The app **never** writes, completes or translates Arabic text, hadith,
  sources or gradings from its own knowledge. All content comes from a
  JSON seed supplied or approved by the owner, based on Hisn al-Muslim via
  OpenDua (CC BY 4.0; attribution wording is in the Sources screen and
  `app/src/main/assets/sources/sources.json`).
- The bundled seed currently contains obvious placeholders with
  `verified: false`. **Release builds show only verified entries.**
- Import tooling lives in `tools-importer/` (developer machine only):
  - `gradlew :tools-importer:run` — dry-run import report (writes
    `docs/content-review/import-dryrun-v0.0.5.md`).
  - `gradlew :tools-importer:run --args=emit-seed` — also emits
    `tools/output/seed_from_opendua.json` for review. It is **never**
    copied into the app automatically.
- Cross-check plan: morning/evening vs
  [Morning-And-Evening-Adhkar-DB](https://github.com/Seen-Arabic/Morning-And-Evening-Adhkar-DB)
  (MIT), hadith references vs
  [hadith-api](https://github.com/fawazahmed0/hadith-api) (Unlicense).
  Mismatches go to `docs/content-review/` for scholar review; nothing is
  merged or auto-"fixed".
- SunnahSource and UmmahAPI are comparison-only. Their reuse terms are
  unconfirmed; any API key stays in a local environment variable — never
  in git, the app or the APK.
- Recitation audio (OpenDua Audio Licence, CC BY 4.0, credit: “Recitation
  by Muhammad Jumah for OpenDua.”) was approved for bundling and ships
  from Phase 3.

## Build & test

Requires JDK 17 and the Android SDK (compileSdk 36, minSdk 26).

```
.\gradlew.bat :app:assembleDebug     # build
.\gradlew.bat :app:testDebugUnitTest # unit tests (WindowEngine matrix, planners, search, seed...)
.\gradlew.bat :tools-importer:test
```

Tooling (`tools-importer`, developer machine only):

```
.\gradlew.bat :tools-importer:run --args="dry-run"       # download + analyse OpenDua, write report
.\gradlew.bat :tools-importer:run --args="emit-seed"     # + tools/output/seed_from_opendua.json
.\gradlew.bat :tools-importer:run --args="crosscheck"    # MIT morning/evening DB + hadith-ref report
.\gradlew.bat :tools-importer:run --args="review-sheet"  # tools/output/review-sheet.csv for review
.\gradlew.bat :tools-importer:run --args="apply-review tools/output/review-sheet.csv"
```

Content review reports live in `docs/content-review/`; manual device QA
steps are in `docs/qa/device-checklist.md`.

## Layout

```
app/                     the Android app (single module)
  core/model             AdhkarWindow, AdhkarEntry, SourceInfo
  core/db                Room: entities, DAOs, seed loader
  core/settings          DataStore settings
  core/prayer            Adhan wrapper + bundled city catalog
  core/timeline          WindowEngine (pure, fully unit-tested)
  data/                  repositories
  ui/                    Compose: theme, navigation, screens
tools-importer/          Kotlin JVM tool: OpenDua import + cross-check
docs/content-review/     mismatch and dry-run reports awaiting review
```
