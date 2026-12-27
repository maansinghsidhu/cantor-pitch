# CantorPitch: Vokal Tonhöhen-Labor & Konservatorium

**Echtzeit-Gesangstonhöhen-Kontur, Vibrato-Telemetrie & Fach-Umfangs-Studio.**

CantorPitch (`com.northfield.cantorpitch`) ist ein offline-first Gesangstonhöhen-Monitor und Konservatoriums-Intonationsstudio, entwickelt in nativem Kotlin, Jetpack Compose und Material 3. Entworfen in einer Ästhetik des **Velvet Stage & Brass Tuner Conservatory**, paart es ein kontinuierliches scrollendes 60-FPS-Notenrollen-Cent-Konturband mit Hilbert-Vibrato-Telemetrie (`4,5–7,5 Hz`), einem einstellbaren Toleranzband für das menschliche Ohr (`±10` bis `±25` Cent), einem latenzarmen Referenzton-Drone und einem interaktiven `C1–B7`-Fach- & Passaggio-Umfangs-Mapper.

## Hauptmerkmale
- **YIN/pYIN-Tonhöhen-Tracker mit Oktavsprung-Unterdrückung:** Die Verifizierung des harmonischen Produktspektrums verhindert Oktavfehler bei Belted-Chest- und Head-Tönen.
- **Nach Savitzky-Golay geglättetes Cent-Kontur- & Vibrato-Band:** Live-Vibratorate (`Hz`), -ausdehnung (`±Cent`) und -regelmäßigkeitstelemetrie ohne zittriges Rohmessgerät.
- **Latenzarmer Referenz-Drone & Übungsserien-Glance-Widget:** Eingebauter harmonischer Orgel-/Bläser-Drone (`432 / 440 / 442 Hz`, gleichschwebende, reine oder pythagoreische Stimmung), Android-App-Verknüpfungen und größenveränderbares Glance-Startseiten-Widget.
- **Tessitur- & Fach-Mapper (`C1–B7`):** Kalibriert tiefste/höchste Töne, Komfort-Tessitur, Stimmfach-Klassifizierung und Primo-/Secondo-Passaggio-Brücken.
- **Pro-Konservatoriums-Tools (Play Billing v8):** Firebase AI Logic (`gemini-2.5-flash`) 5-minütige Gesangs-Aufwärmdiagnostik, geräteübergreifende Cloud Firestore-Synchronisierung und markeneigene PDF-Vortragsdossiers.

## Datenschutz an erster Stelle
Kern-Tonhöhenverfolgung, Drone-Synthese, Umfangs-Mapping und lokaler Übungstresor funktionieren **100 % offline** ohne Werbung und ohne erzwungene Anmeldung. Rohes Mikrofon-Audio wird streng im Arbeitsspeicher auf dem Gerät verarbeitet und niemals hochgeladen.

## Build
```bash
./gradlew assembleDebug
```
