# Content review

Reports and records for the bundled content. The OpenDua seed itself is
reproducible from the pinned catalogue with `tools-importer/`.

## Reports

- `import-dryrun-v0.0.5.md` — OpenDua import analysis: window/category
  proposals, the morning-and-evening split, audio pairing, essential picks,
  grading gaps, unknown slugs.
- `crosscheck-morning-evening-v0.0.5.md` — OpenDua morning/evening duas vs
  the MIT-licensed Seen-Arabic Morning-And-Evening-Adhkar-DB
  (`main @ 39d422f`): 30 duas checked, 26 identical after normalisation,
  4 near matches, 0 unmatched; 14 entries where the MIT DB's `count` differs
  from the default seed `repeatCount = 1`. Also records that OpenDua v0.0.5
  ships **no** structured hadith references, so hadith-api had nothing to
  compare.
- `morning-evening-mit-reference.md` — the MIT DB's own English `fadl`
  (virtue) and `source` (takhrij) columns for the 30 matched items. Reading
  aid only; **not** copied into the seed (grading and virtue notes remain
  empty in the app).

## Owner sign-off (2026-12-23)

The owner reviewed the reports and directed: treat all imported entries as
verified, apply the sourced values, and split the morning/evening chapter.
What `prefill-review` + `apply-review` actually changed:

- `verified = true` for all **266** resulting entries (248 imported +
  18 duplicated both-times duas).
- **Morning/evening split** using OpenDua's own variant ids:
  - 6 `morning` rows → `fajr_morning` / category `MORNING`
  - 6 `evening` rows → `asr_evening` / category `EVENING`
  - 18 `standard` rows → both windows (`fajr_morning|asr_evening`,
    ids `<id>` and `<id>-asr_evening`, categories `MORNING` / `EVENING`)
- **Repeat counts** from the MIT DB only for the **12** identical matches
  whose MIT `count` is above 1 (4, 3, 7, 3, 3, 100, 10, 10, 3, 100, 3, 10 —
  duplicated into the evening copies where applicable).
  Two near matches (entry-000076, entry-000087) show MIT count 3 but were
  **left at 1** for a manual look.
- **Essential mode**: one short both-times dua (`entry-000091`, duplicated
  as `entry-000091-asr_evening`) flagged Essential so the Fajr and Asr
  windows have a starter pick. Essential entries now cover all 8 windows.
- **Gradings and virtue notes** left empty — not supplied by the approved
  datasets. The card footer reads "Grading: not supplied by the bundled
  source".

## Review workflow (for future imports or edits)

1. `gradlew :tools-importer:run --args="review-sheet"` writes
   `tools/output/review-sheet.csv` (one row per seed entry).
2. `gradlew :tools-importer:run --args="prefill-review"` writes
   `tools/output/review-sheet-prefilled.csv`: sourced prefills + the owner
   sign-off rule (see `PrefillReview.kt`).
3. Edit the CSV if needed. Columns: `repeat_count`, `verified`,
   `essential`, `grading`, `virtue_note`, `window_override`,
   `category_override`. `window_override` accepts several windows separated
   by `|` (e.g. `fajr_morning|asr_evening`): the entry stays in the first
   window and is duplicated into the others as `<id>-<window>`;
   `category_override` then takes one category per window
   (`MORNING|EVENING`). Text fields are not editable in the sheet.
4. `gradlew :tools-importer:run --args="apply-review tools/output/review-sheet-prefilled.csv"`
   writes `tools/output/seed_reviewed.json` (never bundled automatically).
5. Copy it to `app/src/main/assets/seed/adhkar_seed.json`, rebuild, run the
   tests, and commit.
