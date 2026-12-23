# Device QA checklist

None of the runtime behaviour has been exercised on a physical device yet —
compile checks and unit tests only. Work through this list on a Debug build
first, then repeat the marked items on the Release build (where only
*verified* entries appear; with everything currently unverified, release
screens are expected to be empty, which is itself worth confirming).

## Setup
- [ ] Install `app/build/outputs/apk/debug/app-debug.apk` via `adb install -r`.
- [ ] Launch offline (airplane mode): the app must work fully; it has no INTERNET permission.
- [ ] First launch shows the "Choose a city to begin" card; no crash, no empty-state glitch.

## Location & prayer-time settings
- [ ] Settings → Choose city → search "London", select; Today's prayer times appear.
- [ ] Timeline header shows the city and the current window with its time range.
- [ ] Switch city to "Karachi" (or another zone): window and times update; header changes.
- [ ] Settings → Calculation method: switch Muslim World League ↔ Karachi and Standard ↔ Hanafi; Fajr/Isha/Asr times change, Asr moves later with Hanafi; timeline header reflects the new Asr within ~30 s or on returning to the Timeline.
- [ ] "Use device location": grant coarse location → label becomes "Device location". Deny → nothing breaks.
- [ ] Deny location, set city: works. Clear location (toggle device off after city?) → back to "Choose a city".

## Timeline & Now card
- [ ] Header "NOW" shows the current window; the matching chip has the dot and is selected.
- [ ] Now card shows: category chip, Arabic (RTL, right-aligned), transliteration, translation, audio row (if recorded), tap counter, source + grading lines.
- [ ] Swipe left/right moves between entries; dots/"x of y" update; "Back to now" appears when browsing another window chip and returns.
- [ ] Empty windows (Fajr/morning, Asr/evening) show the "pending review" message; no crash.
- [ ] Tap the card: counter increments with a light haptic; at target it shows "Complete ✓", "Next dua" button advances; Reset works.
- [ ] Tap Arabic text: does **not** increment the counter; tapping a word opens the meaning dialog (shows "No word-by-word meaning…" until supplied); Close works.
- [ ] Memorise button cycles Off → light → half → strong → all hidden; masked words show bullets; tapping a hidden word peeks at it; "N of M hidden" text updates.
- [ ] "Unreviewed import (debug only)" banner is visible in debug; absent in release.
- [ ] Family mode (Settings) → Timeline shows only Essential picks, larger Arabic, no source/grading lines, no Essential/Full row.

## Audio, commute & hands-free
- [ ] Play a recorded dua: loads and plays; pause/resume works; progress bar moves.
- [ ] Speed button cycles 1× → 0.75× → 0.5× — playback audibly slows; pitch unchanged.
- [ ] Repeat toggle: track loops; turning off stops after one pass.
- [ ] Start another entry while one plays: previous stops, new one plays; leaving to another tab keeps playing (expected) — only auto-queue screens stop audio on exit.
- [ ] Entries without audio show no audio row (e.g. entry-000106-1).
- [ ] Situations sheet → Commute mode: large Arabic text; audio auto-plays; when a track finishes the pager advances by itself; "Repeat all" loops the queue; Back/Next buttons work; leaving the screen stops audio.
- [ ] Hands-free listening: same behaviour with normal-sized text; footnote about Ayat al-Kursi/three Quls is visible.
- [ ] Single-entry queue (a window with one recorded dua) with "Repeat all" replays the same track.

## Reminders & masjid mode
- [ ] Turn reminders on: Android 13+ asks notification permission; granting enables the master switch; denying leaves it off.
- [ ] Per-window switches toggle; turning all off keeps master on with no windows selected (no reminder fires).
- [ ] With a city chosen and reminders on, verify a scheduled reminder arrives at the next enabled window start (or temporarily use a window about to begin). Notification title = window label; tapping opens the app.
- [ ] Masjid mode on: audio stops immediately; no reminder notification fires while on; the reminder scheduler is idle. Masjid mode off: the next reminder is scheduled again.
- [ ] Reboot device with reminders on: alarm is re-armed (allow a few seconds after boot).
- [ ] Change device timezone / time: reschedule receiver runs without crash.

## Widget
- [ ] Long-press home screen → Widgets → Adhkar · now: added; shows current window and first dua (Essential mode) or "Nothing for this window…" on empty windows / no city.
- [ ] Tap widget → app opens on the Timeline.
- [ ] Change city or reading mode: widget reflects it within ~30 min or after re-adding.
- [ ] Check lock screen on a launcher that supports lock-screen widgets (optional; ignored elsewhere).

## Search & Saved
- [ ] Search Arabic word without diacritics finds the entry; Roman transliteration without accents ("alhamdu") finds it; English word finds it; uppercase/lowercase both work.
- [ ] Clear (X) empties the field; no-results state shows the message; result row opens detail.
- [ ] Heart toggles in search, timeline, detail, favourites; Favourites tab lists them in latest-added order; removing from Favourites works.
- [ ] "Saved" tab chips: Favourites / Private duas / Calendar.

## 30-day path
- [ ] Path tab opens on the first unmarked day; Day 1 = waking essential; chips 1…30 scroll; selecting another day shows that dua and "Day N of 30".
- [ ] "Mark day learned" adds a ✓ to the chip; button becomes "Learned — undo"; undo works.
- [ ] Completing the counter on a Path card logs the completion (appears in Saved → Calendar today).
- [ ] Closing and reopening keeps progress.

## Routines
- [ ] Timeline → Routines pill → empty state → New routine → name → editor opens.
- [ ] Add dua → picker: search narrows; "+" adds; added rows show a check and cannot be re-added.
- [ ] Back in editor: items listed in order; ↑/↓ disabled at ends; reorder persists after leaving and returning; remove works.
- [ ] Start → continuous reader: counter hidden; Next advances, Back returns, Finish exits; audio and memorise still work; editing/removing an entry updates the reader.
- [ ] Delete routine (editor icon or list delete) asks for confirmation; after deletion it is gone.

## Situational & seasonal sets
- [ ] Floating Explore button opens the bottom sheet (scrolls); "I have 2 minutes" resolves to the current window's shortest 3 duas; without a city it explains why it needs one.
- [ ] Travel, Rain, Illness, Anxiety, Exams open with sections and entries; tapping an entry opens detail; favourites work.
- [ ] Ramadan shows Suhoor / While fasting & iftar / Night prayer & witr sections.
- [ ] Friday shows 2 Salawat entries plus the al-Kahf and hour-of-acceptance note cards.
- [ ] Dhul Hijjah shows 3 entries (talbiyah, Arafah, sacrifice); Hajj & Umrah shows 6; A day without salah shows the istighfar entry.
- [ ] Sheet closes on item tap and on swipe-down; the destination screen has a working Back.

## Private duas
- [ ] Saved → Private duas → "Add a private dua": empty text disables Save; title + text saves and appears in the list with date.
- [ ] Arabic-script text renders right-aligned; Latin text renders normally.
- [ ] Delete asks for confirmation and removes it.
- [ ] Timeline surfacing: the "Your private duas · N" card appears during the last third of night and for the first 45 minutes of a prayer-anchored window; tapping opens the list.
- [ ] With no private duas, no surfacing card is shown.

## Progress calendar & recap
- [ ] Completing a dua in the Timeline/Path shows a dot on today's date; the day detail lists it.
- [ ] End-of-day recap card reflects today's count ("Nothing recorded today…" when zero); timeline "Today's recap" card appears in the Isha window when count > 0 and opens the calendar.
- [ ] Month ‹ › navigation moves across months; selecting a day updates the detail; tapping an out-of-month cell still selects it.
- [ ] Rotate the device (or change dark mode): calendar/completion state survives.

## Share cards
- [ ] Share icon on Now card / detail / Path opens the Android share sheet with an image preview of the rendered card.
- [ ] Rendered PNG: Arabic RTL correct, transliteration, translation, source line, "Shared from Adhkar" footer; no clipped text for a long dua.
- [ ] Sharing to another app works (file provider grants read permission).

## Accessibility, layout & visual
- [ ] TalkBack: header pills, FAB, icon buttons, tabs, favourites, audio controls, day cells announce meaningful labels.
- [ ] System font size at largest: no clipped buttons; cards scroll.
- [ ] Dark mode and light mode: contrast readable on all gradients, cards, dialogs.
- [ ] 360dp-wide screen and a tablet/landscape: no overlapping controls (header pills, FAB over page dots).
- [ ] Edge-to-edge: nothing hidden under status bar or navigation bar.
- [ ] Rotation/recreation: counters reset gracefully (saved state), no crash.

## Release sanity
- [ ] Release build (unsigned) installs on a test key, opens; since all entries are unverified, timeline shows the empty message, widget shows "Nothing for this window", search finds nothing, situational sets are empty — expected until entries are verified.
- [ ] After marking one entry `verified=true` via the review workflow and rebuilding release, that entry appears and audio plays.
