# Emulator QA run — Android 16 (API 36), 1080×2400, 420 dpi (2026-12-24)

First real runtime session of Awqat (debug build, 0 -> 0.3.1), on a fresh
`google_apis` x86_64 AVD. Every item below was exercised through `adb`
(taps, UI hierarchy dumps, screenshots, logcat).

## Passed

- Cold launch, splash, first-run "Choose a city to begin" + welcome card.
- Settings: city picker (search "London", select), prayer times computed
  (Fajr 06:01, Sunrise 08:05, Dhuhr 12:01, Asr 13:39, Maghrib 15:55,
  Isha 17:53), Essential/Full switch, calculation/Asr controls render.
- Timeline: correct window for the device time (Fajr & morning 08:20–10:20
  with dawn sky/sun), window chips, Essential/Full (Fajr count 1 → 24 in
  Full), NowCard tap counting (0 → 2 of 100, ring progress, Reset appears),
  audio playback ("Playing", no MediaPlayer errors), favourite heart,
  route from Settings to Timeline via the bottom nav after the fix.
- Path: day stamps, Amiri dua, counter/audio visible above the fold.
- Tasbih: night-sky ring screen, tap 0 → 3, targets, rounds text.
- Situations sheet + Travel set (12 entries from the seed, cards render).
- Search: `alhamdu` → 22 matches, top hit the waking dua.
- Saved: favourite from search appears in Favourites.
- Dark mode: warm night surfaces, peach controls, readable Arabic.
- No crashes / FATAL exceptions in logcat during the session.

## Bugs found on device and fixed in 0.3.1

1. **Bottom-nav "Timeline" bounced back to Settings** — the shared tab
   `navigate` restored a saved back stack for the home tab. Fix: never
   save/restore state for the Timeline tab (`AwqatApp.kt`).
2. **Lavender cards/switches in light mode** — `surfaceContainer*` roles
   fell back to M3 baseline purple. Fix: warm sand values for
   `surfaceDim/Bright/surfaceContainerLowest…Highest` in both themes.
3. **Gesture bar overlapped the floating nav pill** — added
   `navigationBarsPadding()` to the nav container.
4. **NowCard counter below the fold** on Timeline/Path — hero 290→216 dp,
   title 47→42 sp, tighter mode/chip rows; card: memorise moved to an
   eyebrow icon, counter moved above audio, compact counter ring (50 dp)
   and single-line audio pill, hidden empty "Grading" line, tighter spacing.
5. **Search missed run-together words** (`alhamdu` vs "Al-ḥamdu") — added
   compact (letters/digits only) comparison beside normalised contains;
   new unit test for hyphen/space-free queries.
6. **Audio finished state read "Paused"** — `CardAudioState.completed`
   added; label is now "Finished · play again".
7. **Cold-start flash of "Choose a city to begin"** and welcome card
   before DataStore emitted — initial label blank and cards gated on
   `!loading`.
8. **Saved → Favourites empty card stretched full height** — tab weight was
   applied to the Card instead of a wrapper Column.
9. **Redundant "Travel" heading** under the Travel page title — single
   section matching the page title is skipped.
10. **Lint error + warnings**: escaped `local.properties` path; receiver now
    validates the broadcast action before rescheduling; `roundIcon` wired;
    Compose `modifier` parameter order fixed. `:app:lintDebug` passes.
11. Search field kept keyboard open overlapping results on small screens
    (expected); physical back closes it.

## Not yet exercised on hardware

Reminders firing in real time, reboot re-arm, widget rendering,
share-sheet target apps, private-duas dialog input, progress calendar
month paging, routine editor/picker/reader, commute/hands-free
auto-advance, device-location permission flow. Logic is unit-tested or
unchanged; a manual pass on a physical phone is still recommended
(`docs/qa/device-checklist.md`).
