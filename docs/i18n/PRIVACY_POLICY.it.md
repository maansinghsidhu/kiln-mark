# Informativa sulla Privacy — KilnMark (`com.northfield.kilnmark`)

**Data di Efficacia:** 28 dicembre 2026  
**Editore:** Northfield Software LTD (89 Queens Head Road, Birmingham, UK)  
**Contatto:** support@northfieldsoftware.co.uk  
**Riferimento Web:** https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#kiln-mark

## 1. Architettura Offline-First
Il nucleo di KilnMark — esploratore di saggi d'argento, decodificatore di diamanti di registrazione britannici, abbinatore di marchi in porcellana, protezione elettrolitica, calcolatore di margini di vendita e database Room locale — funziona al 100% offline sul tuo dispositivo senza richiedere accesso o connettività internet.

## 2. Accesso a Fotocamera e Foto
- **Fotocamera (`android.permission.CAMERA`) & Selettore Foto Android:** Utilizzati esclusivamente quando catturi o selezioni esplicitamente una fotografia macro di un marchio per allegarla a un reperto locale o eseguire una decodifica Macro IA opzionale.
- Le foto memorizzate nel tuo registro locale rimangono sul tuo dispositivo a meno che tu non decida di esportarle o condividerle.

## 3. Servizi Pro Facoltativi (Firebase AI Logic e Cloud Sync)
- **Decodifica Macro Gemini 2.5 Flash (Pro):** Quando attivi una decodifica macro IA online, solo l'immagine macro selezionata e l'indizio testuale opzionale vengono inviati tramite Firebase AI Logic per decodificare il marchio. Le immagini non vengono vendute o utilizzate per pubblicità di terze parti.
- **Google Sign-In Facoltativo e Cloud Firestore Vault (Pro):** L'accesso all'account è strettamente facoltativo nelle Impostazioni. Se abilitato, i tuoi reperti salvati, i preferiti dei produttori e i lotti di stima vengono sincronizzati esclusivamente sotto il tuo ID utente autenticato (`/users/{uid}/...`) nel nostro database Cloud Firestore isolato (`kiln-mark`).
- **Google Play Billing:** Abbonamenti e sblocchi a vita sono elaborati direttamente da Google Play. KilnMark non raccoglie né memorizza dati di carte di pagamento.

## 4. Cancellazione ed Esportazione dei Dati
Puoi esportare l'intero registro locale in qualsiasi momento tramite CSV, testo semplice, PDF (Pro) o backup JSON, eliminare singoli record nell'app o contattare `support@northfieldsoftware.co.uk` per richiedere la cancellazione dei record opzionali sincronizzati sul cloud.
