# CantorPitch: Vocal Pitch Lab

**Real-time singing pitch-cent contour, vibrato telemetry & fach range studio.**

CantorPitch (`com.northfield.cantorpitch`) is an offline-first vocal pitch monitor and conservatory intonation studio built with native Kotlin, Jetpack Compose, and Material 3. Designed around a **Velvet Stage & Brass Tuner Conservatory** aesthetic, it pairs a continuous 60 FPS scrolling piano-roll cent-contour ribbon with Hilbert vibrato telemetry (`4.5–7.5 Hz`), an adjustable human-ear tolerance corridor (`±10` to `±25` cents), a low-latency reference pitch drone, and an interactive `C1–B7` Fach & Passaggio range mapper.

## Key Features
- **YIN/pYIN Pitch Tracker with Octave-Jump Suppression:** Harmonic-product-spectrum verification prevents octave glitches on belted chest and head tones.
- **Savitzky-Golay Smoothed Cent Contour & Vibrato Envelope:** Live vibrato rate (`Hz`), extent (`±cents`), and regularity telemetry without twitchy raw meter jitter.
- **Low-Latency Reference Drone & Practice Streak Glance Widget:** Built-in harmonic organ/brass drone (`432 / 440 / 442 Hz`, Equal / Just / Pythagorean temperaments), Android App Shortcuts, and resizable Glance home widget.
- **Tessitura & Fach Mapper (`C1–B7`):** Calibrates lowest/highest notes, comfort tessitura, voice Fach classification, and primo/secondo passaggio bridges.
- **Pro Conservatory Tools (Play Billing v8):** Firebase AI Logic (`gemini-2.5-flash`) 5-minute vocal warmup diagnostics, multi-device Cloud Firestore sync, and branded PDF audition dossiers.

## Privacy First
Core pitch tracking, drone synthesis, range mapping, and local practice vault work **100% offline** with zero ads and zero forced sign-in. Raw microphone audio is processed strictly in-memory on device and is never uploaded.

## Build
```bash
./gradlew assembleDebug
```
