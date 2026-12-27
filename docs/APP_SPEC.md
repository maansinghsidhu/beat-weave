# BeatWeave (`beat-weave`) — Bespoke Commercial Google Play Specification

- **Global Portfolio Number:** App #29 of 150 (Wave 1 · Position #29/30)
- **Package ID:** `com.northfield.beatweave`
- **Google Play Title (`<= 30` chars):** `BeatWeave: Novel Beat Sheet`
- **Cluster & Pillar:** `C5` — Filmmaking, Writing, Miniature Painting, Tabletop & Visual Art Studios (Pillar C — High-Habit Prosumer, Study, Mastery & Creator Workbenches)
- **Research Rubric Score:** **91/100**
- **Firebase Blaze Project:** `fleet-02-maani`
- **Identity Platform Auth Tenant ID (`FIREBASE_TENANT_ID`):** `beat-weave-kc2dx`
- **Named Cloud Firestore Database ID (`FIRESTORE_DATABASE_ID`):** `beat-weave`
- **Privacy Policy URL:** `https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#beat-weave`

---

## 1. Market Research & Competitor Gap Evidence
- **Value Proposition:** Tactile Save-the-Cat corkboard, character web & word-sprint studio for offline novelists and screenwriters.
- **Competitor Gap Verified:** Scrivener has no native Android app (forcing brittle Dropbox workarounds), while Dabble Writer, Campfire, and Novelcrafter lock basic beat-sheet outlining and relationship boards behind $10-$20/mo subscriptions or separate API token fees; Novelist is free but uses dated list-first UX without a spatial Save-the-Cat corkboard or character relationship graph.
- **Primary ASO Keyword:** `beat sheet novel outline app`
- **Secondary ASO Keywords:** `save the cat outline android`, `character relationship web app`, `offline novel planner writing sprint`

## 2. Strictly Bespoke UX & Visual Identity (ZERO Starter Templates Allowed)
- **UX Navigation Paradigm (Build Ground-Up):** **Spatial Pan/Zoom Canvas Studio**
- **Design Archetype:** Editorial Index-Card & Brass Typewriter Corkboard
- **Verified Light/Dark Brand Palette (`>= 4.5:1` WCAG Contrast):**
  - Light Surface: `#FAF6EE` · Dark Surface: `#171512`
  - Primary Accent: `#9E3B24` · Secondary Accent: `#2F6B5E`
- **Typography Pairing:** Fraunces (Display Serif) + Literata (Body) + JetBrains Mono (Beat % & Word Counts) (use `fontFeatureSettings = "tnum"` on all numeric metrics/calculators).
- **Signature Custom Compose `Canvas` / Interactive Control:** Infinite 2D Compose Canvas corkboard & spring-directed character web with zoom-semantic LOD cards (macro act swimlanes zooming into detailed scene index cards)
- **Native Android Superpower:** Glance Home Screen Word-Sprint & Next-Beat Widget plus App Shortcuts to launch a 15-minute sprint directly into the active scene card
- **Permissions Policy:** None (zero sensitive runtime permissions; use zero-permission Android Photo Picker where image import is needed)

## 3. Core Pure-Kotlin Domain Engine
Offline Room graph + Beat-Sheet pacing engine computing Blake Snyder 15-beat & 3-act target word-count percentages (e.g., Catalyst at 10%, Midpoint at 50%, All Is Lost at 75%), directed character-arc edge graph (ally/rival/secret/mentor), and daily WPM/word-sprint velocity streaks.

## 4. Two-Tier Commercial Value & Monetization (Google Play Billing Library v8)

### Generous Free Tier (100% Offline-Capable, Zero Forced Login, Zero Ads)
- 100% offline 15-beat Save-the-Cat & 3-act spatial corkboard for 1 active novel or screenplay with zero login wall
- Interactive pinch-pan Character Relationship Web with color-coded arc edges
- Built-in 15/30/45-minute Word-Sprint timer with daily word-count streak log
- Instant Markdown, Fountain screenplay, and CSV beat-sheet export via Android Share sheet

### High-Converting Paid Pro Tier (`com.android.billingclient:billing-ktx:8.0.0`)
- **Play Billing Product IDs & Pricing:**
  - Monthly Subscription (`beatweave_pro_monthly`): `$3.99/mo`
  - Annual Subscription (`beatweave_pro_yearly`): `$24.99/yr` *(highlighted best-value plan)*
  - Lifetime One-Time Unlock (`beatweave_pro_lifetime`): `$49.99`
- **Pro Features:**
- Gemini 2.5 Flash Beat-Gap & Continuity Auditor (plus photo-to-card index-card OCR import)
- Unlimited multi-book series & screenplay projects with Google Sign-In Firestore cloud sync
- Branded client/agent-ready PDF treatment, pitch bible, and Scrivener-compatible OPML/Fountain ZIP export
- Pacing Act-Curve analytics, custom beat-template builder (Hero's Journey, Romancing the Beat), and version snapshots
- **Firebase AI Logic (`com.google.firebase:firebase-ai` -> `gemini-2.5-flash`):**
  Multimodal Gemini 2.5 Flash Beat-Gap & Continuity Auditor: analyzes exported beat-sheet JSON or photographed handwritten index cards to flag pacing drift, dropped character subplots, and missing Act II midpoint stakes in structured JSON.
  *(Must support deterministic offline/CI preview fallback when `google-services.json` is absent in untrusted PR CI or device is offline, and live `Firebase.ai.generativeModel("gemini-2.5-flash")` when `google-services.json` is present!)*
- **Multi-Device Cloud Sync (Identity Platform Tenant + Named Firestore DB):**
  - Tenant-scoped `FirebaseAuth`: `FirebaseAuth.getInstance().apply { tenantId = BuildConfig.FIREBASE_TENANT_ID }` + Google Credential Manager sign-in (strictly optional in Settings/Sync — never block cold start!).
  - Named `FirebaseFirestore`: `FirebaseFirestore.getInstance(FirebaseApp.getInstance(), BuildConfig.FIRESTORE_DATABASE_ID)` syncing owner-scoped collections (`novels`, `beat_cards`, `character_nodes`, `character_edges`, `word_sprints`) under `/users/{uid}/records/<collection>/items/{docId}`, `/users/{uid}/backups/{docId}`, `/users/{uid}/preferences/{docId}`, and `/users/{uid}/ai_history/{docId}`.

## 5. Required Skills for This App's Dedicated Builder Chat
- `android-design-craft`
- `ui-ux-craft`
- `firebase-ai-logic-basics`
- `firebase-auth-basics`
- `firestore-rules-author`
- `android-qa-testing`
- `e2e-feature-qa`
- `android-release-aso`

## 6. Mandatory Maestro KVM E2E Flows
- `.maestro/01-beatweave-corkboard-reorder.yaml`
- `.maestro/02-beatweave-character-web-edge.yaml`
- `.maestro/03-beatweave-word-sprint-export.yaml`
