# Content review

Reports that need human (and where flagged, scholar) review before any
content ships:

- `import-dryrun-v0.0.5.md` — OpenDua import analysis: window/category
  proposals, the morning-and-evening split, audio pairing, essential picks,
  grading gaps, unknown slugs.
- `crosscheck-morning-evening-v0.0.5.md` — OpenDua morning/evening duas vs
  the MIT-licensed Seen-Arabic Morning-And-Evening-Adhkar-DB
  (`main @ 39d422f`): 30 duas checked, 26 identical after normalisation,
  4 near matches (wording differs), 0 unmatched; 14 entries where the MIT
  DB's `count` differs from the bundled seed's default `repeatCount = 1`.
  Also records that OpenDua v0.0.5 ships **no** structured hadith
  references, so hadith-api had nothing to compare.

Rules: mismatches are never merged or "fixed" automatically; they are
resolved here by review, and any corrected text comes from an approved
source, never from memory.

## Review workflow

1. `gradlew :tools-importer:run --args="review-sheet"` writes
   `tools/output/review-sheet.csv` (248 rows).
2. The reviewer fills the editable columns: `repeat_count`, `verified`,
   `grading`, `virtue_note`, `window_override` (e.g. move a
   `PENDING_REVIEW_SPLIT` entry to `fajr_morning` / `asr_evening`),
   `category_override` (e.g. `MORNING` / `EVENING`). Text fields are not
   editable in the sheet.
3. `gradlew :tools-importer:run --args="apply-review tools/output/review-sheet.csv"`
   writes `tools/output/seed_reviewed.json` (never bundled automatically).
4. Copy the reviewed seed into `app/src/main/assets/seed/adhkar_seed.json`,
   rebuild, and release builds will show the verified entries.
