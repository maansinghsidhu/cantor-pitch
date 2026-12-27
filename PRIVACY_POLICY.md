# Privacy Policy — CantorPitch

**Effective Date:** December 27, 2026  
**Developer:** Northfield Software LTD (Maani Singh)  
**Registered Address:** 89 Queens Head Road, Birmingham, UK  
**Contact:** maanindersinghsidhu@gmail.com  

## 1. Local-First Audio Processing
CantorPitch uses Android's `RECORD_AUDIO` permission solely when you enable **Live Mic** mode inside the Pitch Lab. Audio buffers are processed strictly in volatile memory on your device for YIN pitch and vibrato computation. **Raw microphone audio is never recorded to cloud storage, sold, or transmitted to third parties.**

## 2. Local Data Storage
Saved practice takes, vocal range profiles, and tuning preferences are stored locally on your device using Room and Jetpack DataStore. You may export or delete takes at any time.

## 3. Optional Cloud Sync & AI Vocal Coach (Pro)
- **Google Sign-In & Cloud Firestore:** Strictly optional. When you choose to sign in via Google Credential Manager, your profile, practice takes, and studio preferences are synced to your owner-scoped account inside our multi-tenant Firebase Authentication and named Cloud Firestore vault (`cantor-pitch`).
- **Firebase AI Logic (`gemini-2.5-flash`):** When you request an AI warmup diagnostic, only structured numeric telemetry summaries (note names, cent stability percentages, vibrato rate/extent, and classified Fach) are sent to generate your 5-minute drill. No raw audio is transmitted.
- **Google Play Billing:** Subscriptions and lifetime purchases are processed directly by Google Play. Northfield Software LTD does not collect or store payment card numbers.

## 4. Data Deletion & Contact
You can sign out, delete local takes inside the app, or request deletion of optional cloud-synced records by contacting `maanindersinghsidhu@gmail.com`.
