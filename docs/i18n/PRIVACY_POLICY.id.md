# Kebijakan Privasi — KilnMark (`com.northfield.kilnmark`)

**Tanggal Berlaku:** 28 Desember 2026  
**Penerbit:** Northfield Software LTD (89 Queens Head Road, Birmingham, UK)  
**Kontak:** support@northfieldsoftware.co.uk  
**Referensi Web:** https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#kiln-mark

## 1. Arsitektur Utamakan-Offline
Explorer uji kadar perak inti KilnMark, decoder berlian registrasi Inggris, pencocok backstamp porselen, pelindung elektroplat, kalkulator flip thrift, dan database Room lokal berjalan 100% offline di perangkat Anda tanpa memerlukan login atau konektivitas internet.

## 2. Akses Kamera & Foto
- **Kamera (`android.permission.CAMERA`) & Android Photo Picker:** Digunakan semata-mata ketika Anda secara eksplisit menangkap atau memilih foto makro hallmark atau backstamp untuk dilampirkan ke temuan thrift lokal atau menjalankan decode Makro AI opsional.
- Foto yang disimpan di buku besar lokal Anda tetap berada di perangkat Anda kecuali Anda secara eksplisit mengekspor atau membagikannya.

## 3. Layanan Pro Opsional (Firebase AI Logic & Cloud Sync)
- **Decode Makro Gemini 2.5 Flash (Pro):** Saat Anda memicu decode makro AI langsung saat online, hanya gambar makro yang dipilih dan petunjuk teks opsional yang dikirim melalui Firebase AI Logic untuk mendecode tanda tersebut. Gambar tidak dijual atau digunakan untuk iklan pihak ketiga.
- **Masuk Google Opsional & Vault Cloud Firestore (Pro):** Login akun sepenuhnya opsional di Pengaturan. Jika diaktifkan, temuan thrift tersimpan, daftar pantau pembuat, dan lot estate Anda disinkronkan secara eksklusif di bawah ID pengguna terotentikasi Anda (`/users/{uid}/...`) dalam database Cloud Firestore terisolasi penyewa kami (`kiln-mark`).
- **Google Play Billing:** Langganan dan buka kunci seumur hidup diproses langsung oleh Google Play. KilnMark tidak mengumpulkan atau menyimpan detail kartu pembayaran.

## 4. Penghapusan & Ekspor Data
Anda dapat mengekspor seluruh buku besar lokal Anda kapan saja melalui CSV, Teks Polos, PDF (Pro), atau cadangan JSON, menghapus catatan individual di aplikasi, atau menghubungi `support@northfieldsoftware.co.uk` untuk meminta penghapusan catatan yang disinkronkan cloud opsional.
