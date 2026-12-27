# CantorPitch: Laboratorio d'Altezza Vocale & Conservatorio

**Contour d'altezza vocale in tempo reale, telemetria vibrato & studio estensione.**

CantorPitch (`com.northfield.cantorpitch`) è un monitor di altezza vocale offline-first e uno studio d'intonazione per conservatorio realizzato con Kotlin nativo, Jetpack Compose e Material 3. Progettato attorno a un'estetica **Velvet Stage & Brass Tuner Conservatory**, unisce un nastro continuo di contorno in cent piano-roll a scorrimento a 60 FPS con telemetria vibrato di Hilbert (`4,5–7,5 Hz`), un corridoio di tolleranza dell'orecchio umano regolabile (`±10` a `±25` cent), un drone pitch di riferimento a bassa latenza e un mappatore interattivo di estensione Fach & Passaggio `C1–B7`.

## Caratteristiche Principali
- **Tracker d'altezza YIN/pYIN con soppressione dei salti d'ottava:** La verifica dello spettro del prodotto armonico impedisce errori d'ottava sui toni di petto e testa "belted".
- **Nastro di contorno in cent & vibrato levigato con Savitzky-Golay:** Telemetria live di velocità vibrato (`Hz`), ampiezza (`±cent`) e regolarità senza fastidiose oscillazioni del misuratore grezzo.
- **Drone di riferimento a bassa latenza & Widget Glance per serie di pratica:** Drone armonico organo/ottoni integrato (`432 / 440 / 442 Hz`, temperamenti Equabile, Puro o Pitagorico), scorciatoie app Android e widget Glance ridimensionabile per la schermata iniziale.
- **Mappatore di Tessitura & Fach (`C1–B7`):** Calibra note basse/alte, tessitura di comfort, classificazione Fach vocale e ponti di passaggio primo/secondo.
- **Strumenti Conservatorio Pro (Play Billing v8):** Diagnostica di riscaldamento vocale Firebase AI Logic (`gemini-2.5-flash`) di 5 minuti, sincronizzazione Cloud Firestore multi-dispositivo e dossier PDF per audizioni brandizzati.

## Privacy Prima di Tutto
Il tracciamento principale dell'altezza, la sintesi del drone, la mappatura dell'estensione e il vault di pratica locale funzionano al **100% offline** senza pubblicità e senza accessi forzati. L'audio grezzo del microfono viene elaborato rigorosamente nella memoria volatile del dispositivo e non viene mai caricato.

## Build
```bash
./gradlew assembleDebug
```
