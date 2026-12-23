# OpenDua import dry-run — dataset v0.0.5 (audio v0.0.3)

Generated: 2026-12-23T11:05:11.136581100Z
Pinned URL: https://opendua.org/v0.0.5/catalogue.json
SHA-256: `3178b3d06c4248e25454f762b36814480c40c34a76558542e756eeab3c3d15f8` · 746193 bytes (cached at `tools\cache\catalogue-v0.0.5.json`)

**This is a proposal for review. Nothing has been bundled into the app by this tool.**
Arabic, transliteration and translation are copied unchanged from OpenDua (CC BY 4.0);
window/category, essential flags and audio pairing are the app's own mapping and need sign-off.

## Totals

- entries in dataset: 267
- seed dua entries emitted (all variations): 248
- with a paired recording: 228
- without a paired recording: 20 (reasons below)
- entries with missing Arabic text: 0

## Timeline window proposals

| Window | Collections | Entries | Duas |
|---|---:|---:|---:|
| waking | 1 | 4 | 4 |
| night_last_third | 1 | 6 | 1 |
| duha_daywork | 1 | 2 | 2 |
| dhuhr_meals | 2 | 4 | 6 |
| maghrib_home | 2 | 2 | 2 |
| isha_sleep | 6 | 21 | 21 |

Note: `fajr_morning` and `asr_evening` have no dedicated collections; their entries
come from the morning-and-evening chapter once its entry-level split is approved.

## Situational category proposals

| Category | Collections | Entries | Duas |
|---|---:|---:|---:|
| ANXIETY_HARDSHIP | 18 | 30 | 24 |
| DEATH_BEREAVEMENT | 8 | 12 | 14 |
| DECISIONS | 1 | 1 | 2 |
| EVERYDAY | 8 | 9 | 9 |
| FAMILY_LIFE | 4 | 4 | 5 |
| HAJJ_UMRAH | 8 | 8 | 6 |
| HOSPITALITY | 2 | 2 | 2 |
| ILLNESS_HARDSHIP | 4 | 7 | 8 |
| PURIFICATION_DRESS | 7 | 9 | 9 |
| RAMADAN_FASTING | 4 | 5 | 4 |
| SALAH_FLOW | 14 | 54 | 60 |
| SALAWAT | 1 | 2 | 2 |
| SOCIAL | 15 | 16 | 15 |
| TRAVEL | 11 | 12 | 12 |
| WEATHER_NATURE | 7 | 10 | 10 |

## Variants (an entry with several variations contributes one seed entry per variant)

| Entry | Variants with duas |
|---|---|
| entry-000074 `istikharah-seeking-allahs-counsel` | religion-life-outcome (1), immediate-and-later (1) |
| entry-000077 `morning-and-evening-3` | morning (1), evening (1) |
| entry-000078 `morning-and-evening-4` | morning (1), evening (1) |
| entry-000080 `morning-and-evening-6` | morning (1), evening (1) |
| entry-000081 `morning-and-evening-7` | morning (1), evening (1) |
| entry-000089 `morning-and-evening-15` | morning (1), evening (1) |
| entry-000090 `morning-and-evening-16` | morning (1), evening (1) |
| entry-000160 `a-child-in-the-funeral-prayer-1` | primary (1), alternative (1) |
| entry-000162 `bereaved` | primary (1), alternative (1) |
| entry-000178 `before-eating-1` | before-eating (1), when-forgotten (1) |
| entry-000179 `before-eating-2` | food (1), milk (1) |
| entry-000207 `traveling` | outbound (1), returning (1) |
| entry-000218 `if-something-happens-to-please-you-or-to-displease-you` | pleased (1), displeased (1) |

## Audio pairing (OpenDua audio v0.0.3)

Rule: paired by index only when a recitation step has as many recordings as duas;
otherwise no audio path is set (never guessed).

| Entry | Dua | Variant | Reason |
|---|---|---|---|
| entry-000031 `beginning-of-the-prayer-5` | dua-000029 | standard | ambiguous: 4 duas / 1 recordings in one step |
| entry-000031 `beginning-of-the-prayer-5` | dua-000030 | standard | ambiguous: 4 duas / 1 recordings in one step |
| entry-000031 `beginning-of-the-prayer-5` | dua-000031 | standard | ambiguous: 4 duas / 1 recordings in one step |
| entry-000031 `beginning-of-the-prayer-5` | dua-000032 | standard | ambiguous: 4 duas / 1 recordings in one step |
| entry-000066 `after-completing-the-prayer-1` | dua-000067 | standard | ambiguous: 2 duas / 1 recordings in one step |
| entry-000066 `after-completing-the-prayer-1` | dua-000068 | standard | ambiguous: 2 duas / 1 recordings in one step |
| entry-000067 `after-completing-the-prayer-2` | dua-000069 | standard | ambiguous: 2 duas / 1 recordings in one step |
| entry-000067 `after-completing-the-prayer-2` | dua-000070 | standard | ambiguous: 2 duas / 1 recordings in one step |
| entry-000069 `after-completing-the-prayer-4` | dua-000072 | standard | ambiguous: 4 duas / 1 recordings in one step |
| entry-000069 `after-completing-the-prayer-4` | dua-000073 | standard | ambiguous: 4 duas / 1 recordings in one step |
| entry-000069 `after-completing-the-prayer-4` | dua-000074 | standard | ambiguous: 4 duas / 1 recordings in one step |
| entry-000069 `after-completing-the-prayer-4` | dua-000075 | standard | ambiguous: 4 duas / 1 recordings in one step |
| entry-000074 `istikharah-seeking-allahs-counsel` | dua-000262 | immediate-and-later | no recording published |
| entry-000106 `before-sleeping-8` | dua-000118 | standard | ambiguous: 3 duas / 1 recordings in one step |
| entry-000106 `before-sleeping-8` | dua-000119 | standard | ambiguous: 3 duas / 1 recordings in one step |
| entry-000106 `before-sleeping-8` | dua-000120 | standard | ambiguous: 3 duas / 1 recordings in one step |
| entry-000119 `immediately-following-the-witr-prayer` | dua-000130 | standard | ambiguous: 2 duas / 1 recordings in one step |
| entry-000119 `immediately-following-the-witr-prayer` | dua-000131 | standard | ambiguous: 2 duas / 1 recordings in one step |
| entry-000243 `when-you-feel-a-pain-in-your-body` | dua-000243 | standard | ambiguous: 2 duas / 1 recordings in one step |
| entry-000243 `when-you-feel-a-pain-in-your-body` | dua-000244 | standard | ambiguous: 2 duas / 1 recordings in one step |

## Ambiguous — needs an entry-level split before import

24 entries cover BOTH morning and evening adhkar. An entry-level split (scholar review) is required before these enter the timeline. Candidate targets: morning items -> fajr_morning, evening items -> asr_evening.

Entries in the ambiguous collections (titles are dataset metadata, shown for review):

| Entry id | Slug | Title | Source ref |
|---|---|---|---|
| entry-000075 | morning-and-evening-1 | Words of remembrance for morning and evening (1 of 24) | 75 |
| entry-000076 | morning-and-evening-2 | Words of remembrance for morning and evening (2 of 24) | 76 |
| entry-000077 | morning-and-evening-3 | Words of remembrance for morning and evening (3 of 24) | 77 |
| entry-000078 | morning-and-evening-4 | Words of remembrance for morning and evening (4 of 24) | 78 |
| entry-000079 | morning-and-evening-5 | Words of remembrance for morning and evening (5 of 24) | 79 |
| entry-000080 | morning-and-evening-6 | Words of remembrance for morning and evening (6 of 24) | 80 |
| entry-000081 | morning-and-evening-7 | Words of remembrance for morning and evening (7 of 24) | 81 |
| entry-000082 | morning-and-evening-8 | Words of remembrance for morning and evening (8 of 24) | 82 |
| entry-000083 | morning-and-evening-9 | Words of remembrance for morning and evening (9 of 24) | 83 |
| entry-000084 | morning-and-evening-10 | Words of remembrance for morning and evening (10 of 24) | 84 |
| entry-000085 | morning-and-evening-11 | Words of remembrance for morning and evening (11 of 24) | 85 |
| entry-000086 | morning-and-evening-12 | Words of remembrance for morning and evening (12 of 24) | 86 |
| entry-000087 | morning-and-evening-13 | Words of remembrance for morning and evening (13 of 24) | 87 |
| entry-000088 | morning-and-evening-14 | Words of remembrance for morning and evening (14 of 24) | 88 |
| entry-000089 | morning-and-evening-15 | Words of remembrance for morning and evening (15 of 24) | 89 |
| entry-000090 | morning-and-evening-16 | Words of remembrance for morning and evening (16 of 24) | 90 |
| entry-000091 | morning-and-evening-17 | Words of remembrance for morning and evening (17 of 24) | 91 |
| entry-000092 | morning-and-evening-18 | Words of remembrance for morning and evening (18 of 24) | 92 |
| entry-000093 | morning-and-evening-19 | Words of remembrance for morning and evening (19 of 24) | 93 |
| entry-000094 | morning-and-evening-20 | Words of remembrance for morning and evening (20 of 24) | 94 |
| entry-000095 | morning-and-evening-21 | Words of remembrance for morning and evening (21 of 24) | 95 |
| entry-000096 | morning-and-evening-22 | Words of remembrance for morning and evening (22 of 24) | 96 |
| entry-000097 | morning-and-evening-23 | Words of remembrance for morning and evening (23 of 24) | 97 |
| entry-000098 | morning-and-evening-24 | Words of remembrance for morning and evening (24 of 24) | 98 |

## Held — virtue context, not standalone duas

- **reward-for-visiting-the-sick** (entry-000149)
- **excellence-of-asking-for-allahs-blessings-upon-the-prophet-pbuh** (entry-000219)
- **excellence-of-asking-for-allahs-blessings-upon-the-prophet-pbuh** (entry-000220)
- **excellence-of-asking-for-allahs-blessings-upon-the-prophet-pbuh** (entry-000221)
- **excellence-of-asking-for-allahs-blessings-upon-the-prophet-pbuh** (entry-000222)
- **excellence-of-asking-for-allahs-blessings-upon-the-prophet-pbuh** (entry-000223)
- **spreading-the-greetings-of-salam-peace** (entry-000224)
- **spreading-the-greetings-of-salam-peace** (entry-000225)
- **spreading-the-greetings-of-salam-peace** (entry-000226)
- **excellence-of-remembering-allah** (entry-000254)
- **excellence-of-remembering-allah** (entry-000255)
- **excellence-of-remembering-allah** (entry-000256)
- **excellence-of-remembering-allah** (entry-000257)
- **excellence-of-remembering-allah** (entry-000258)
- **excellence-of-remembering-allah** (entry-000259)
- **excellence-of-remembering-allah** (entry-000260)
- **excellence-of-remembering-allah** (entry-000261)
- **excellence-of-remembering-allah** (entry-000262)
- **excellence-of-remembering-allah** (entry-000263)
- **excellence-of-remembering-allah** (entry-000264)
- **excellence-of-remembering-allah** (entry-000265)
- **how-the-prophet-glorified-allah** (entry-000266)
- **types-of-goodness-and-good-etiquette-for-community-life** (entry-000267)

## Unknown slugs (must be resolved before approval)

_none_

## Essential-mode proposal (editorial picks, no text changed)

Rule: first invocation of each timeline collection plus the single repentance dua.

- `after-eating-1` -> entry-000180
- `before-eating-1` -> entry-000178
- `before-sleeping-1` -> entry-000099
- `repentance-and-seeking-forgiveness-3` -> entry-000250
- `seek-allahs-protection-for-children` -> entry-000146
- `when-entering-the-home` -> entry-000018
- `when-leaving-the-home-1` -> entry-000016
- `when-you-wake-up-1` -> entry-000001

## Field coverage gaps (resolve during scholar review)

- **Grading / virtueNote:** OpenDua exposes structured references, not gradings; this tool does NOT interpret
  them. Every emitted entry has `grading = ""` and `virtueNote = ""` pending the cross-check against
  Morning-And-Evening-Adhkar-DB (MIT) and hadith-api (Unlicense) plus scholar review.
- **Repeat counts:** not carried in the parsed fields; default 1 pending review.

## Collection mapping detail

| Slug | Decision | Detection |
|---|---|---|
| `when-you-wake-up` | window: waking (WAKING) | slug-prefix |
| `when-you-wake-up` | window: waking (WAKING) | slug-prefix |
| `when-you-wake-up` | window: waking (WAKING) | slug-prefix |
| `when-you-wake-up` | window: waking (WAKING) | slug-prefix |
| `when-getting-dressed` | situational: PURIFICATION_DRESS | slug-prefix |
| `when-putting-on-new-clothes` | situational: PURIFICATION_DRESS | slug-prefix |
| `someone-who-has-put-on-new-clothes` | situational: SOCIAL | slug-prefix |
| `someone-who-has-put-on-new-clothes` | situational: SOCIAL | slug-prefix |
| `when-undressing` | situational: PURIFICATION_DRESS | slug-prefix |
| `entering-the-restroom` | situational: PURIFICATION_DRESS | slug-prefix |
| `leaving-the-restroom` | situational: PURIFICATION_DRESS | slug-prefix |
| `before-performing-ablution` | situational: PURIFICATION_DRESS | slug-prefix |
| `completing-ablution` | situational: PURIFICATION_DRESS | slug-prefix |
| `completing-ablution` | situational: PURIFICATION_DRESS | slug-prefix |
| `completing-ablution` | situational: PURIFICATION_DRESS | slug-prefix |
| `when-leaving-the-home` | window: duha_daywork (LEAVING_HOME) | slug-prefix |
| `when-leaving-the-home` | window: duha_daywork (LEAVING_HOME) | slug-prefix |
| `when-entering-the-home` | window: maghrib_home (ENTERING_HOME) | slug-prefix |
| `going-to-the-mosque` | situational: SALAH_FLOW | slug-prefix |
| `entering-the-mosque` | situational: SALAH_FLOW | slug-prefix |
| `leaving-the-mosque` | situational: SALAH_FLOW | slug-prefix |
| `hearing-the-athan-call-to-prayer` | situational: SALAH_FLOW | slug-prefix |
| `hearing-the-athan-call-to-prayer` | situational: SALAH_FLOW | slug-prefix |
| `hearing-the-athan-call-to-prayer` | situational: SALAH_FLOW | slug-prefix |
| `hearing-the-athan-call-to-prayer` | situational: SALAH_FLOW | slug-prefix |
| `hearing-the-athan-call-to-prayer` | situational: SALAH_FLOW | slug-prefix |
| `beginning-of-the-prayer` | situational: SALAH_FLOW | slug-prefix |
| `beginning-of-the-prayer` | situational: SALAH_FLOW | slug-prefix |
| `beginning-of-the-prayer` | situational: SALAH_FLOW | slug-prefix |
| `beginning-of-the-prayer` | situational: SALAH_FLOW | slug-prefix |
| `beginning-of-the-prayer` | situational: SALAH_FLOW | slug-prefix |
| `beginning-of-the-prayer` | situational: SALAH_FLOW | slug-prefix |
| `during-ruki-bowing-in-prayer` | situational: SALAH_FLOW | slug-prefix |
| `during-ruki-bowing-in-prayer` | situational: SALAH_FLOW | slug-prefix |
| `during-ruki-bowing-in-prayer` | situational: SALAH_FLOW | slug-prefix |
| `during-ruki-bowing-in-prayer` | situational: SALAH_FLOW | slug-prefix |
| `during-ruki-bowing-in-prayer` | situational: SALAH_FLOW | slug-prefix |
| `rising-from-the-ruki` | situational: SALAH_FLOW | slug-prefix |
| `rising-from-the-ruki` | situational: SALAH_FLOW | slug-prefix |
| `rising-from-the-ruki` | situational: SALAH_FLOW | slug-prefix |
| `during-sujood` | situational: SALAH_FLOW | slug-prefix |
| `during-sujood` | situational: SALAH_FLOW | slug-prefix |
| `during-sujood` | situational: SALAH_FLOW | slug-prefix |
| `during-sujood` | situational: SALAH_FLOW | slug-prefix |
| `during-sujood` | situational: SALAH_FLOW | slug-prefix |
| `during-sujood` | situational: SALAH_FLOW | slug-prefix |
| `during-sujood` | situational: SALAH_FLOW | slug-prefix |
| `sitting-between-two-prostrations` | situational: SALAH_FLOW | slug-prefix |
| `sitting-between-two-prostrations` | situational: SALAH_FLOW | slug-prefix |
| `prostrating-due-to-recitation-of-the-quran` | situational: SALAH_FLOW | slug-prefix |
| `prostrating-due-to-recitation-of-the-quran` | situational: SALAH_FLOW | slug-prefix |
| `at-tashahhud-sitting-in-prayer` | situational: SALAH_FLOW | slug-prefix |
| `recite-blessings-on-the-prophet-after-the-tashahhud` | situational: SALAWAT | slug-prefix |
| `recite-blessings-on-the-prophet-after-the-tashahhud` | situational: SALAWAT | slug-prefix |
| `after-the-final-tash-ahhud-and-before-ending-the-prayer` | situational: SALAH_FLOW | slug-prefix |
| `after-the-final-tash-ahhud-and-before-ending-the-prayer` | situational: SALAH_FLOW | slug-prefix |
| `after-the-final-tash-ahhud-and-before-ending-the-prayer` | situational: SALAH_FLOW | slug-prefix |
| `after-the-final-tash-ahhud-and-before-ending-the-prayer` | situational: SALAH_FLOW | slug-prefix |
| `after-the-final-tash-ahhud-and-before-ending-the-prayer` | situational: SALAH_FLOW | slug-prefix |
| `after-the-final-tash-ahhud-and-before-ending-the-prayer` | situational: SALAH_FLOW | slug-prefix |
| `after-the-final-tash-ahhud-and-before-ending-the-prayer` | situational: SALAH_FLOW | slug-prefix |
| `after-the-final-tash-ahhud-and-before-ending-the-prayer` | situational: SALAH_FLOW | slug-prefix |
| `after-the-final-tash-ahhud-and-before-ending-the-prayer` | situational: SALAH_FLOW | slug-prefix |
| `after-the-final-tash-ahhud-and-before-ending-the-prayer` | situational: SALAH_FLOW | slug-prefix |
| `after-the-final-tash-ahhud-and-before-ending-the-prayer` | situational: SALAH_FLOW | slug-prefix |
| `after-completing-the-prayer` | situational: SALAH_FLOW | slug-prefix |
| `after-completing-the-prayer` | situational: SALAH_FLOW | slug-prefix |
| `after-completing-the-prayer` | situational: SALAH_FLOW | slug-prefix |
| `after-completing-the-prayer` | situational: SALAH_FLOW | slug-prefix |
| `after-completing-the-prayer` | situational: SALAH_FLOW | slug-prefix |
| `after-completing-the-prayer` | situational: SALAH_FLOW | slug-prefix |
| `after-completing-the-prayer` | situational: SALAH_FLOW | slug-prefix |
| `after-completing-the-prayer` | situational: SALAH_FLOW | slug-prefix |
| `istikharah-seeking-allahs-counsel` | situational: DECISIONS | slug-prefix |
| `morning-and-evening` | ambiguous | slug-prefix |
| `morning-and-evening` | ambiguous | slug-prefix |
| `morning-and-evening` | ambiguous | slug-prefix |
| `morning-and-evening` | ambiguous | slug-prefix |
| `morning-and-evening` | ambiguous | slug-prefix |
| `morning-and-evening` | ambiguous | slug-prefix |
| `morning-and-evening` | ambiguous | slug-prefix |
| `morning-and-evening` | ambiguous | slug-prefix |
| `morning-and-evening` | ambiguous | slug-prefix |
| `morning-and-evening` | ambiguous | slug-prefix |
| `morning-and-evening` | ambiguous | slug-prefix |
| `morning-and-evening` | ambiguous | slug-prefix |
| `morning-and-evening` | ambiguous | slug-prefix |
| `morning-and-evening` | ambiguous | slug-prefix |
| `morning-and-evening` | ambiguous | slug-prefix |
| `morning-and-evening` | ambiguous | slug-prefix |
| `morning-and-evening` | ambiguous | slug-prefix |
| `morning-and-evening` | ambiguous | slug-prefix |
| `morning-and-evening` | ambiguous | slug-prefix |
| `morning-and-evening` | ambiguous | slug-prefix |
| `morning-and-evening` | ambiguous | slug-prefix |
| `morning-and-evening` | ambiguous | slug-prefix |
| `morning-and-evening` | ambiguous | slug-prefix |
| `morning-and-evening` | ambiguous | slug-prefix |
| `before-sleeping` | window: isha_sleep (SLEEP) | slug-prefix |
| `before-sleeping` | window: isha_sleep (SLEEP) | slug-prefix |
| `before-sleeping` | window: isha_sleep (SLEEP) | slug-prefix |
| `before-sleeping` | window: isha_sleep (SLEEP) | slug-prefix |
| `before-sleeping` | window: isha_sleep (SLEEP) | slug-prefix |
| `before-sleeping` | window: isha_sleep (SLEEP) | slug-prefix |
| `before-sleeping` | window: isha_sleep (SLEEP) | slug-prefix |
| `before-sleeping` | window: isha_sleep (SLEEP) | slug-prefix |
| `before-sleeping` | window: isha_sleep (SLEEP) | slug-prefix |
| `before-sleeping` | window: isha_sleep (SLEEP) | slug-prefix |
| `before-sleeping` | window: isha_sleep (SLEEP) | slug-prefix |
| `before-sleeping` | window: isha_sleep (SLEEP) | slug-prefix |
| `before-sleeping` | window: isha_sleep (SLEEP) | slug-prefix |
| `if-you-stir-in-the-night` | window: isha_sleep (NIGHT) | slug-prefix |
| `if-you-are-afraid-to-go-to-sleep-or-feel-lonely-and-depressed` | window: isha_sleep (SLEEP) | slug-prefix |
| `if-you-have-a-bad-dream-or-nightmare` | window: isha_sleep (NIGHT) | slug-prefix |
| `if-you-have-a-bad-dream-or-nightmare` | window: isha_sleep (NIGHT) | slug-prefix |
| `qunut-in-the-witr-prayer` | window: isha_sleep (WITR) | slug-prefix |
| `qunut-in-the-witr-prayer` | window: isha_sleep (WITR) | slug-prefix |
| `qunut-in-the-witr-prayer` | window: isha_sleep (WITR) | slug-prefix |
| `immediately-following-the-witr-prayer` | window: isha_sleep (WITR) | slug-prefix |
| `times-of-worry-and-grief` | situational: ANXIETY_HARDSHIP | slug-prefix |
| `times-of-worry-and-grief` | situational: ANXIETY_HARDSHIP | slug-prefix |
| `anguish` | situational: ANXIETY_HARDSHIP | slug-prefix |
| `anguish` | situational: ANXIETY_HARDSHIP | slug-prefix |
| `anguish` | situational: ANXIETY_HARDSHIP | slug-prefix |
| `anguish` | situational: ANXIETY_HARDSHIP | slug-prefix |
| `when-you-meet-an-adversary-or-a-powerful-ruler` | situational: ANXIETY_HARDSHIP | slug-prefix |
| `when-you-meet-an-adversary-or-a-powerful-ruler` | situational: ANXIETY_HARDSHIP | slug-prefix |
| `when-you-meet-an-adversary-or-a-powerful-ruler` | situational: ANXIETY_HARDSHIP | slug-prefix |
| `oppression-of-rulers` | situational: ANXIETY_HARDSHIP | slug-prefix |
| `oppression-of-rulers` | situational: ANXIETY_HARDSHIP | slug-prefix |
| `an-enemy` | situational: ANXIETY_HARDSHIP | slug-prefix |
| `if-you-fear-people-may-harm-you` | situational: ANXIETY_HARDSHIP | slug-prefix |
| `if-you-are-stricken-by-doubt-in-your-faith` | situational: ANXIETY_HARDSHIP | slug-prefix |
| `if-you-are-stricken-by-doubt-in-your-faith` | situational: ANXIETY_HARDSHIP | slug-prefix |
| `if-you-are-stricken-by-doubt-in-your-faith` | situational: ANXIETY_HARDSHIP | slug-prefix |
| `settling-of-a-debt` | situational: ANXIETY_HARDSHIP | slug-prefix |
| `settling-of-a-debt` | situational: ANXIETY_HARDSHIP | slug-prefix |
| `distractions-of-satan-during-the-prayer-and-recitation-of-the-quran` | situational: SALAH_FLOW | slug-prefix |
| `when-you-find-something-becoming-difficult-for-you` | situational: ANXIETY_HARDSHIP | slug-prefix |
| `if-you-commit-a-sin` | situational: ANXIETY_HARDSHIP | slug-prefix |
| `devil-and-his-promptings` | situational: ANXIETY_HARDSHIP | slug-prefix |
| `devil-and-his-promptings` | situational: ANXIETY_HARDSHIP | slug-prefix |
| `devil-and-his-promptings` | situational: ANXIETY_HARDSHIP | slug-prefix |
| `when-something-you-dislike-happens-or-for-when-you-fail-to-achieve` | situational: ANXIETY_HARDSHIP | slug-prefix |
| `congratulations-for-new-parents-and-how-they-should-respond` | situational: FAMILY_LIFE | slug-prefix |
| `seek-allahs-protection-for-children` | window: maghrib_home (CHILDREN) | slug-prefix |
| `visiting-the-sick` | situational: ILLNESS_HARDSHIP | slug-prefix |
| `visiting-the-sick` | situational: ILLNESS_HARDSHIP | slug-prefix |
| `reward-for-visiting-the-sick` | held (virtue) | slug-prefix |
| `terminally-ill` | situational: ILLNESS_HARDSHIP | slug-prefix |
| `terminally-ill` | situational: ILLNESS_HARDSHIP | slug-prefix |
| `terminally-ill` | situational: ILLNESS_HARDSHIP | slug-prefix |
| `what-to-encourage-the-dying-person-to-say` | situational: ILLNESS_HARDSHIP | slug-prefix |
| `when-tragedy-strikes` | situational: DEATH_BEREAVEMENT | slug-prefix |
| `closing-the-eyes-of-the-dead` | situational: DEATH_BEREAVEMENT | slug-prefix |
| `dead-in-the-funeral-prayer` | situational: DEATH_BEREAVEMENT | slug-prefix |
| `dead-in-the-funeral-prayer` | situational: DEATH_BEREAVEMENT | slug-prefix |
| `dead-in-the-funeral-prayer` | situational: DEATH_BEREAVEMENT | slug-prefix |
| `dead-in-the-funeral-prayer` | situational: DEATH_BEREAVEMENT | slug-prefix |
| `a-child-in-the-funeral-prayer` | situational: DEATH_BEREAVEMENT | slug-prefix |
| `a-child-in-the-funeral-prayer` | situational: DEATH_BEREAVEMENT | slug-prefix |
| `bereaved` | situational: DEATH_BEREAVEMENT | slug-prefix |
| `when-placing-the-dead-in-his-grave` | situational: DEATH_BEREAVEMENT | slug-prefix |
| `after-burying-the-dead` | situational: DEATH_BEREAVEMENT | slug-prefix |
| `visiting-the-graves` | situational: DEATH_BEREAVEMENT | slug-prefix |
| `when-the-wind-blows` | situational: WEATHER_NATURE | slug-prefix |
| `when-the-wind-blows` | situational: WEATHER_NATURE | slug-prefix |
| `when-it-thunders` | situational: WEATHER_NATURE | slug-prefix |
| `rain` | situational: WEATHER_NATURE | slug-prefix |
| `rain` | situational: WEATHER_NATURE | slug-prefix |
| `rain` | situational: WEATHER_NATURE | slug-prefix |
| `when-it-rains` | situational: WEATHER_NATURE | slug-prefix |
| `after-it-rains` | situational: WEATHER_NATURE | slug-prefix |
| `withholding-of-the-rain` | situational: WEATHER_NATURE | slug-prefix |
| `sighting-the-new-moon` | situational: WEATHER_NATURE | slug-prefix |
| `breaking-the-fast` | situational: RAMADAN_FASTING | slug-prefix |
| `breaking-the-fast` | situational: RAMADAN_FASTING | slug-prefix |
| `before-eating` | window: dhuhr_meals (BEFORE_EATING) | slug-prefix |
| `before-eating` | window: dhuhr_meals (BEFORE_EATING) | slug-prefix |
| `after-eating` | window: dhuhr_meals (AFTER_EATING) | slug-prefix |
| `after-eating` | window: dhuhr_meals (AFTER_EATING) | slug-prefix |
| `a-dinner-guests-invocation-for-his-host` | situational: HOSPITALITY | slug-prefix |
| `someone-who-gives-you-drink-or-offers-it-to-you` | situational: HOSPITALITY | slug-prefix |
| `a-family-who-invites-you-to-break-your-fast-with-them` | situational: RAMADAN_FASTING | slug-prefix |
| `someone-who-offers-you-food-when-you-are-fasting-which-you-decline` | situational: RAMADAN_FASTING | slug-prefix |
| `when-you-are-fasting-and-someone-is-rude-to-you` | situational: RAMADAN_FASTING | slug-prefix |
| `when-you-see-the-first-dates-of-the-season` | situational: EVERYDAY | slug-prefix |
| `sneezing` | situational: EVERYDAY | slug-prefix |
| `disbeliever-if-he-sneezes-and-praises-allah` | situational: EVERYDAY | slug-prefix |
| `groom` | situational: FAMILY_LIFE | slug-prefix |
| `grooms-supplication-on-the-wedding-night-or-when-buying-an-animal` | situational: FAMILY_LIFE | slug-prefix |
| `before-intercourse` | situational: FAMILY_LIFE | slug-prefix |
| `anger` | situational: ANXIETY_HARDSHIP | slug-prefix |
| `if-you-see-someone-afflicted-by-misfortune` | situational: SOCIAL | slug-prefix |
| `while-sitting-in-an-assembly` | situational: SOCIAL | slug-prefix |
| `expiation-of-assembly-kaffaratul-majlis` | situational: SOCIAL | slug-prefix |
| `someone-who-says-may-allah-forgive-you` | situational: SOCIAL | slug-prefix |
| `someone-who-does-good-to-you` | situational: SOCIAL | slug-prefix |
| `allahs-protection-from-the-false-messiah` | situational: ANXIETY_HARDSHIP | slug-prefix |
| `someone-who-tells-you-i-love-you-for-the-sake-of-allah` | situational: SOCIAL | slug-prefix |
| `someone-who-offers-you-a-share-of-his-wealth` | situational: SOCIAL | slug-prefix |
| `receipt-of-the-loan-for-someone-who-lends-you-money` | situational: SOCIAL | slug-prefix |
| `fear-of-shirk` | situational: ANXIETY_HARDSHIP | slug-prefix |
| `someone-who-tells-you-may-allah-bless-you` | situational: SOCIAL | slug-prefix |
| `evil-portent` | situational: ANXIETY_HARDSHIP | slug-prefix |
| `riding-in-a-vehicle-or-on-an-animal` | situational: TRAVEL | slug-prefix |
| `traveling` | situational: TRAVEL | slug-prefix |
| `entering-a-town-or-city` | situational: TRAVEL | slug-prefix |
| `entering-a-market` | situational: TRAVEL | slug-prefix |
| `when-your-vehicle-or-mount-begins-to-fail` | situational: TRAVEL | slug-prefix |
| `travelers-invocation-for-the-one-he-leaves-behind` | situational: TRAVEL | slug-prefix |
| `residents-invocations-for-the-traveler` | situational: TRAVEL | slug-prefix |
| `residents-invocations-for-the-traveler` | situational: TRAVEL | slug-prefix |
| `glorifying-and-magnifying-allah-on-the-journey` | situational: TRAVEL | slug-prefix |
| `travelers-invocation-at-dawn` | situational: TRAVEL | slug-prefix |
| `a-layover-stopping-along-the-way-on-the-journey` | situational: TRAVEL | slug-prefix |
| `returning-from-a-journey` | situational: TRAVEL | slug-prefix |
| `if-something-happens-to-please-you-or-to-displease-you` | situational: EVERYDAY | slug-prefix |
| `excellence-of-asking-for-allahs-blessings-upon-the-prophet-pbuh` | held (virtue) | slug-prefix |
| `excellence-of-asking-for-allahs-blessings-upon-the-prophet-pbuh` | held (virtue) | slug-prefix |
| `excellence-of-asking-for-allahs-blessings-upon-the-prophet-pbuh` | held (virtue) | slug-prefix |
| `excellence-of-asking-for-allahs-blessings-upon-the-prophet-pbuh` | held (virtue) | slug-prefix |
| `excellence-of-asking-for-allahs-blessings-upon-the-prophet-pbuh` | held (virtue) | slug-prefix |
| `spreading-the-greetings-of-salam-peace` | held (virtue) | slug-prefix |
| `spreading-the-greetings-of-salam-peace` | held (virtue) | slug-prefix |
| `spreading-the-greetings-of-salam-peace` | held (virtue) | slug-prefix |
| `reply-to-a-disbeliever-if-he-says-salam-to-you` | situational: SOCIAL | slug-prefix |
| `hearing-the-cocks-crow-or-the-bray-of-a-donkey` | situational: EVERYDAY | slug-prefix |
| `hearing-a-dog-barking-in-the-night` | situational: EVERYDAY | slug-prefix |
| `someone-you-have-spoken-ill-to` | situational: SOCIAL | slug-prefix |
| `how-a-muslim-should-praise-another-muslim` | situational: SOCIAL | slug-prefix |
| `what-a-muslim-should-say-when-he-is-praised` | situational: SOCIAL | slug-prefix |
| `pilgrims-announcement-of-his-arrival-for-hajj-or-umrah` | situational: HAJJ_UMRAH | slug-prefix |
| `saying-allahu-akbar-when-passing-the-black-stone` | situational: HAJJ_UMRAH | slug-prefix |
| `between-the-yemenite-corner-and-the-black-stone` | situational: HAJJ_UMRAH | slug-prefix |
| `while-standing-at-safa-and-marwah` | situational: HAJJ_UMRAH | slug-prefix |
| `on-the-day-of-arafat` | situational: HAJJ_UMRAH | slug-prefix |
| `at-the-sacred-area-of-muzdalifah` | situational: HAJJ_UMRAH | slug-prefix |
| `saying-allahu-akbar-while-stoning-the-three-pillars-at-mina` | situational: HAJJ_UMRAH | slug-prefix |
| `when-surprised-or-startled` | situational: EVERYDAY | slug-prefix |
| `when-surprised-or-startled` | situational: EVERYDAY | slug-prefix |
| `when-something-that-pleases-you-happens` | situational: EVERYDAY | slug-prefix |
| `when-you-feel-a-pain-in-your-body` | situational: ILLNESS_HARDSHIP | slug-prefix |
| `when-you-fear-you-may-afflict-something-with-the-evil-eye` | situational: SOCIAL | slug-prefix |
| `when-you-feel-frightened` | situational: ANXIETY_HARDSHIP | slug-prefix |
| `when-slaughtering-or-sacrificing-an-animal` | situational: HAJJ_UMRAH | slug-prefix |
| `foil-the-devils-plots` | situational: ANXIETY_HARDSHIP | slug-prefix |
| `repentance-and-seeking-forgiveness` | window: night_last_third (ISTIGHFAR) | slug-prefix |
| `repentance-and-seeking-forgiveness` | window: night_last_third (ISTIGHFAR) | slug-prefix |
| `repentance-and-seeking-forgiveness` | window: night_last_third (ISTIGHFAR) | slug-prefix |
| `repentance-and-seeking-forgiveness` | window: night_last_third (ISTIGHFAR) | slug-prefix |
| `repentance-and-seeking-forgiveness` | window: night_last_third (ISTIGHFAR) | slug-prefix |
| `repentance-and-seeking-forgiveness` | window: night_last_third (ISTIGHFAR) | slug-prefix |
| `excellence-of-remembering-allah` | held (virtue) | slug-prefix |
| `excellence-of-remembering-allah` | held (virtue) | slug-prefix |
| `excellence-of-remembering-allah` | held (virtue) | slug-prefix |
| `excellence-of-remembering-allah` | held (virtue) | slug-prefix |
| `excellence-of-remembering-allah` | held (virtue) | slug-prefix |
| `excellence-of-remembering-allah` | held (virtue) | slug-prefix |
| `excellence-of-remembering-allah` | held (virtue) | slug-prefix |
| `excellence-of-remembering-allah` | held (virtue) | slug-prefix |
| `excellence-of-remembering-allah` | held (virtue) | slug-prefix |
| `excellence-of-remembering-allah` | held (virtue) | slug-prefix |
| `excellence-of-remembering-allah` | held (virtue) | slug-prefix |
| `excellence-of-remembering-allah` | held (virtue) | slug-prefix |
| `how-the-prophet-glorified-allah` | held (virtue) | slug-prefix |
| `types-of-goodness-and-good-etiquette-for-community-life` | held (virtue) | slug-prefix |
