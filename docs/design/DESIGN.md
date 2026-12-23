# Awqat design system

Calm, editorial, warm — a sunrise-to-night sky for a day of adhkar. This
file records the tokens and motifs so future screens stay on-system.

## Direction

- **Warm editorial "sunrise parchment"** with a deep warm night for dark mode.
- **Display serif** (Instrument Serif) for window names, page titles, big
  numbers and the wordmark; **Inter** for interface/body; **Amiri** Naskh for
  Arabic duas.
- **Motifs:** drawn sun / crescent / stars / horizon bands per timeline
  window; the gold `✦` ornament divider; the **sparkle constellation**
  (thin 4- and 8-point stars); arrow `→` links for secondary actions; one
  filled terracotta pill for the primary action per screen.

## Tokens

| Token | Light | Dark |
| --- | --- | --- |
| background | `#FDF7EC` paper | `#130C02` night ink |
| surface | `#FFFCF5` | `#1E1609` |
| surfaceVariant | `#EDDFC6` sand | `#2B2213` |
| primary | `#A85A2E` terracotta | `#E7A77D` |
| onPrimary | `#FFFFFF` | `#3A1C0A` |
| primaryContainer | `#F8DEC9` | `#5C3620` |
| secondary | `#7A6A4E` | `#D8C7A9` |
| secondaryContainer | `#F0E3CC` | `#473B29` |
| tertiary (gold) | `#9B7A00` | `#E9C65A` |
| onSurface | `#271F0D` ink | `#F6F1E7` cream |
| onSurfaceVariant | `#6D624D` | `#BBB09C` |
| outline | `#A8987F` | `#9C8E77` |
| outlineVariant | `#E7D9C2` | `#3E3320` |

Hero text: `HeroInk #2A1B10` on light skies, `HeroCream #FFF6E8` on dark
skies; accent gold `#F1D18A` on night backdrops. Light-theme terracotta is
deepened from the brand `#C97B4A` to `#A85A2E` so white button text and
small labels meet AA (~4.9:1 on paper).

Night windows (last third, Isha) keep their deep indigo sky in the light
theme too, so the hero reads as part of the day.

## Type scale (sp)

| Role | Font | Size / line | Use |
| --- | --- | --- | --- |
| displayLarge | Instrument Serif | 66 / 68 | rare hero |
| displaySmall | Instrument Serif | 44 / 48 | timeline window hero (47 used) |
| headlineMedium | Instrument Serif | 36 / 40 | page headings |
| headlineSmall | Instrument Serif | 30 / 34 | card overlines / many screens |
| titleLarge | Instrument Serif | 26 / 31 | top-bar / screen titles |
| titleMedium | Inter SemiBold | 16 / 22 | card titles, buttons |
| titleSmall | Inter SemiBold | 14 / 20 | dense labels |
| bodyLarge | Inter | 17 / 27 | translation, prose |
| bodyMedium | Inter | 15 / 23 | body |
| bodySmall | Inter | 13 / 19 | captions |
| labelLarge | Inter SemiBold | 14 / 20 | buttons, pill labels |
| labelMedium | Inter SemiBold | 12 / 16 (+1.8 tracking) | kickers, eyebrows |
| labelSmall | Inter Medium | 11 / 15 | meta lines |
| Arabic (NowCard) | Amiri | 36 / 68 (family mode 44 / 84) | duas |
| Arabic (rows) | Amiri | 24 / 44 | list rows |
| Transliteration | Instrument Serif Italic | 19 / 28 | NowCard |

Display-to-body contrast ≈ 2.5–4× on mobile; kickers are letterspaced small
caps, headlines are sentence case.

## Shape, spacing, elevation

- Shapes: xs 10 · sm 14 · md 20 · lg 26 · xl 32 dp. NowCard uses `extraLarge`
  (32) with a 1dp `outlineVariant` border; chips/buttons/links are pill
  (50%).
- Spacing rhythm: screen gutter 16–22dp; section gaps 20–36dp; card inner
  padding 18–22dp; list row spacing 10–12dp; touch targets ≥48dp.
- Elevation: flat by default (hairline borders carry separation); nav pill
  uses 6dp shadow; FAB is flat tonal.

## Components

- **SkyBackdrop**: 3-stop gradient per window + Canvas celestial (sun disc +
  halo, crescent, orbit ring, stars on night windows, horizon ovals).
- **NowCard**: eyebrow pills (category + variant), Amiri Arabic word-tappable
  (memorise masks → `••••`), transliteration, `✦` ornament divider, meaning,
  audio pill (play, speed chip 1× / 0.75× / 0.5×, repeat), count ring
  (`CircularProgressIndicator` inside 58dp, check on completion), pill
  "Next dua →".
- **Sparkles**: constellation of thin 4- and 8-point stars (`Sparkle.kt`) —
  empty states, Path heading, Tasbih backdrop, share card.
- **ArrowLink**: text + `→`, 48dp target — "Back to now", "Why say this?",
  "Change →", "Open →", "Calendar →".
- **EyebrowPill / Kicker / ScreenHeading / OrnamentDivider / BackHeader**:
  `ui/components/Editorial.kt`.
- **Pill chips**: timeline window chips (selected = terracotta fill with
  gold dot on the current window); path day stamps (44dp circles with ✓).
- **Navigation**: floating pill bottom bar (Timeline · Path · Search · Saved ·
  Settings) with tonal icon pill on the active tab; extended "Situations"
  FAB → rounded sheet with icons.
- **Tasbih**: night backdrop, 276dp Canvas ring with gold progress arc and
  214dp inner tap disc, serif 92sp counter, gold target pills.
- **Share card / widget / launcher icon**: night ink + parchment card +
  gold sparkles, Amiri, Instrument Serif "Awqat".

## References (credit)

- **UI inspiration:** Made Good Designs editorial hero screen — [Patchbay](https://madegooddesigns.com/inspiration/ui/hero-mobile-editorial-6da8240e4356) ("UI by Made Good Designs"); palette generator (warm, brand `#C97B4A`); Instrument Serif + Inter pairing.
- **Inspo MCP archive** (real shipped sites): `hypereffekt-com` (ochre/cream), `parachutehome-com` (sentence-case serif hero), `maggieappleton-com` (arrow links, typographic calm), `bandcamp-com` (starburst ornaments).
- **Frontpages MCP**: reviewed; small library, no direct visual borrow.

## Accessibility

- Light primary contrast ≈ 4.9:1 on paper; dark primary ≈ 7:1 on night ink.
- All icon-only controls carry content descriptions; arrow links expose the
  label text; navigate-by-touch targets ≥48dp (nav items 64dp tall, rows
  ample, pill chips padded).
- Respects system font scaling (`sp` throughout); NowCard scrolls inside its
  pager page.
