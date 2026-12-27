# CantorPitch: Laboratório de Pitch Vocal

**Contorno de pitch em tempo real, telemetria de vibrato e estúdio de tessitura Fach.**

O CantorPitch (`com.northfield.cantorpitch`) é um monitor de pitch vocal e estúdio de entonação offline-first construído com Kotlin nativo, Jetpack Compose e Material 3. Projetado com estética de **Palco Velvet & Afinador de Latão**, combina uma fita contínua de rolagem de piano-roll a 60 FPS com telemetría de vibrato Hilbert (`4.5–7.5 Hz`), um corredor de tolerância ajustável (`±10` a `±25` centavos), zumbido de referência de baixa latencia e mapeador interativo de Fach e Passaggio `C1–B7`.

## Principais Recursos
- **Rastreador YIN/pYIN com Supressão de Saltos de Oitava:** Evita falhas de oitava em notas de peito e cabeça.
- **Contorno Suavizado por Savitzky-Golay e Envelope de Vibrato:** Taxa de vibrato (`Hz`), extensão (`±centavos`) e telemetria de regularidade sem oscilações instáveis.
- **Zumbido de Referencia e Widget de Sequência:** Zumbidos de órgão/metal (`432 / 440 / 442 Hz`, temperamentos Igual / Justo / Pitagórico), atalhos do Android e widget Glance.
- **Mapeador de Tessitura & Fach (`C1–B7`):** Calibra notas extremas, tessitura confortável, classificação de Fach e pontes de passaggio.
- **Ferramentas Pro (Play Billing v8):** Diagnósticos de aquecimento de 5 minutos com Firebase AI Logic (`gemini-2.5-flash`), sincronização Cloud Firestore e dossiers PDF.

## Privacidade em Primeiro Lugar
O rastreamento de pitch, zumbidos, mapeamento de alcance e cofre local funcionam **100% offline** sem anúncios ou cadastros obrigatórios. O áudio cru do microfone é processado estritamente na memória do dispositivo.

## Compilação
```bash
./gradlew assembleDebug
```
