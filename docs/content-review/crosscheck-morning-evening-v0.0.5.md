# Cross-check: morning & evening adhkar

Generated: 2026-12-23T11:37:56.569727200Z

- **A. Primary dataset:** OpenDua catalogue v0.0.5 (CC BY 4.0 editorial text & structure), cached at `tools/cache/catalogue-v0.0.5.json`
- **B. Cross-check reference:** [Seen-Arabic/Morning-And-Evening-Adhkar-DB](https://github.com/Seen-Arabic/Morning-And-Evening-Adhkar-DB) @ `39d422f (2026-11-19)`, MIT License (Copyright (c) 2024 Seen Arabic), cached at `tools/cache/morning-evening/`

**Advisory status: for scholar review only. Nothing in this report is merged, edited or applied by this tool.**

## Method

- Arabic is normalised on both sides: diacritics and tatweel removed, hamza/alef forms folded to alef, ى -> ي, ة -> ه, punctuation dropped, whitespace collapsed.
- **identical** = normalised strings equal; **near** = word-set overlap coefficient (shared words / words of the smaller text) >= 0.60; otherwise **unmatched**.
- English translations differ between editions and are not compared. A lexical match is not a judgement of authenticity or wording.

## Summary

- OpenDua morning/evening duas checked: 30 (chapter `morning-and-evening`, all variants)
- identical: 26 · near: 4 · unmatched: 0
- MIT DB entries: 34 · matched by at least one OpenDua dua: 29 · not matched: 5
- Entries where the MIT DB `count` differs from the default seed `repeatCount` (1): 14

## Near matches (wording differs; scholar review)

| OpenDua entry | Variant | MIT # | Overlap | Jaccard | MIT translation preview |
|---|---|---:|---:|---:|---|
| entry-000076 | standard | 5 | 0.94 | 0.38 | (1) Say, I seek refuge in the Lord of daybreak (2) From the evil of t… |
| entry-000087 | standard | 21 | 1.00 | 0.64 | I am pleased with Allah as a Lord, and Islam as a religion and Muhamm… |
| entry-000090 | morning | 25 | 1.00 | 0.83 | We rise upon the fitrah of Islam, and the word of pure faith, and upo… |
| entry-000090 | evening | 26 | 1.00 | 0.83 | We have entered the evening upon the fitrah of Islam, and the word of… |

## Count differences for review (NOT applied by crosscheck)

The MIT DB carries a `count` per item. Counts are only proposed in the prefilled review sheet for **identical** matches;
near matches with a different count are left for manual review. Scripts never change counts without a review-sheet row.

| OpenDua entry | Variant | MIT # | MIT count | Default seed repeatCount | Match | MIT translation preview |
|---|---|---:|---:|---:|---|---|
| entry-000076 | standard | 5 | 3 | 1 | near | (1) Say, I seek refuge in the Lord of daybreak (2) From the evil of t… |
| entry-000080 | morning | 12 | 4 | 1 | identical | O Allah, verily I have reached the morning and call on You, the beare… |
| entry-000080 | evening | 13 | 4 | 1 | identical | O Allah, verily I have reached the evening and call on You, the beare… |
| entry-000082 | standard | 16 | 3 | 1 | identical | (O Allah, grant my body health, O Allah, grant my hearing health, O A… |
| entry-000083 | standard | 17 | 7 | 1 | identical | Allah is Sufficient for me, none has the right to be worshipped excep… |
| entry-000086 | standard | 20 | 3 | 1 | identical | In the name of Allah with whose name nothing is harmed on earth nor i… |
| entry-000087 | standard | 21 | 3 | 1 | near | I am pleased with Allah as a Lord, and Islam as a religion and Muhamm… |
| entry-000091 | standard | 34 | 100 | 1 | identical | How perfect Allah is and I praise Him. |
| entry-000092 | standard | 28 | 10 | 1 | identical | None has the right to be worshipped except Allah, alone, without part… |
| entry-000093 | standard | 28 | 10 | 1 | identical | None has the right to be worshipped except Allah, alone, without part… |
| entry-000094 | standard | 31 | 3 | 1 | identical | How perfect Allah is and I praise Him by the number of His creation a… |
| entry-000096 | standard | 33 | 100 | 1 | identical | I seek Allaah’s forgiveness and I turn to Him in repentance. |
| entry-000097 | standard | 30 | 3 | 1 | identical | I take refuge in Allah’s perfect words from the evil He has created. |
| entry-000098 | standard | 29 | 10 | 1 | identical | O Allaah, send prayers and peace upon our Prophet Muhammad. |

## All matches

| OpenDua entry | Variant | Dua id | Match | MIT # | MIT count | Overlap | Jaccard |
|---|---|---|---|---:|---:|---:|---:|
| entry-000075 | standard | dua-000081 | identical | 2 | 1 | 1.00 | 1.00 |
| entry-000076 | standard | dua-000082 | near | 5 | 3 | 0.94 | 0.38 |
| entry-000077 | morning | dua-000083 | identical | 7 | 1 | 1.00 | 1.00 |
| entry-000077 | evening | dua-000084 | identical | 8 | 1 | 1.00 | 1.00 |
| entry-000078 | morning | dua-000085 | identical | 9 | 1 | 1.00 | 1.00 |
| entry-000078 | evening | dua-000086 | identical | 10 | 1 | 1.00 | 1.00 |
| entry-000079 | standard | dua-000087 | identical | 11 | 1 | 1.00 | 1.00 |
| entry-000080 | morning | dua-000088 | identical | 12 | 4 | 1.00 | 1.00 |
| entry-000080 | evening | dua-000089 | identical | 13 | 4 | 1.00 | 1.00 |
| entry-000081 | morning | dua-000090 | identical | 14 | 1 | 1.00 | 1.00 |
| entry-000081 | evening | dua-000091 | identical | 15 | 1 | 1.00 | 1.00 |
| entry-000082 | standard | dua-000092 | identical | 16 | 3 | 1.00 | 1.00 |
| entry-000083 | standard | dua-000093 | identical | 17 | 7 | 1.00 | 1.00 |
| entry-000084 | standard | dua-000094 | identical | 18 | 1 | 1.00 | 1.00 |
| entry-000085 | standard | dua-000095 | identical | 19 | 1 | 1.00 | 1.00 |
| entry-000086 | standard | dua-000096 | identical | 20 | 3 | 1.00 | 1.00 |
| entry-000087 | standard | dua-000097 | near | 21 | 3 | 1.00 | 0.64 |
| entry-000088 | standard | dua-000098 | identical | 22 | 1 | 1.00 | 1.00 |
| entry-000089 | morning | dua-000099 | identical | 23 | 1 | 1.00 | 1.00 |
| entry-000089 | evening | dua-000100 | identical | 24 | 1 | 1.00 | 1.00 |
| entry-000090 | morning | dua-000101 | near | 25 | 1 | 1.00 | 0.83 |
| entry-000090 | evening | dua-000102 | near | 26 | 1 | 1.00 | 0.83 |
| entry-000091 | standard | dua-000103 | identical | 34 | 100 | 1.00 | 1.00 |
| entry-000092 | standard | dua-000104 | identical | 28 | 10 | 1.00 | 1.00 |
| entry-000093 | standard | dua-000105 | identical | 28 | 10 | 1.00 | 1.00 |
| entry-000094 | standard | dua-000106 | identical | 31 | 3 | 1.00 | 1.00 |
| entry-000095 | standard | dua-000107 | identical | 27 | 1 | 1.00 | 1.00 |
| entry-000096 | standard | dua-000108 | identical | 33 | 100 | 1.00 | 1.00 |
| entry-000097 | standard | dua-000109 | identical | 30 | 3 | 1.00 | 1.00 |
| entry-000098 | standard | dua-000110 | identical | 29 | 10 | 1.00 | 1.00 |

## MIT entries not matched by any OpenDua dua

- #1 (count 1): All praise is due to Allah alone, and peace and blessings be upon him after whom there is no other Prophet.
- #3 (count 1): (285) The Messenger has believed in what was revealed to him from his Lord, and [so have] the believers. All…
- #4 (count 3): (1) Say, He is Allah, [who is] One, (2) Allah, the Eternal Refuge.(3) He neither begets nor is born,(4) Nor i…
- #6 (count 3): (1) Say, I seek refuge in the Lord of mankind (2) The Sovereign of mankind (3) The God of mankind (4) From th…
- #32 (count 100): None has the right to be worshipped except Allah, alone, without partner, to Him belongs all sovereignty and…

## Hadith reference cross-check (fawazahmed0/hadith-api, Unlicense)

Checked programmatically on the cached OpenDua catalogue v0.0.5:

- entries carrying structured `references`: 0 of 267
- duas carrying structured `references`: 0
- reference works published by the dataset: 0

OpenDua's `sourceReference` is the Hisn al-Muslim entry number, not a hadith citation, so there are **no hadith references to compare** against hadith-api in this dataset version.
When a later dataset ships structured references, re-run `gradlew :tools-importer:run --args="crosscheck"` and this section will list each reference with its lookup status.

## Optional comparison sources (not contacted)

SunnahSource and UmmahAPI remain comparison-only: their content reuse terms are unconfirmed. No requests are made by this tool; any API key would belong in a local environment variable, never in git, the app or the APK.

See also `morning-evening-mit-reference.md` in this folder for the MIT DB's own virtue (fadl) and source (takhrij) columns on the matched items — reference only, not applied.
