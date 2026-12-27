# BeatWeave — Bespoke Design Identity & Visual Contract

## 1. Brand Essence & Design Archetype
- **App Name:** BeatWeave (`com.northfield.beatweave`)
- **Archetype:** *Editorial Index-Card & Brass Typewriter Corkboard*
- **Mood:** Tactile mid-century novelist's desk — warm archival vellum corkboard, crisp ruled index cards, brass thumbtacks, typewriter-ribbon rust ink, and sage editorial margin notes.
- **Anti-Slop Guarantee:** Zero generic purple/blue Material starter cards, zero bottom-tab boilerplate, zero locked onboarding walls. Opens directly into the live **Spatial Pan/Zoom Canvas Studio** with an editable sample novel ready to pinch, zoom, reorder, and sprint.

## 2. Verified WCAG AA Color System (`>= 4.5:1` Contrast)

### Light Mode — Archival Vellum Corkboard
| Token | Hex | Contrast Role |
|---|---|---|
| `background` | `#FAF6EE` | Warm archival vellum canvas |
| `surface` / `surfaceContainerLow` | `#F4EDE0` | Ruled index card face |
| `surfaceContainer` | `#ECE3D2` | Studio dock & act swimlane header |
| `surfaceContainerHigh` | `#E4D9C5` | Raised modal sheet & inspector card |
| `primary` | `#9E3B24` | Typewriter Ribbon Rust (`6.68:1` on `#FAF6EE`) |
| `onPrimary` | `#FFFFFF` | Crisp ink on rust (`6.96:1`) |
| `primaryContainer` | `#FADBD3` | Warm coral highlight (`onPrimaryContainer`: `#4C1508`) |
| `secondary` | `#2F6B5E` | Archival Sage Green (`5.86:1` on `#FAF6EE`) |
| `onSecondary` | `#FFFFFF` | Crisp ink on sage (`6.10:1`) |
| `secondaryContainer` | `#CFE7E0` | Sage tint (`onSecondaryContainer`: `#0F372E`) |
| `tertiary` | `#7A5721` | Aged Brass Pin (`5.65:1` on `#FAF6EE`) |
| `onTertiary` | `#FFFFFF` | Crisp ink on brass (`6.54:1`) |
| `onBackground` / `onSurface` | `#1E1A16` | Typewriter Charcoal Ink (`15.8:1` on `#FAF6EE`) |
| `onSurfaceVariant` | `#574E45` | Graphite margin note (`7.2:1`) |
| `outline` / `outlineVariant` | `#83776A` / `#D4C9B8` | Index card rule lines |

### Dark Mode — Midnight Study Desk
| Token | Hex | Contrast Role |
|---|---|---|
| `background` | `#171512` | Midnight study desk slate |
| `surface` / `surfaceContainerLow` | `#1F1C18` | Dark charcoal index card |
| `surfaceContainer` | `#27231E` | Studio dock & lane backdrop |
| `surfaceContainerHigh` | `#312B25` | Raised sheet & inspector card |
| `primary` | `#F08F78` | Warm Terracotta Ink (`7.6:1` on `#171512`) |
| `onPrimary` | `#4E1508` | Deep rust text (`6.2:1`) |
| `primaryContainer` | `#7A2816` | Terracotta container (`onPrimaryContainer`: `#FFE0D8`) |
| `secondary` | `#7AC4B2` | Luminous Celadon (`9.2:1` on `#171512`) |
| `onSecondary` | `#0C332B` | Deep pine text (`7.4:1`) |
| `secondaryContainer` | `#1C4E43` | Celadon container (`onSecondaryContainer`: `#D2F3EA`) |
| `tertiary` | `#E2B96F` | Burnished Brass (`9.5:1` on `#171512`) |
| `onTertiary` | `#3A2706` | Deep bronze text (`8.2:1`) |
| `onBackground` / `onSurface` | `#F2ECE1` | Cream vellum ink (`15.2:1` on `#171512`) |
| `onSurfaceVariant` | `#C7BDB0` | Warm ash caption (`9.4:1`) |

- **Material You Dynamic Color:** Supported as an **opt-in toggle** in Settings (`useDynamicColor`, default `false`) so BeatWeave's editorial identity leads on first launch.

## 3. Typography & Numeric Precision
- **Display / Headline:** `Fraunces` (`res/font/fraunces_regular.ttf`) — expressive soft-serif editorial titles and Act headings.
- **Body / Prose:** `Literata` (`res/font/literata_regular.ttf`) — book-grade readability for scene synopses, beat descriptions, and character notes.
- **Tabular Metrics / Code:** `JetBrains Mono` (`res/font/jetbrains_mono_regular.ttf`) with `fontFeatureSettings = "tnum"` on ALL word counts, beat percentages (`10%`, `50%`, `75%`), sprint countdowns, WPM readouts, and pricing.
- **Font Scaling:** Tested up to `150%` (`fontScale = 1.5f`) — all chips, buttons, and dock items wrap or scroll cleanly without clipping.

## 4. Navigation Paradigm — Spatial Pan/Zoom Canvas Studio
- **Floating Studio Command Dock** switching smoothly across 4 focused studio lenses while preserving active novel context:
  1. **Corkboard (`corkboard`)** — Infinite 2D Compose `Canvas` corkboard with pinch-to-zoom, pan, zoom-semantic LOD cards (macro Act swimlanes -> detailed ruled index cards), accessible linear reorder mode, and instant Beat Card editor.
  2. **Character Web (`character_web`)** — Infinite 2D Compose `Canvas` spring-directed Character Relationship Web with draggable character nodes and color-coded directed arc edges (`ALLY`, `RIVAL`, `SECRET`, `MENTOR`).
  3. **Word Sprint (`word_sprint`)** — Typewriter 15/30/45m Word-Sprint timer, live word log, daily velocity streak tracker, and instant Markdown / Fountain / CSV / PDF / JSON export sheet.
  4. **Studio Vault (`studio_vault`)** — Gemini 2.5 Flash Beat-Gap & Continuity Auditor (with photo-to-card OCR via Android Photo Picker), multi-book Project Vault, optional Google Sign-In + Named Firestore sync, Settings, and Google Play Billing v8 Pro upgrade.

## 5. Signature Custom Compose `Canvas` & Motion
- **Infinite 2D Corkboard & Character Web Canvas:** Custom Compose `Canvas` rendering subtle corkboard grid dots, act-lane boundary rulers, Bezier tension threads with directional arrowheads, zoom-semantic level-of-detail (LOD) transitions, and tactile `HapticFeedbackType.LongPress` / `TextHandleMove` feedback when snapping or reordering beats.

## 6. Native Android Superpower
- **Jetpack Glance Home Screen Widget (`BeatWeaveSprintWidget`):** Shows the active novel title, next uncompleted beat & target percentage, daily streak badge, and a single-tap CTA launching a 15-minute sprint straight into the active scene card.
- **App Shortcuts (`res/xml/shortcuts.xml`):**
  - *Start 15m Sprint* -> opens Word Sprint pre-loaded with the active beat card.
  - *New Beat Card* -> opens Corkboard with the Beat Card composer ready.
