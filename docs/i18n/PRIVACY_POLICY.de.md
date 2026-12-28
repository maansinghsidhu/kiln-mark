# Datenschutzrichtlinie — KilnMark (`com.northfield.kilnmark`)

**Gültig ab:** 28. Dezember 2026  
**Herausgeber:** Northfield Software LTD (89 Queens Head Road, Birmingham, Vereinigtes Königreich)  
**Kontakt:** support@northfieldsoftware.co.uk  

## 1. Offline-First Architektur
KilnMarks Silberbeschau-Explorer, der britische Registrierungsdiamant-Decoder, der Porzellanmarken-Finder, der EPNS-Schutz, der Wiederverkaufs-Rechner und die lokale Room-Datenbank arbeiten zu 100 % offline auf Ihrem Gerät, ohne Anmeldung oder Internetverbindung.

## 2. Kamera- und Fotozugriff
- **Kamera (`android.permission.CAMERA`) und Fotorückzug:** Werden ausschließlich verwendet, wenn Sie explizit ein Makrofoto einer Punze oder Marke aufnehmen oder auswählen, um es an einen lokalen Fund anzuhängen oder eine optionale AI-Makro-Analyse durchzuführen.
- Fotos, die in Ihrem lokalen Protokoll gespeichert sind, verbleiben auf Ihrem Gerät, es sei denn, Sie exportieren oder teilen sie explizit.

## 3. Optionale Pro-Dienste (Firebase AI Logic & Cloud Sync)
- **Gemini 2.5 Flash Makro-Entschlüsselung (Pro):** Wenn Sie einen Live-Makro-Scan online starten, werden nur das ausgewählte Makrofoto und der optionale Text-Hinweis über Firebase AI Logic zur Entschlüsselung der Marke gesendet. Bilder werden weder verkauft noch für Werbung Dritter verwendet.
- **Optionales Google Sign-In & Cloud Firestore Vault:** Die Anmeldung ist in den Einstellungen streng optional. Falls aktiviert, werden Ihre gespeicherten Funde, Beobachtungslisten und Schätzungspakete ausschließlich unter Ihrer authentifizierten Benutzer-ID (`/users/{uid}/...`) in unserer mandantenisolierten Cloud Firestore-Datenbank (`kiln-mark`) synchronisiert.
- **Google Play Billing:** Abonnements und einmalige Käufe werden direkt von Google Play abgewickelt. KilnMark erfasst oder speichert keine Zahlungskartendaten.

## 4. Datenlöschung und -export
Sie können Ihr gesamtes lokales Protokoll jederzeit über CSV, Klartext, PDF (Pro) oder JSON-Backup exportieren, einzelne Einträge in der App löschen oder sich unter `support@northfieldsoftware.co.uk` an uns wenden, um die Löschung optionaler Cloud-synchronisierter Datensätze anzufordern.
