# CantorPitch (`cantor-pitch`) — Bespoke Commercial Google Play Specification

- **Global Portfolio Number:** App #47 of 150 (Wave 2 · Position #17/30)
- **Package ID:** `com.northfield.cantorpitch`
- **Google Play Title (`<= 30` chars):** `CantorPitch: Vocal Pitch Lab`
- **Cluster & Pillar:** `B4` — Audio DSP, Acoustic Physics, Timegrapher, Bioacoustics & Signal Labs (Pillar B — Multimodal AI Scanner, Vision, Audio & Document Studios)
- **Research Rubric Score:** **90/100**
- **Firebase Blaze Project:** `fleet-03-maani`
- **Identity Platform Auth Tenant ID (`FIREBASE_TENANT_ID`):** `cantor-pitch-eva37`
- **Named Cloud Firestore Database ID (`FIRESTORE_DATABASE_ID`):** `cantor-pitch`
- **Privacy Policy URL:** `https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#cantor-pitch`

---

## 1. Market Research & Competitor Gap Evidence
- **Value Proposition:** Real-time singing pitch-cent contour, vibrato telemetry & fach range studio
- **Competitor Gap Verified:** Vocal Pitch Monitor, Sing Sharp, and ChordIQ receive 1-star reviews for octave-jump harmonic glitches on belted chest/head tones, ad-heavy 3-minute recording caps, twitchy raw cent displays that train vocal tension, and expensive $15+/month academy subscriptions.
- **Primary ASO Keyword:** `vocal pitch monitor`
- **Secondary ASO Keywords:** `singing vibrato analyzer`, `vocal range finder`, `intonation trainer cents`

## 2. Strictly Bespoke UX & Visual Identity (ZERO Starter Templates Allowed)
- **UX Navigation Paradigm (Build Ground-Up):** **Horizontal Scrolling Piano-Roll & Vibrato Telemetry HUD**
- **Design Archetype:** Velvet Stage & Brass Tuner Conservatory
- **Verified Light/Dark Brand Palette (`>= 4.5:1` WCAG Contrast):**
  - Light Surface: `#FAF7F2` · Dark Surface: `#121016`
  - Primary Accent: `#C84B5A` · Secondary Accent: `#4B7BEC`
- **Typography Pairing:** Fraunces + JetBrains Mono (use `fontFeatureSettings = "tnum"` on all numeric metrics/calculators).
- **Signature Custom Compose `Canvas` / Interactive Control:** Continuous 60 FPS scrolling piano-roll cent-contour ribbon with live vibrato sinusoid rate (Hz) and extent (+/-cents) envelope overlay
- **Native Android Superpower:** Low-Latency Oboe Reference Drone Synthesizer, Practice Streak Glance Widget, and Quick-Warmup App Shortcuts
- **Permissions Policy:** `android.permission.RECORD_AUDIO`

## 3. Core Pure-Kotlin Domain Engine
Sub-15 ms YIN/pYIN probabilistic fundamental tracker with harmonic-product-spectrum octave-jump suppression, Savitzky-Golay smoothed cent-contour filter, Hilbert vibrato rate (4.5-7.5 Hz) and extent (+/-cents) extractor, and tessitura/fach vocal range mapper.

## 4. Two-Tier Commercial Value & Monetization (Google Play Billing Library v8)

### Generous Free Tier (100% Offline-Capable, Zero Forced Login, Zero Ads)
- 100% offline unlimited-duration real-time vocal pitch contour and vibrato rate/extent monitor with zero ads or login wall
- Adjustable human-ear tolerance band (+/-10 to +/-25 cents) to prevent tension-inducing micro-jitter feedback
- Interactive tessitura & fach vocal range mapper (C1-B7) with built-in low-latency reference pitch drone
- Basic CSV pitch-telemetry and plain-text vocal range summary export

### High-Converting Paid Pro Tier (`com.android.billingclient:billing-ktx:8.0.0`)
- **Play Billing Product IDs & Pricing:**
  - Monthly Subscription (`cantorpitch_pro_monthly`): `$4.99/mo`
  - Annual Subscription (`cantorpitch_pro_yearly`): `$29.99/yr` *(highlighted best-value plan)*
  - Lifetime One-Time Unlock (`cantorpitch_pro_lifetime`): `$54.99`
- **Pro Features:**
- Firebase AI Logic (gemini-2.5-flash) vocal phrase & vibrato stability coach generating personalized daily warmup drills
- Multi-device practice vault sync via Firebase Auth (Google Sign-In) and Named Cloud Firestore DB
- Branded PDF vocal progress & audition range dossier plus batch WAV/CSV phrase export
- Unlimited saved takes with longitudinal vibrato-regularity trends, custom scale temperaments, and song-key transposition presets
- **Firebase AI Logic (`com.google.firebase:firebase-ai` -> `gemini-2.5-flash`):**
  Structured vocal phrase diagnostics via Firebase AI Logic (gemini-2.5-flash): ingests exported cent-contour stability, passaggio transition, and vibrato rate/extent JSON to identify pitch-scooping or wobble and generate targeted 5-minute warmups.
  *(Must support deterministic offline/CI preview fallback when `google-services.json` is absent in untrusted PR CI or device is offline, and live `Firebase.ai.generativeModel("gemini-2.5-flash")` when `google-services.json` is present!)*
- **Multi-Device Cloud Sync (Identity Platform Tenant + Named Firestore DB):**
  - Tenant-scoped `FirebaseAuth`: `FirebaseAuth.getInstance().apply { tenantId = BuildConfig.FIREBASE_TENANT_ID }` + Google Credential Manager sign-in (strictly optional in Settings/Sync — never block cold start!).
  - Named `FirebaseFirestore`: `FirebaseFirestore.getInstance(FirebaseApp.getInstance(), BuildConfig.FIRESTORE_DATABASE_ID)` syncing owner-scoped collections (`vocal_profiles`, `practice_takes`, `repertoire_ranges`) under `/users/{uid}/records/<collection>/items/{docId}`, `/users/{uid}/backups/{docId}`, `/users/{uid}/preferences/{docId}`, and `/users/{uid}/ai_history/{docId}`.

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
- `.maestro/01-live-pitch-vibrato-hud.yaml`
- `.maestro/02-fach-range-calibration.yaml`
- `.maestro/03-tolerance-band-drone-test.yaml`
