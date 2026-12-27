# Privacy Policy — BeatWeave

**Effective Date:** December 27, 2026  
**Developer:** Northfield Software LTD (`maanindersinghsidhu@gmail.com`)  
**Application:** BeatWeave (`com.northfield.beatweave`)  
**Support Contact:** `89 Queens Head Road, Birmingham, UK` · `+447821354276`

## 1. Offline-First Architecture & Zero Forced Accounts
BeatWeave is engineered to operate **100% offline** by default. Your novels, Blake Snyder beat cards, character relationship graphs, word-sprint timers, and writing streaks are stored locally on your device in an on-device Room SQLite database and Jetpack DataStore preferences. BeatWeave requires **no mandatory account creation** and displays **zero third-party advertising**.

## 2. Permissions Policy
BeatWeave requests **zero sensitive runtime permissions** (no location, microphone, contacts, or persistent storage permissions). When you choose to scan a physical index card or import/export a manuscript file, BeatWeave uses Android's zero-permission system Photo Picker (`PickVisualMedia`) and Storage Access Framework (`OpenDocument` / `FileProvider`) so only the exact file or image you explicitly select is accessed.

## 3. Optional Google Sign-In & Cloud Sync (Pro)
If you optionally sign in with Google in **Studio Vault**, BeatWeave uses Google Credential Manager and Firebase Authentication (Identity Platform tenant `beat-weave-kc2dx`) to authenticate your account and sync your story records (`novels`, `beat_cards`, `character_nodes`, `character_edges`, `word_sprints`, preferences, and AI audit summaries) to a tenant-isolated Cloud Firestore database (`beat-weave`) under your private user path `/users/{uid}/`. You may sign out or continue offline at any time.

## 4. Optional Gemini 2.5 Flash Continuity Auditor (Pro)
When you explicitly invoke **Run Beat-Gap Audit** or **Scan Index Card**, BeatWeave sends your current beat-sheet JSON or selected index-card image to Google's Firebase AI Logic (`gemini-2.5-flash`) solely to return continuity diagnostics or transcribe your card. When offline or unconfigured, BeatWeave runs deterministic local structural diagnostics on-device without transmitting data.

## 5. Google Play Billing
Optional subscriptions (`beatweave_pro_monthly`, `beatweave_pro_yearly`) and lifetime unlocks (`beatweave_pro_lifetime`) are processed exclusively by Google Play Billing. Northfield Software LTD never receives or stores your payment card details.

## 6. Data Retention & Deletion
Local story data remains on your device until you delete a project or uninstall the app. To request deletion of optional cloud-synced Firestore records, contact `maanindersinghsidhu@gmail.com`.
