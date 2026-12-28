# Politique de Confidentialité — KilnMark (`com.northfield.kilnmark`)

**Date d'entrée en vigueur :** 28 décembre 2026  
**Éditeur :** Northfield Software LTD (89 Queens Head Road, Birmingham, Royaume-Uni)  
**Contact :** support@northfieldsoftware.co.uk  

## 1. Architecture Hors Ligne (Offline-First)
L'explorateur de garantie de l'argent, le décodeur de diamants d'enregistrement britannique, le chercheur de marques de porcelaine, le protecteur EPNS, le calculateur de revente et la base de données locale Room de KilnMark fonctionnent 100 % hors ligne sur votre appareil, sans nécessiter de connexion ni de compte.

## 2. Accès à la Caméra et aux Photos
- **Caméra (`android.permission.CAMERA`) et Sélecteur de Photos :** Utilisés exclusivement lorsque vous capturez ou sélectionnez explicitement une photographie macro d'un poinçon ou d'une marque pour l'attacher à une trouvaille locale ou exécuter une analyse optionnelle d'IA Macro.
- Les photos enregistrées dans votre journal local restent sur votre appareil, sauf si vous choisissez explicitement de les exporter ou de les partager.

## 3. Services Pro Optionnels (Firebase AI Logic et Cloud Sync)
- **Décodage Macro Gemini 2.5 Flash (Pro) :** Lorsque vous lancez un scan macro en ligne, seule l'image macro sélectionnée et l'indice textuel optionnel sont envoyés via Firebase AI Logic pour décoder la marque. Les images ne sont ni vendues ni utilisées pour de la publicité tierce.
- **Google Sign-In et Cloud Firestore Vault Optionnels :** La connexion à un compte est strictement optionnelle dans les paramètres. Si activée, vos trouvailles enregistrées, listes de suivi et lots d'expertise sont synchronisés exclusivement sous votre identifiant utilisateur authentifié (`/users/{uid}/...`) dans notre base de données Cloud Firestore isolée par locataire (`kiln-mark`).
- **Google Play Billing :** Les abonnements et achats uniques sont traités directement par Google Play. KilnMark ne collecte ni ne stocke de données de carte bancaire.

## 4. Suppression et Exportation des Données
Vous pouvez exporter l'intégralité de votre journal local à tout moment via CSV, texte brut, PDF (Pro) ou sauvegarde JSON, supprimer des enregistrements individuels dans l'application ou contacter `support@northfieldsoftware.co.uk` pour demander la suppression des enregistrements synchronisés dans le cloud.
