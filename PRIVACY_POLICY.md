# Privacy Policy — KilnMark (`com.northfield.kilnmark`)

**Effective Date:** December 28, 2026  
**Publisher:** Northfield Software LTD (89 Queens Head Road, Birmingham, UK)  
**Contact:** support@northfieldsoftware.co.uk  
**Web Reference:** https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#kiln-mark

## 1. Offline-First Architecture
KilnMark's core silver assay explorer, British registration diamond decoder, porcelain backstamp matcher, electroplate guard, thrift flip calculator, and local Room database run 100% offline on your device without requiring sign-in or internet connectivity.

## 2. Camera & Photo Access
- **Camera (`android.permission.CAMERA`) & Android Photo Picker:** Used solely when you explicitly capture or select a macro photograph of a hallmark or backstamp to attach to a local thrift find or run an optional AI Macro decode.
- Photos stored in your local ledger remain on your device unless you explicitly export or share them.

## 3. Optional Pro Services (Firebase AI Logic & Cloud Sync)
- **Gemini 2.5 Flash Macro Decode (Pro):** When you trigger a live AI macro decode while online, only the selected macro image and optional text clue are sent via Firebase AI Logic to decode the mark. Images are not sold or used for third-party advertising.
- **Optional Google Sign-In & Cloud Firestore Vault (Pro):** Account sign-in is strictly optional in Settings. If enabled, your saved thrift finds, maker watchlists, and estate lots are synced exclusively under your authenticated user ID (`/users/{uid}/...`) in our tenant-isolated Cloud Firestore database (`kiln-mark`).
- **Google Play Billing:** Subscriptions and lifetime unlocks are processed directly by Google Play. KilnMark does not collect or store payment card details.

## 4. Data Deletion & Export
You may export your entire local ledger at any time via CSV, Plain Text, PDF (Pro), or JSON backup, delete individual records in the app, or contact `support@northfieldsoftware.co.uk` to request deletion of optional cloud-synced records.
