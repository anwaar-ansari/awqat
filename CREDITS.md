# Credits and licences

Awqat bundles content, audio and code from the sources below. This file
mirrors the in-app **Settings → Sources and licences** screen and the
`app/src/main/assets/sources/sources.json` metadata.

## OpenDua — bundled content (CC BY 4.0)

- Website: https://opendua.org · Dataset: **v0.0.5** (2026-11-21)
- Licence of OpenDua's editorial text, transliteration, translation and
  dataset structure: **CC BY 4.0** — https://creativecommons.org/licenses/by/4.0/
- Bundled file: `app/src/main/assets/seed/awqat_seed.json`

Attribution (as required by OpenDua):

> OpenDua dataset v0.0.5 (https://opendua.org), by Ihsan Labs at the Human
> Development Fund. Based on Hisn al-Muslim by Sa'id ibn Ali ibn Wahf
> al-Qahtani. OpenDua editorial text and dataset structure are licensed
> CC BY 4.0. OpenDua makes no ownership claim over the underlying religious
> texts.

Changes made: entries are mapped to the app's timeline windows and
situational categories; the morning-and-evening chapter is split into the
Fajr and Asr windows using OpenDua's own morning/evening variants (items
recited at both times appear in both windows); 11 entries are flagged for
Essential mode; recordings are paired only where a recitation step has as
many recordings as duas. Arabic, transliteration and translation are
unchanged from the dataset. Gradings and virtue notes are not supplied by
the dataset and remain empty.

## OpenDua recitation audio — bundled (CC BY 4.0 / OpenDua Audio Licence)

- Audio release: **v0.0.3** (2026-11-21) · https://opendua.org/licence/audio
- Licence: **CC BY 4.0** — https://creativecommons.org/licenses/by/4.0/
- Credit: **Recitation by Muhammad Jumah for OpenDua.**
- Bundled files: `app/src/main/assets/audio/hisn/v0.0.3/` (228 MP3s
  referenced by bundled entries + OpenDua's release README, unmodified).

## Cross-check references (not bundled in the app)

- **Morning and Evening Adhkar DB (Seen-Arabic)** — used only to
  cross-check by the developer tooling; not shipped in the APK.
  - https://github.com/Seen-Arabic/Morning-And-Evening-Adhkar-DB
  - Version checked: `main @ 39d422f` (2026-11-19), 2026-12-23

  ```
  MIT License

  Copyright (c) 2024 Seen Arabic

  Permission is hereby granted, free of charge, to any person obtaining a copy
  of this software and associated documentation files (the "Software"), to deal
  in the Software without restriction, including without limitation the rights
  to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
  copies of the Software, and to permit persons to whom the Software is
  furnished to do so, subject to the following conditions:

  The above copyright notice and this permission notice shall be included in all
  copies or substantial portions of the Software.

  THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
  IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
  FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
  AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
  LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
  OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE
  SOFTWARE.
  ```

- **hadith-api (fawazahmed0)** — reference tooling for hadith citations only;
  not contacted for dataset v0.0.5 because the OpenDua catalogue ships no
  structured references.
  - https://github.com/fawazahmed0/hadith-api — Unlicense (public domain)

- **SunnahSource** (https://sunnahsource.org) and **UmmahAPI**
  (https://ummahapi.com) — comparison only; reuse terms unconfirmed. No
  data from them is bundled or cached.

## Fonts (SIL Open Font License 1.1)

Bundled in `app/src/main/res/font/`; licence texts are in `licenses/`.

- **Instrument Serif** (regular, italic) ? Rodrigo Fuenzalida & Jordan Egstad
  (The Instrument Serif Project Authors). Display headings and big numbers.
- **Inter** 4.1 (regular, medium, semibold) ? Rasmus Andersson / The Inter
  Project Authors. Interface and body text.
- **Amiri** (regular, bold) ? Khaled Hosny / The Amiri Project Authors.
  Arabic duas and word-by-word text.

All three are licensed under the SIL Open Font License, Version 1.1 ?
https://openfontlicense.org/open-font-license-official-text/

## App code

The application source code in this repository is licensed under the MIT
License — see [`LICENSE`](LICENSE). Third-party content, audio and
cross-check references remain under their own licences as listed above.

## Review reports

Content review reports, the cross-check output and the review worksheet
workflow are in `docs/content-review/` and `tools/`.
