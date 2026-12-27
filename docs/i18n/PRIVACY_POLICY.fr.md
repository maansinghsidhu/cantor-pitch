# Politique de Confidentialité — CantorPitch

**Date d'entrée en vigueur :** 27 décembre 2026  
**Développeur :** Northfield Software LTD (Maani Singh)  
**Adresse enregistrée :** 89 Queens Head Road, Birmingham, UK  
**Contact :** maanindersinghsidhu@gmail.com  

## 1. Traitement Audio Local-First
CantorPitch utilise l'autorisation `RECORD_AUDIO` d'Android uniquement lorsque vous activez le mode **Micro Live** dans le Laboratoire. Les tampons audio sont traités strictement dans la mémoire volatile de votre appareil pour le calcul de la hauteur YIN et du vibrato. **L'audio brut du microphone n'est jamais enregistré sur le cloud, vendu ou transmis à des tiers.**

## 2. Stockage de Données Local
Les prises de pratique enregistrées, les profils de registre vocal et les préférences d'accordage sont stockés localement sur votre appareil via Room et Jetpack DataStore. Vous pouvez exporter ou supprimer vos prises à tout moment.

## 3. Synchronisation Cloud Facultative et Coach Vocal IA (Pro)
- **Google Sign-In & Cloud Firestore :** Strictement facultatif. Lorsque vous vous connectez via Google Credential Manager, votre profil, vos prises et vos préférences sont synchronisés sur votre compte dans notre coffre sécurisé multi-tenant sur Firebase Authentication et Cloud Firestore (`cantor-pitch`).
- **Firebase AI Logic (`gemini-2.5-flash`) :** Lorsque vous demandez un diagnostic d'échauffement par IA, seuls des résumés numériques structurés (noms de notes, stabilité en cents, taux/étendue du vibrato et Fach) sont transmis pour générer votre exercice de 5 minutes. Aucun audio brut n'est transmis.
- **Facturation Google Play :** Les abonnements et achats à vie sont traités directement par Google Play. Northfield Software LTD ne collecte ni ne stocke aucun numéro de carte bancaire.

## 4. Suppression de Données et Contact
Vous pouvez vous déconnecter, supprimer vos prises locales dans l'application ou demander la suppression des enregistrements synchronisés sur le cloud en contactant `maanindersinghsidhu@gmail.com`.
