# KilnMark — Atlas Backstamp Porselen & Hallmark Perak

Decode hallmark perak Inggris & Kontinental, berlian registrasi Patent Office 1842–1883, pseudo-tanda elektroplat (EPNS/WMF/Christofle), dan kode kiln porselen secara offline di lorong thrift.

## Kapasitas Utama

- **Perisai Uji Kadar Interaktif & Kanvas Berlian Registrasi**: Scrub siklus tanggal 1842–1930+ dengan perubahan perisai dinamis (London, Birmingham, Sheffield, Chester, Edinburgh, Dublin, Kontinental) dan decoding kuadran Berlian Registrasi Inggris Periode 1 vs Periode 2 langsung.
- **Pelindung EPNS & Elektroplat**: Tangkap barang berlapis tiruan (`EPNS`, `EPBM`, `A1`, `WMF 90`, `Christofle`) sebelum membayar harga sterling.
- **Matriks Backstamp Porselen & Tembikar**: Cari tanda Crown, Anchor, Pedang Bersilang, Simpul Staffordshire, dan tanda Kiln Impress (kode 3-huruf Wedgwood, estimator era `Rd. No.` pasca-1884, Royal Worcester, Meissen, Spode, Minton, Rookwood, Nippon/Jepang Pendudukan).
- **Kalkulator & Buku Besar Flip Thrift Offline**: Hitung laba bersih, ROI %, dan harga jual impas di berbagai biaya eBay, Etsy, Chairish, Lelang, dan Booth; catat temuan dengan Photo Picker dan ekspor cadangan CSV, Teks Polos, atau JSON.
- **Tombol Pengaturan Cepat Makro Hallmark & Widget Glance**: Luncurkan penangkapan backstamp langsung dari panel Pengaturan Cepat Android atau lacak temuan terbaru Anda di layar beranda.
- **KilnMark Pro**: OCR hallmark/backstamp makro Gemini 2.5 Flash opsional dengan peringatan reproduksi, dossier PDF Penilaian Estate siap klien, daftar pantau pembuat, analitik flip kategori, dan sinkronisasi Cloud Firestore multi-perangkat Masuk Google opsional.

## Membangun dari Sumber

```bash
./gradlew assembleDebug testDebugUnitTest
```

## Privasi & Lisensi

- Utamakan offline: alat inti hallmark, berlian, dan margin flip memerlukan nol akun dan nol internet.
- Lihat [PRIVACY_POLICY.md](PRIVACY_POLICY.md) dan [LICENSE](LICENSE).
