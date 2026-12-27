# Kebijakan Privasi — CantorPitch (Indonesian)

**Tanggal Efektif:** 27 Desember 2026  
**Pengembang:** Northfield Software LTD (Maani Singh)  
**Alamat Terdaftar:** 89 Queens Head Road, Birmingham, UK  
**Kontak:** maanindersinghsidhu@gmail.com  

## 1. Pemrosesan Audio Lokal-Pertama
CantorPitch menggunakan izin `RECORD_AUDIO` Android semata-mata saat Anda mengaktifkan mode **Live Mic** di dalam Lab Pitch. Buffer audio diproses secara ketat dalam memori volatil pada perangkat Anda untuk komputasi pitch YIN dan getar. **Audio mikrofon mentah tidak pernah direkam ke penyimpanan cloud, dijual, atau dikirimkan ke pihak ketiga.**

## 2. Penyimpanan Data Lokal
Sesi latihan yang disimpan, profil rentang vokal, dan preferensi penyetelan disimpan secara lokal di perangkat Anda menggunakan Room dan Jetpack DataStore. Anda dapat mengekspor atau menghapus sesi kapan saja.

## 3. Sinkronisasi Cloud Opsional & Pelatih Vokal AI (Pro)
- **Masuk Google & Cloud Firestore:** Sangat opsional. Ketika Anda memilih untuk masuk melalui Google Credential Manager, profil, sesi latihan, dan preferensi studio Anda disinkronkan ke akun cakupan pemilik Anda di dalam vault Firebase Authentication dan Cloud Firestore bernama (`cantor-pitch`).
- **Firebase AI Logic (`gemini-2.5-flash`):** Ketika Anda meminta diagnostik pemanasan AI, hanya ringkasan telemetri numerik terstruktur (nama nota, persentase stabilitas sen, laju/cakupan getar, dan Fach terklasifikasi) yang dikirim untuk menghasilkan latihan 5 menit Anda. Tidak ada audio mentah yang dikirimkan.
- **Google Play Billing:** Langganan dan pembelian seumur hidup diproses secara langsung oleh Google Play. Northfield Software LTD tidak mengumpulkan atau menyimpan nomor kartu pembayaran.

## 4. Penghapusan Data & Kontak
Anda dapat keluar, menghapus sesi lokal di dalam aplikasi, atau meminta penghapusan catatan yang disinkronkan cloud opsional dengan menghubungi `maanindersinghsidhu@gmail.com`.
