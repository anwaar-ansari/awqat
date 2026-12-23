# Seed schema (v1)

The seed file is the only way content enters the app. It lives at
`app/src/main/assets/seed/adhkar_seed.json` and mirrors
`app/.../core/db/seed/SeedModels.kt` (and
`tools-importer/.../SeedModels.kt` — keep them in sync).

```jsonc
{
  "schemaVersion": 1,
  "source": {
    "id": "opendua",              // or "user-supplied"
    "version": "v0.0.5",          // pinned dataset version, shown in Sources
    "contentHash": "sha256..."     // recorded by the importer, optional
  },
  "entries": [
    {
      "id": "entry-000001",       // stable; multi-dua entries get -1, -2 suffixes
      "window": "waking",         // waking | night_last_third | fajr_morning |
                                  // duha_daywork | dhuhr_meals | asr_evening |
                                  // maghrib_home | isha_sleep | none (situational)
      "category": "WAKING",       // timeline category or situational set id
      "arabic": "...",            // NEVER authored by the app or AI; import only
      "transliteration": "...",
      "translation": "...",
      "repeatCount": 1,           // 0 = optional; default 1 pending review
      "virtueNote": "",           // "Why say this?" note; scholar-reviewed
      "source": "Hisn al-Muslim 129 · OpenDua entry-000129",
      "grading": "",              // empty until cross-check + scholar review
      "audioPath": null,          // bundled audio: "audio/hisn/v0.0.3/OD-xxx.mp3" or null
      "verified": false,          // release builds show only verified entries
      "essential": false,         // in the beginner-friendly Essential short set
      "variant": "",              // optional contextual variant label ("when-forgotten", ...)
      "wordMeanings": {},         // optional: Arabic word -> short gloss (approved source only)
      "sortOrder": 0
    }
  ]
}
```

## Import workflow

1. `gradlew :tools-importer:run` — downloads the pinned OpenDua catalogue
   (v0.0.5) into `tools/cache/`, analyses it, and writes a full review
   report to `docs/content-review/import-dryrun-v0.0.5.md`.
2. Owner (and scholar where flagged) reviews the report: window/category
   proposals, the morning/evening split, grading gaps, unknown slugs.
3. `gradlew :tools-importer:run --args=emit-seed` writes
   `tools/output/seed_from_opendua.json` (gitignored) for hand review.
4. On approval, the seed file is copied into
   `app/src/main/assets/seed/adhkar_seed.json`, entries get `verified`
   flipped as reviews complete, and the Sources screen version is updated
   to match the import.

Nothing in this pipeline auto-edits religious text. Grading and virtue
notes are filled by scholars, not by scripts.

## Human review workflow (worksheet)

1. `gradlew :tools-importer:run --args="review-sheet"` → `tools/output/review-sheet.csv`
   with one row per seed entry (248 rows).
2. Reviewers edit only these columns: `repeat_count` (whole number ≥ 1),
   `verified` (`true`/`false`), `essential` (`true`/`false`), `grading`,
   `virtue_note`, `window_override` (valid window ids, optionally several
   separated by `|` — e.g. `fajr_morning|asr_evening` keeps the entry in the
   first window and duplicates it into the others as `<id>-<window>`),
   `category_override` (`A-Z0-9_`, one per window with `|` when several
   windows are given).
   Text (Arabic, transliteration, translation, source) is never typed here.
   `prefill-review` can pre-fill sourced values (repeat counts from identical
   MIT matches, the morning/evening split, and the owner sign-off rule) into
   `tools/output/review-sheet-prefilled.csv` for review before step 3.
3. `gradlew :tools-importer:run --args="apply-review tools/output/review-sheet.csv"`
   validates every row (invalid values are reported and skipped), applies
   the edits to a freshly built seed and writes
   `tools/output/seed_reviewed.json`.
4. After sign-off, copy `seed_reviewed.json` over
   `app/src/main/assets/seed/adhkar_seed.json`, bump the seed version if
   needed, rebuild. Verified entries now appear in release builds.

`gradlew :tools-importer:run --args="crosscheck"` produces the advisory
morning/evening comparison against the MIT-licensed Seen-Arabic DB
(`docs/content-review/crosscheck-morning-evening-v0.0.5.md`), including
count differences that the review sheet can then record.
