# Informativa sulla Privacy — CantorPitch

**Data di entrata in vigore:** 27 dicembre 2026  
**Sviluppatore:** Northfield Software LTD (Maani Singh)  
**Indirizzo registrato:** 89 Queens Head Road, Birmingham, UK  
**Contatto:** maanindersinghsidhu@gmail.com  

## 1. Elaborazione Audio Locale-First
CantorPitch utilizza l'autorizzazione `RECORD_AUDIO` di Android esclusivamente quando si attiva la modalità **Microfono Live** all'interno del Laboratorio d'altezza. I buffer audio vengono elaborati rigorosamente nella memoria volatile del dispositivo per il calcolo dell'altezza YIN e del vibrato. **L'audio grezzo del microfono non viene mai registrato su cloud, venduto o trasmesso a terze parti.**

## 2. Archiviazione Dati Locali
I take di pratica salvati, i profili di estensione vocale e le preferenze di accordatura sono memorizzati localmente sul dispositivo tramite Room e Jetpack DataStore. È possibile esportare o eliminare i take in qualsiasi momento.

## 3. Sincronizzazione Cloud Opzionale & Coach Vocale IA (Pro)
- **Google Sign-In & Cloud Firestore:** Facoltativo. Quando si sceglie di accedere tramite Google Credential Manager, il profilo, i take di pratica e le preferenze dello studio vengono sincronizzati sul proprio account all'interno del nostro vault multi-tenant Firebase Authentication e Cloud Firestore denominato (`cantor-pitch`).
- **Firebase AI Logic (`gemini-2.5-flash`):** Quando si richiede una diagnostica di riscaldamento IA, vengono inviati solo riepiloghi di telemetria numerica strutturata (nomi delle note, percentuali di stabilità in cent, velocità/ampiezza del vibrato e Fach classificato) per generare l'esercizio di 5 minuti. Nessun audio grezzo viene trasmesso.
- **Google Play Billing:** Abbonamenti e acquisti a vita sono gestiti direttamente da Google Play. Northfield Software LTD non raccoglie né memorizza numeri di carte di pagamento.

## 4. Cancellazione dei Dati & Contatto
È possibile uscire dall'account, eliminare i take locali all'interno dell'app o richiedere la cancellazione dei record opzionali sincronizzati sul cloud contattando `maanindersinghsidhu@gmail.com`.
