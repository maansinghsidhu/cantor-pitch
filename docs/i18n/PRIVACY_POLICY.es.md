# Política de Privacidad — CantorPitch

**Fecha de Vigencia:** 27 de diciembre de 2026  
**Desarrollador:** Northfield Software LTD (Maani Singh)  
**Dirección Registrada:** 89 Queens Head Road, Birmingham, UK  
**Contacto:** maanindersinghsidhu@gmail.com  

## 1. Procesamiento de Audio Local-First
CantorPitch utiliza el permiso `RECORD_AUDIO` de Android únicamente cuando activas el modo **Micrófono en Vivo** dentro del Laboratorio. Los búferes de audio se procesan estrictamente en la memoria volátil de tu dispositivo para el cálculo de afinación YIN y vibrato. **El audio de micrófono sin procesar nunca se graba en la nube, se vende ni se transmite a terceros.**

## 2. Almacenamiento de Datos Local
Las tomas de práctica guardadas, perfiles de rango vocal y preferencias de afinación se almacenan localmente en tu dispositivo mediante Room y Jetpack DataStore. Puedes exportar o eliminar tomas en cualquier momento.

## 3. Sincronización en la Nube Opcional y Entrenador Vocal IA (Pro)
- **Google Sign-In y Cloud Firestore:** Estrictamente opcional. Cuando inicias sesión mediante Google Credential Manager, tu perfil, tomas de práctica y preferencias se sincronizan en tu cuenta bajo nuestra bóveda multi-tenant segura en Firebase Authentication y Cloud Firestore (`cantor-pitch`).
- **Firebase AI Logic (`gemini-2.5-flash`):** Cuando solicitas un diagnóstico de calentamiento con IA, solo se envían resúmenes numéricos estructurados (nombres de notas, porcentajes de estabilidad en centavos, frecuencia/amplitud de vibrato y Fach clasificado) para generar tu ejercicio de 5 minutos. No se transmite audio sin procesar.
- **Facturación de Google Play:** Las suscripciones y compras vitalicias son procesadas directamente por Google Play. Northfield Software LTD no recopila ni almacena números de tarjetas de pago.

## 4. Eliminación de Datos y Contacto
Puedes cerrar sesión, eliminar tomas locales dentro de la aplicación o solicitar la eliminación de los registros sincronizados en la nube contactando a `maanindersinghsidhu@gmail.com`.
