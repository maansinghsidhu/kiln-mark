# KilnMark (`kiln-mark`) — Bespoke Commercial Google Play Specification

- **Global Portfolio Number:** App #73 of 150 (Wave 3 · Position #13/30)
- **Package ID:** `com.northfield.kilnmark`
- **Google Play Title (`<= 30` chars):** `KilnMark: Pottery & Silver ID`
- **Cluster & Pillar:** `B2` — Collector, Vintage, Numismatic, Horology & Thrift Appraisal Studios (Pillar B — Multimodal AI Scanner, Vision, Audio & Document Studios)
- **Research Rubric Score:** **92/100**
- **Firebase Blaze Project:** `fleet-04-maani`
- **Identity Platform Auth Tenant ID (`FIREBASE_TENANT_ID`):** `kiln-mark-ulcev`
- **Named Cloud Firestore Database ID (`FIRESTORE_DATABASE_ID`):** `kiln-mark`
- **Privacy Policy URL:** `https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#kiln-mark`

---

## 1. Market Research & Competitor Gap Evidence
- **Value Proposition:** Decode silver hallmarks & kiln backstamps offline.
- **Competitor Gap Verified:** Thrift pickers and antique reviewers complain that generic AI antique apps hallucinate porcelain factory names, fail to read tiny British/Continental silver date-letter hallmarks, and lock basic lookups behind $40/yr subscriptions.
- **Primary ASO Keyword:** `pottery backstamp identifier`
- **Secondary ASO Keywords:** `silver hallmark guide`, `antique maker mark`, `porcelain stamp decoder`

## 2. Strictly Bespoke UX & Visual Identity (ZERO Starter Templates Allowed)
- **UX Navigation Paradigm (Build Ground-Up):** **Bottom-Sheet Stamp Matrix & Era Timeline Scrubber**
- **Design Archetype:** Editorial Ink
- **Verified Light/Dark Brand Palette (`>= 4.5:1` WCAG Contrast):**
  - Light Surface: `#FAF7F2` · Dark Surface: `#161513`
  - Primary Accent: `#2E5B73` · Secondary Accent: `#B07D3B`
- **Typography Pairing:** Playfair Display + Plus Jakarta Sans (use `fontFeatureSettings = "tnum"` on all numeric metrics/calculators).
- **Signature Custom Compose `Canvas` / Interactive Control:** Interactive British Registry Diamond & Assay Shield Scrubber that dynamically morphs letter/shield shapes across 1842-1930 date cycles with tactile timeline ticks
- **Native Android Superpower:** Quick Settings Tile ("Hallmark Macro") for instant thrift-aisle backstamp capture
- **Permissions Policy:** `android.permission.CAMERA`

## 3. Core Pure-Kotlin Domain Engine
Offline visual & attribute key for British/Irish/Continental silver assay office shields, date-letter fonts/cycle matrices, electroplate marks (EPNS/Sheffield), and major porcelain/ironstone backstamp era signatures (crown/anchor/crossed-swords motifs), plus estate-flip margin calculator.

## 4. Two-Tier Commercial Value & Monetization (Google Play Billing Library v8)

### Generous Free Tier (100% Offline-Capable, Zero Forced Login, Zero Ads)
- Offline Assay Office shield & silver date-letter cycle explorer (London, Birmingham, Sheffield, Chester, Edinburgh)
- Porcelain & pottery backstamp motif matcher (crown, wreath, registry diamond, kiln code decoder)
- Thrift flip margin & fee calculator (purchase price, auction/shipping fees, net profit) offline
- Local Thrift Find Log via Photo Picker with plain-text and CSV export

### High-Converting Paid Pro Tier (`com.android.billingclient:billing-ktx:8.0.0`)
- **Play Billing Product IDs & Pricing:**
  - Monthly Subscription (`kilnmark_pro_monthly`): `$4.99/mo`
  - Annual Subscription (`kilnmark_pro_yearly`): `$29.99/yr` *(highlighted best-value plan)*
  - Lifetime One-Time Unlock (`kilnmark_pro_lifetime`): `$54.99`
- **Pro Features:**
- Gemini 2.5 Flash macro silver hallmark & faded ceramic backstamp decoder with reproduction warnings
- Multi-device Cloud Firestore estate-lot & thrift inventory sync via Google Sign-In
- Client-ready Provenance & Estate Appraisal PDF dossier with cropped hallmark evidence
- Saved maker watchlists & flip-margin analytics across silver, porcelain, and stoneware categories
- **Firebase AI Logic (`com.google.firebase:firebase-ai` -> `gemini-2.5-flash`):**
  Gemini 2.5 Flash macro backstamp & silver hallmark OCR/decoder: enhances low-contrast glaze stamps and worn punch marks to extract maker, assay city, year window, and reproduction flags as structured JSON.
  *(Must support deterministic offline/CI preview fallback when `google-services.json` is absent in untrusted PR CI or device is offline, and live `Firebase.ai.generativeModel("gemini-2.5-flash")` when `google-services.json` is present!)*
- **Multi-Device Cloud Sync (Identity Platform Tenant + Named Firestore DB):**
  - Tenant-scoped `FirebaseAuth`: `FirebaseAuth.getInstance().apply { tenantId = BuildConfig.FIREBASE_TENANT_ID }` + Google Credential Manager sign-in (strictly optional in Settings/Sync — never block cold start!).
  - Named `FirebaseFirestore`: `FirebaseFirestore.getInstance(FirebaseApp.getInstance(), BuildConfig.FIRESTORE_DATABASE_ID)` syncing owner-scoped collections (`thrift_finds`, `estate_lots`, `maker_bookmarks`, `provenance_sheets`) under `/users/{uid}/records/<collection>/items/{docId}`, `/users/{uid}/backups/{docId}`, `/users/{uid}/preferences/{docId}`, and `/users/{uid}/ai_history/{docId}`.

## 5. Required Skills for This App's Dedicated Builder Chat
- `android-design-craft`
- `ui-ux-craft`
- `firebase-ai-logic-basics`
- `firebase-auth-basics`
- `firestore-rules-author`
- `android-qa-testing`
- `android-release-aso`
- `release-readiness-gate`

## 6. Mandatory Maestro KVM E2E Flows
- `.maestro/01-silver-date-letter-matrix-lookup.yaml`
- `.maestro/02-porcelain-registry-diamond-decoder.yaml`
- `.maestro/03-pro-ai-hallmark-scan-and-estate-pdf.yaml`
