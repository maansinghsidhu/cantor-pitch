# CantorPitch: Studio Lab Pitch Vokal (Indonesian)

**Kontur pitch-cent nyanyian real-time, telemetri getar & studio rentang fach.**

CantorPitch (`com.northfield.cantorpitch`) adalah monitor pitch vokal offline-first dan studio intonasi konservatorium yang dibangun dengan Kotlin asli, Jetpack Compose, dan Material 3. Dirancang dengan estetika **Velvet Stage & Brass Tuner Conservatory**, aplikasi ini memadukan pita kontur cent piano-roll gulir 60 FPS berkelanjutan dengan telemetri getar Hilbert (`4.5–7.5 Hz`), koridor toleransi telinga manusia yang dapat disesuaikan (`±10` hingga `±25` sen), drone pitch referensi latensi rendah, dan pemeta rentang Fach & Passaggio `C1–B7` yang interaktif.

## Fitur Utama
- **Pelacak Pitch YIN/pYIN dengan Penekanan Lompat Oktaf:** Verifikasi spektrum produk harmonik mencegah gangguan oktaf pada nada dada, campuran, dan kepala yang bertenaga.
- **Kontur Cent & Amplop Getar Halus Savitzky-Golay:** Laju getar langsung (`Hz`), cakupan (`±sen`), dan telemetri keteraturan tanpa jitter meter mentah yang berkedut.
- **Drone Referensi Latensi Rendah & Widget Glance Streak Latihan:** Drone organ/kuningan harmonik bawaan (`432 / 440 / 442 Hz`, temperamen Equal / Just / Pythagorean), Pintasan Aplikasi Android, dan widget beranda Glance yang dapat diubah ukurannya.
- **Pemeta Tessitura & Fach (`C1–B7`):** Mengkalibrasi nota terendah/tertinggi, tessitura nyaman, klasifikasi Fach suara, dan jembatan passaggio primo/secondo.
- **Alat Konservatorium Pro (Play Billing v8):** Diagnostik pemanasan vokal 5 menit Firebase AI Logic (`gemini-2.5-flash`), sinkronisasi Cloud Firestore multi-perangkat, dan dosier audisi PDF bermerek.

## Utamakan Privasi
Pelacakan pitch inti, sintesis drone, pemetaan rentang, dan vault latihan lokal bekerja **100% offline** dengan nol iklan dan nol pendaftaran wajib. Audio mikrofon mentah diproses secara ketat di dalam memori pada perangkat Anda dan tidak pernah diunggah.

## Build
```bash
./gradlew assembleDebug
```
