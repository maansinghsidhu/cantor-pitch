# CantorPitch : Laboratoire de Hauteur Vocale

**Contour de centimes de hauteur en temps réel, télémétrie de vibrato et studio de registre Fach.**

CantorPitch (`com.northfield.cantorpitch`) est un moniteur de hauteur vocale et un studio de justesse local-first conçu en Kotlin natif, Jetpack Compose et Material 3. Bâti autour d'une esthétique de **Scène Velvet & Accordeur en Laiton**, il associe un ruban de contour de hauteur en rouleau de piano à 60 FPS avec télémétrie de vibrato Hilbert (`4.5–7.5 Hz`), un couloir de tolérance ajustable (`±10` à `±25` cents), un bourdon de référence à faible latence et un mappeur interactif de tessiture et de passaggio `C1–B7`.

## Fonctionnalités Clés
- **Traqueur YIN/pYIN avec Suppression des Sauts d'Octave :** La vérification par spectre de produits harmoniques évite les sauts d'octave sur les notes de poitrine et de tête.
- **Contour Lissé par Savitzky-Golay & Enveloppe de Vibrato :** Fréquence de vibrato (`Hz`), étendue (`±cents`) et régularité sans sauts instables.
- **Bourdon de Référence & Widget de Série :** Bourdons d'orgue/cuivres intégrés (`432 / 440 / 442 Hz`, tempéraments Égal / Juste / Pythagoricien), raccourcis Android et widget Glance.
- **Mappeur de Tessiture & Fach (`C1–B7`):** Calibre notes extrêmes, tessiture de confort, classification du Fach vocal et ponts de passaggio.
- **Outils Pro (Play Billing v8) :** Diagnostics d'échauffement de 5 minutes par Firebase AI Logic (`gemini-2.5-flash`), synchronisation Cloud Firestore multi-appareil et dossiers PDF d'audition.

## Confidentialité Avant Tout
Le suivi de hauteur, la synthèse de bourdons, la cartographie et le coffre de pratique local fonctionnent **100% hors ligne** sans publicité ni connexion obligatoire. L'audio brut du micro est traité strictement en mémoire et n'est jamais transféré.

## Compilation
```bash
./gradlew assembleDebug
```
