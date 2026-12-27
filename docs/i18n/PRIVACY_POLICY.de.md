# Datenschutzrichtlinie — CantorPitch

**Gültigkeitsdatum:** 27. Dezember 2026  
**Entwickler:** Northfield Software LTD (Maani Singh)  
**Registrierte Adresse:** 89 Queens Head Road, Birmingham, UK  
**Kontakt:** maanindersinghsidhu@gmail.com  

## 1. Lokale Audioverarbeitung
CantorPitch verwendet die `RECORD_AUDIO`-Berechtigung von Android ausschließlich dann, wenn Sie den **Live-Mikrofon**-Modus im Tonhöhen-Lab aktivieren. Audio-Buffer werden streng im flüchtigen Speicher Ihres Geräts für YIN-Tonhöhen- und Vibratoberechnungen verarbeitet. **Rohes Mikrofon-Audio wird niemals in der Cloud gespeichert, verkauft oder an Dritte übertragen.**

## 2. Lokale Datenspeicherung
Gespeicherte Übungstakes, Stimmumfangsprofile und Stimmungseinstellungen werden lokal auf Ihrem Gerät mithilfe von Room und Jetpack DataStore gespeichert. Sie können Takes jederzeit exportieren oder löschen.

## 3. Optionale Cloud-Synchronisierung & KI-Gesangscoach (Pro)
- **Google-Anmeldung & Cloud Firestore:** Streng optional. Wenn Sie sich über den Google Credential Manager anmelden, werden Ihr Profil, Ihre Übungstakes und Studio-Einstellungen mit Ihrem besitzerspezifischen Konto in unserem mandantenfähigen Firebase-Authentifizierungs- und benannten Cloud Firestore-Tresor (`cantor-pitch`) synchronisiert.
- **Firebase AI Logic (`gemini-2.5-flash`):** Wenn Sie eine KI-Aufwärmdiagnose anfordern, werden nur strukturierte numerische Telemetriezusammenfassungen (Notennamen, Cent-Stabilitätsprozentsätze, Vibratorate/-ausdehnung und klassifiziertes Fach) gesendet, um Ihre 5-minütige Übung zu generieren. Es wird kein Rohaudio übertragen.
- **Google Play Billing:** Abonnements und lebenslange Käufe werden direkt von Google Play abgewickelt. Northfield Software LTD sammelt oder speichert keine Zahlungskartennummern.

## 4. Datenlöschung & Kontakt
Sie können sich abmelden, lokale Takes in der App löschen oder die Löschung optionaler Cloud-synchronisierter Datensätze beantragen, indem Sie sich an `maanindersinghsidhu@gmail.com` wenden.
