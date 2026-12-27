# CantorPitch: Laboratorio de Afinación Vocal

**Contorno de centavos de afinación en tiempo real, telemetría de vibrato y estudio de rango Fach.**

CantorPitch (`com.northfield.cantorpitch`) es un monitor de afinación vocal y estudio de entonación local-first construido con Kotlin nativo, Jetpack Compose y Material 3. Diseñado con una estética de **Escenario Velvet y Afinador de Bronce**, combina una cinta de contorno de afinación en rollo de piano desplazable a 60 FPS con telemetría de vibrato Hilbert (`4.5–7.5 Hz`), un corredor de tolerancia del oído humano ajustable (`±10` a `±25` centavos), un zumbido de referencia de baja latencia y un mapeador interactivo de rango y passaggio `C1–B7`.

## Características Principales
- **Rastreador YIN/pYIN con Supresión de Saltos de Octava:** La verificación de espectro de producto armónico previene errores de octava en tonos de pecho y cabeza.
- **Contorno de Centavos Suavizado por Savitzky-Golay y Envolvente de Vibrato:** Frecuencia de vibrato en vivo (`Hz`), amplitud (`±centavos`) y telemetría de regularidad sin fluctuaciones inestables.
- **Zumbido de Referencia de Baja Latencia y Widget de Racha:** Zumbido armónico integrado (`432 / 440 / 442 Hz`, temperamentos Igual / Justo / Pitagórico), accesos directos de Android y widget de pantalla de inicio Glance.
- **Mapeador de Tesitura y Fach (`C1–B7`):** Calibra notas graves/agudas, tesitura cómoda, clasificación de Fach vocal y puentes de passaggio primo/secondo.
- **Herramientas de Conservatorio Pro (Play Billing v8):** Diagnósticos de calentamiento vocal de 5 minutos con Firebase AI Logic (`gemini-2.5-flash`), sincronización Cloud Firestore multisdispositivo y dossiers PDF de audición.

## Privacidad Primero
El seguimiento de afinación, la síntesis de zumbidos, el mapeo de rangos y la bóveda de práctica local funcionan **100% offline** sin anuncios ni inicios de sesión obligatorios. El audio del micrófono se procesa estrictamente en la memoria del dispositivo y nunca se sube.

## Compilación
```bash
./gradlew assembleDebug
```
