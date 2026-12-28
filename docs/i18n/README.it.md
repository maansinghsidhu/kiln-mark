# KilnMark — Atlante di Marchi di Ceramica e Argento

Decodifica offline nei mercatini marchi d'argento britannici e continentali, diamanti di registrazione dell'Ufficio Brevetti 1842–1883, pseudo-marchi elettrolitici (EPNS/WMF/Christofle) e codici per fornaci in porcellana.

## Funzionalità Principali

- **Scudo di Saggio Interattivo e Canvas Diamante di Registrazione**: Esplora i cicli di date 1842–1930+ con morphing dinamico dello scudo (Londra, Birmingham, Sheffield, Chester, Edimburgo, Dublino, Continentale) e decodifica live dei quadranti dei Diamanti di Registrazione Britannici (Periodo 1 vs Periodo 2).
- **Protezione EPNS ed Elettrolitica**: Individua imitazioni placcate (`EPNS`, `EPBM`, `A1`, `WMF 90`, `Christofle`) prima di pagare prezzi da argento massiccio.
- **Matrice Marchi di Porcellana e Ceramica**: Cerca Corona, Ancora, Spade Incrociate, Nodo di Staffordshire e marchi impressi (codici a 3 lettere Wedgwood, stima dell'era `Rd. No.` post-1884, Royal Worcester, Meissen, Spode, Minton, Rookwood, Nippon/Giappone Occupato).
- **Calcolatore Margini di Vendita Offline e Registro**: Calcola utile netto, ROI % e prezzo di pareggio considerando le commissioni di eBay, Etsy, Chairish, Aste e bancherelle; registra i reperti con il selettore foto ed esporta backup CSV, testo o JSON.
- **Tile Impostazioni Rapide Hallmark Macro e Widget**: Avvia la cattura dei marchi direttamente dalla tendina delle impostazioni rapide Android o monitora l'ultimo reperto sulla schermata iniziale.
- **KilnMark Pro**: OCR macro per marchi e backstamp con Gemini 2.5 Flash facoltativo con avvisi di riproduzione, dossier di stima d'epoca pronti per i clienti in PDF, preferiti dei produttori, analisi dei margini per categoria e sincronizzazione cloud Cloud Firestore multi-dispositivo opzionale con Google Sign-In.

## Compilazione da Sorgente

```bash
./gradlew assembleDebug testDebugUnitTest
```

## Privacy e Licenza

- Offline-first: gli strumenti principali per marchi, diamanti e margini di vendita non richiedono alcun account o connessione internet.
- Vedi [PRIVACY_POLICY.it.md](PRIVACY_POLICY.it.md) e [LICENSE](LICENSE).
