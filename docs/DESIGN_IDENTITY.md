# KilnMark (`com.northfield.kilnmark`) — Design Identity & Craft Specification

## 1. Visual Archetype: **Editorial Ink**
KilnMark is built as a tactile curator's field ledger for antique silver hallmarks, electroplate pseudo-marks, British Patent Office registration diamonds, and porcelain kiln backstamps. It rejects generic app-template chrome in favor of warm vellum parchment surfaces, hairline ink borders, engraved cartouche geometry, and crisp tabular appraisal numerals.

## 2. Verified WCAG AA (`>= 4.5:1`) Light & Dark Color System
### Light Palette (Archival Vellum)
- `surface` / `background`: `#FAF7F2` (Warm Vellum)
- `surfaceContainerLow`: `#F3EFE8`
- `surfaceContainer`: `#ECE6DC`
- `surfaceContainerHigh`: `#E4DDD0`
- `onSurface` / `onBackground`: `#1C1917` (Iron Gall Ink — **16.5:1** on `#FAF7F2`)
- `onSurfaceVariant`: `#524B43` (**7.7:1** on `#FAF7F2`)
- `primary`: `#2E5B73` (Cobalt Transferware — **7.3:1** with `#FFFFFF`)
- `onPrimary`: `#FFFFFF`
- `primaryContainer`: `#D4E6F1`
- `onPrimaryContainer`: `#102A38` (**11.8:1**)
- `secondary`: `#B07D3B` (Assay Brass)
- `onSecondary`: `#161513` (**4.9:1** on `#B07D3B`)
- `secondaryContainer`: `#F4E6D0`
- `onSecondaryContainer`: `#4A310E` (**10.4:1**)
- `error`: `#B3261E`, `onError`: `#FFFFFF` (**5.7:1**)
- `outline`: `#7A7267`, `outlineVariant`: `#D5CCC0`

### Dark Palette (Cabinet Loupe)
- `surface` / `background`: `#161513` (Obsidian Slate)
- `surfaceContainerLow`: `#1D1B18`
- `surfaceContainer`: `#24221E`
- `surfaceContainerHigh`: `#2E2B26`
- `onSurface` / `onBackground`: `#F3EFE8` (**15.2:1** on `#161513`)
- `onSurfaceVariant`: `#C8C0B4` (**9.2:1** on `#161513`)
- `primary`: `#7EB4D1`
- `onPrimary`: `#0E2533` (**7.6:1**)
- `primaryContainer`: `#214559`
- `onPrimaryContainer`: `#DCEEF8` (**10.1:1**)
- `secondary`: `#D9A660`
- `onSecondary`: `#251905` (**8.5:1**)
- `secondaryContainer`: `#4B3517`
- `onSecondaryContainer`: `#F8E3C2` (**10.9:1**)
- `error`: `#F2B8B5`, `onError`: `#601410` (**7.5:1**)
- `outline`: `#948B7E`, `outlineVariant`: `#3D3933`

Material You dynamic color is available as an **optional toggle** in Settings (`useDynamicColor`, defaulting to `false` so KilnMark's Editorial Ink signature palette defines first impressions).

## 3. Typography Pairing
- **Display & Headings:** `Playfair Display` (serif editorial headlines, assay office names, decoded year readout).
- **Body, Matrix & Controls:** `Plus Jakarta Sans` (high-legibility UI labels, motif descriptions, and disclaimers).
- **Tabular Numerals (`tnum`):** Applied to all year ranges, cycle offsets, diamond registration day/parcel numbers, and flip-margin currency/ROI calculations (`fontFeatureSettings = "tnum"`).
- **Font Scaling:** All containers wrap cleanly and scroll safely up to `150%` system `fontScale` with `>= 48.dp` touch targets.

## 4. Bespoke Navigation Architecture
**Bottom-Sheet Stamp Matrix & Era Timeline Scrubber**
- Zero generic 4-tab bottom navigation bar.
- The root screen is a focused single-pane **Curator's Atlas Workspace** featuring:
  1. Compact `statusBarsPadding()` editorial header with Silver/Porcelain mode switch, Pro tier badge, and Settings trigger.
  2. **Signature Interactive `Canvas` (`RegistryDiamondAndAssayCanvas`)**: dynamically morphs between engraved Silver Assay Office Shields + Date-Letter cartouche punches and the 1842–1883 British Patent Office Registration Diamond quadrants across date cycles with tactile spring animations.
  3. **Era Timeline Scrubber (`1842–1930+`)**: horizontal tactile tick rail with haptic `TextHandleMove` feedback on cycle transitions and quick `<` / `>` step controls.
  4. **Live Decoded Dossier Card** + **Anchored Bottom Studio Dock** opening bespoke `ModalBottomSheet` workspaces:
     - **Stamp Matrix Sheet** (full 2D date-letter & porcelain motif selector grid)
     - **Flip Margin & Thrift Log Sheet** (offline fee/profit calculator, Photo Picker find logger, CSV/Plain-Text export, Pro PDF Appraisal Dossier)
     - **AI Macro Decoder Sheet** (Gemini 2.5 Flash macro hallmark/backstamp OCR + offline CI/preview analyzer)
     - **Watchlist & Analytics Sheet** (Pro maker watchlists + category flip analytics)
     - **Settings & Pro Upgrade Sheet** (Play Billing v8 plans, Cloud Sync via Tenant Auth + Named Firestore, Dynamic Color, Debug Pro Preview)

## 5. Native Android Superpowers
1. **Quick Settings Tile (`HallmarkMacroTileService`)**: "Hallmark Macro" tile for instant thrift-aisle backstamp capture directly from the Android shade.
2. **Jetpack Glance Widget (`KilnMarkGlanceWidget`)**: Resizable home-screen curator card showing the latest logged find, net flip margin, and 1-tap launch to Macro Scan or Silver Matrix.
3. **Static App Shortcuts (`shortcuts.xml`)**: Direct shortcuts to Macro Hallmark Scan and Silver Date Matrix.
