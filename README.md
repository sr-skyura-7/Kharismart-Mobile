<div align="center">

# 🛒 Kharismart Mobile
**Sistem Point of Sale (POS) & Manajemen Toko Modern Berbasis Offline-First**

[![Platform](https://img.shields.io/badge/Platform-Android-3DDC84?style=for-the-badge&logo=android&logoColor=white)](https://android.com)
[![Kotlin](https://img.shields.io/badge/Kotlin-2.0.21-7F52FF?style=for-the-badge&logo=kotlin&logoColor=white)](https://kotlinlang.org)
[![Compose](https://img.shields.io/badge/Jetpack%20Compose-Material%203-4285F4?style=for-the-badge&logo=jetpackcompose&logoColor=white)](https://developer.android.com/jetpack/compose)
[![Room](https://img.shields.io/badge/Database-Room%202.6-F89820?style=for-the-badge&logo=sqlite&logoColor=white)](https://developer.android.com/training/data-storage/room)
[![Version](https://img.shields.io/badge/Version-v1.10.6-007ACC?style=for-the-badge)](https://github.com/sr-skyura-7/Kharismart-Mobile)
[![Instagram](https://img.shields.io/badge/Instagram-@sr.skyura__-E4405F?style=for-the-badge&logo=instagram&logoColor=white)](https://www.instagram.com/sr.skyura_/)
[![License](https://img.shields.io/badge/License-MIT-green.svg?style=for-the-badge)](LICENSE)

*Aplikasi kasir dan manajemen operasional toko mandiri yang dirancang khusus untuk **Toko Kharisma**, memadukan efisiensi transaksi harian, ketahanan data tanpa ketergantungan internet, dan estetika visual modern.*

</div>

---

## 📋 Daftar Isi
1. [Pengenalan Proyek](#-1-pengenalan-proyek)
   - [Latar Belakang & Masalah yang Diselesaikan](#11-latar-belakang--masalah-yang-diselesaikan)
   - [Solusi yang Dihadirkan](#12-solusi-kharismart-mobile)
2. [Arsitektur & Struktur Direktori](#-2-arsitektur--struktur-direktori)
   - [Pola Desain Sistem](#21-pola-desain-sistem)
   - [Struktur Folder Kode Sumber](#22-struktur-folder-kode-sumber)
3. [Daftar Fitur Unggulan](#-3-daftar-fitur-unggulan)
4. [Teknologi & Dependensi](#-4-teknologi--dependensi)
5. [Panduan Menjalankan Proyek (Getting Started)](#-5-panduan-menjalankan-proyek-getting-started)
   - [Prasyarat Sistem](#51-prasyarat-sistem)
   - [Langkah Instalasi & Build](#52-langkah-instalasi--build)
6. [Catatan Rilis / Pembaruan (Changelog)](#-6-catatan-rilis--pembaruan-changelog)
7. [Lisensi, Kontribusi & Pengembang](#-7-lisensi-kontribusi--pengembang)

---

## 🌟 1. Pengenalan Proyek

### 1.1 Latar Belakang & Masalah yang Diselesaikan
Operasional toko kelontong dan ritel tradisional (*Toko Kharisma*) sering kali menghadapi kendala nyata di lapangan:
- **Pencatatan Konvensional yang Rentan**: Mengandalkan buku kertas rawan hilang, basah, sobek, serta rentan kesalahan kalkulasi kembalian tunai, HPP (Harga Pokok Penjualan), dan laba kotor.
- **Ketergantungan Terhadap Internet**: Aplikasi kasir berbasis cloud murni sering macet ketika koneksi internet terputus atau lambat, yang berakibat fatal pada panjangnya antrean kasir.
- **Kebingungan Piutang & Saldo Kas Riil**: Kesulitan melacak kasbon atau piutang langganan secara akurat, serta membedakan antara "Laba Akuntansi di Atas Kertas" dengan **uang fisik riil yang ada di laci kasir**.
- **Kebutuhan Perangkat Keras yang Sederhana**: Pemilik toko memerlukan sistem kasir yang dapat dijalankan secara instan di smartphone atau tablet Android tanpa konfigurasi server lokal yang rumit.

### 1.2 Solusi: Kharismart Mobile
**Kharismart Mobile** hadir sebagai aplikasi kasir (Point of Sale), inventaris barang, dan pembukuan komprehensif dengan paradigma **100% Offline-First**. Aplikasi ini mengintegrasikan:
- Transaksi kasir berkecepatan tinggi (<1 detik per interaksi) dengan pemindaian barcode kamera (Google ML Kit) maupun pemindai fisik (USB / Bluetooth HID).
- Jaminan integritas data dengan **Atomic Transactions (`db.withTransaction`)** agar tidak terjadi selisih stok jika transaksi terganggu di tengah jalan.
- Perhitungan keuangan otomatis: Pendapatan Kas, Laba Kotor, Laba Bersih, Pengeluaran Operasional, hingga Saldo Kas Fisik Laci Kasir.
- Buku Piutang (*Debt Ledger*) terintegrasi yang mencatat transaksi kasbon saat checkout dan otomatis menyuntikkan dana ke saldo kas fisik saat hutang dilunasi.
- Desain antarmuka *Clean, Aesthetic, and Minimalist* dengan nuansa *White & Ocean Blue*, transisi navigasi halus, serta umpan balik audio ritel interaktif (*Tactile Retail Chimes & VFX*).

---

## 🏗️ 2. Arsitektur & Struktur Direktori

### 2.1 Pola Desain Sistem
Kharismart dibangun dengan mematuhi prinsip **Clean Architecture** dan pola **Model-View-ViewModel (MVVM)** untuk memastikan kode mudah dirawat, modular, dan dapat diuji secara mandiri (*unit-testable*).

```mermaid
graph TD
    subgraph UI_Layer ["UI Layer (Jetpack Compose Material 3)"]
        Screens["Screens (Dashboard, POS, Inventory, Debts, Finance)"]
        Components["Reusable Components & Audio/VFX Engine"]
        NavHost["Navigation Graph & Persistent Bottom Bar"]
    end

    subgraph ViewModel_Layer ["ViewModel Layer (Lifecycle & State)"]
        VM["ViewModels (Home, Pos, Inventory, Debt, Lock, Settings)"]
        State["UI StateFlow & Single Event Channels"]
    end

    subgraph Domain_Layer ["Domain Layer (Business Models & Contracts)"]
        Models["Pure Data Models (Product, Transaction, Debt, Cart)"]
        RepoInterfaces["Repository Interfaces"]
    end

    subgraph Data_Layer ["Data Layer (Room SQLite & Local Storage)"]
        RepoImpl["Repository Implementations (withTransaction)"]
        RoomDB["Kharismart Room Database (Entities & DAOs)"]
        DataStore["DataStore Preferences (Store Config & Font Scale)"]
        LocalStorage["Internal Storage (Compressed Photos <1MB & ZIP Backup)"]
    end

    Screens -->|User Events / Actions| VM
    VM -->|StateFlow Updates| Screens
    VM -->|Calls| RepoInterfaces
    RepoInterfaces <|.. RepoImpl
    RepoImpl -->|CRUD & Flow| RoomDB
    RepoImpl -->|Read / Write| DataStore
    RepoImpl -->|Save / Load Files| LocalStorage
```

### 2.2 Struktur Folder Kode Sumber
```text
app/src/main/java/com/tokokharisma/kharismart/
├── data/
│   ├── local/
│   │   ├── dao/                 # Data Access Objects (User, Product, Sale, Debt, Finance)
│   │   ├── entity/              # Room SQLite Entities dengan relasi ForeignKey ketat
│   │   └── KharismartDatabase.kt# Inisialisasi Room Database & Konfigurasi Ekspor Skema
│   └── repository/              # Implementasi Repositori Bisnis (Sale, Inventory, Debt, dsb.)
├── domain/
│   ├── model/                   # Pure Data Classes untuk layer presentasi UI
│   └── repository/              # Kontrak Interface Repositori
├── ui/
│   ├── components/              # Komponen Reusable (Tombol, Kartu, Dialog, Input Form)
│   ├── navigation/              # NavHost, Rute Navigasi, & Persistent Bottom Bar
│   ├── screens/
│   │   ├── debts/               # Manajemen Piutang & Pelunasan Cicilan Kasbon
│   │   ├── finance/             # Buku Kas Pengeluaran Operasional & Pemasukan Lain
│   │   ├── history/             # Riwayat Struk Transaksi & Cetak Ulang Nota
│   │   ├── home/                # Dashboard Analitik & Cincin Progres Target Omset
│   │   ├── inventory/           # Katalog Master Produk, Kategori, & Stock Opname
│   │   ├── lock/                # Lock Screen, Numpad PIN, & Pemulihan Akun
│   │   ├── menu/                # Dedicated Store Menu Page
│   │   ├── pos/                 # Kasir Cepat, Keranjang Belanja, & Barcode Scanner
│   │   ├── settings/            # Pengaturan Toko, Target Omset, Backup ZIP, & Font Scale
│   │   ├── splash/              # Splash Screen Branding & Inisialisasi
│   │   └── staff/               # Manajemen Akun Kasir & Pembatasan Hak Akses
│   └── theme/                   # Tema Ocean Blue, Skema Warna, Tipografi, dan Bentuk
└── utils/
    ├── audio/                   # SoundEffectHelper (SoundPool & AudioTrack Direct PCM)
    ├── backup/                  # BackupRestoreManager (Disaster Recovery ZIP via SAF)
    ├── camera/                  # CameraX & Google ML Kit Barcode Scanner Helper
    ├── export/                  # CsvExporter untuk Ekspor Laporan Penjualan/Keuangan
    ├── ext/                     # Kotlin Extensions (Format Mata Uang Rupiah, Tanggal)
    ├── hardware/                # Hardware Barcode Scanner HID KeyListener
    ├── media/                   # ImageStorageHelper (Kompresi Foto JPEG 80% <1MB)
    ├── preferences/             # StorePreferencesHelper (DataStore Preferences)
    ├── printer/                 # ReceiptPrinter (HTML Rendering ke Android PrintManager)
    └── security/                # PasswordHasher (PBKDF2WithHmacSHA256 & Salted Hash)
```

---

## ✨ 3. Daftar Fitur Unggulan

### 🔐 1. Otentikasi Staf & Keamanan Berlapis
- **Sistem PIN Ergonomis**: Numpad sentuh 4–6 digit dengan algoritma hashing aman *PBKDF2WithHmacSHA256* menggunakan random *Salt* (PIN tidak pernah disimpan dalam teks terbuka).
- **Proteksi Brute-Force**: Kunci otomatis (*lockout delay*) selama 30 detik apabila terjadi kegagalan input PIN sebanyak 5 kali berturut-turut.
- **Auto-Lock Layar**: Aplikasi otomatis kembali ke layar kunci jika ditinggal tanpa aktivitas (*idle*) sesuai batas waktu yang ditentukan.
- **Kode Pemulihan Darurat**: Tombol pemulihan PIN Admin via master *Recovery Code*.
- **Role-Based Access Control**: Pemisahan tegas hak akses antara peran **Admin** (akses penuh analitik, buku kas, reset data, dan staf) dan **Kasir** (kasir POS, katalog produk, dan pelunasan piutang).

### 🛒 2. Point of Sale (POS) & Checkout 3-Arah
- **Pemindai Barcode Ganda**: Mendukung pemindaian cepat via kamera (Google ML Kit) dan pemindai barcode fisik (USB/Bluetooth HID) secara *seamless* tanpa perlu mengetuk kolom input.
- **Perhitungan Keranjang Fleksibel**: Otomatis menghitung subtotal, diskon langsung per item atau global, dan kupon.
- **Alur Checkout 3 Arah (*Atomic Transaction*)**:
  1. **Tunai (Cash)**: Kasir memasukkan nominal uang diterima, sistem otomatis menghitung uang kembalian.
  2. **QRIS**: Menampilkan kode QRIS toko dengan *checkbox* konfirmasi penerimaan dana di *m-banking*.
  3. **Piutang / Kasbon (Credit)**: Memilih nama pelanggan dan secara otomatis memasukkan total tagihan ke Buku Piutang.
  4. **Split Payment**: Pembayaran sebagian tunai dan sisanya otomatis dialihkan menjadi piutang atas nama pelanggan.
- **Integritas Transaksi Atomik**: Dibungkus dalam blok `RoomDatabase.withTransaction`. Jika terjadi kegagalan stok berkurang menjadi negatif, seluruh mutasi dibatalkan (*rollback* penuh).

### 📦 3. Manajemen Inventaris & Multi-Kategori
- **Katalog Master Produk**: Nama, kode barcode, kategori, harga jual, harga modal (HPP), jumlah stok, dan batas minimum stok.
- **Kompresi Foto Cerdas**: Gambar produk dari galeri/kamera dikompresi otomatis (resolusi maks 1200px, JPEG 80%, ukuran <1 MB) dan disimpan di penyimpanan internal perangkat (`context.filesDir/product_photos/`).
- **Audit Stok Transparan**:
  - *Restock (Kulakan)*: Menambah jumlah stok fisik dan otomatis tercatat sebagai pengeluaran kas toko dengan opsi pembaruan HPP.
  - *Stock Opname (Penyesuaian)*: Koreksi stok fisik yang rusak/hilang disertai keterangan alasan tanpa memengaruhi arus kas operasional.
  - *Soft Delete*: Produk yang pernah ditransaksikan tidak dapat dihapus permanen agar riwayat struk masa lalu tetap terjaga integritasnya.
- **Label Status Stok (Pill)**: Indikator visual real-time: **Aman** (Hijau), **Menipis** (Kuning), dan **Habis** (Merah).

### 📊 4. Dashboard Analitik & Buku Kas Keuangan
- **Target Progress Ring**: Visualisasi melingkar persentase pencapaian target penjualan bulanan secara dinamis.
- **Rumus Akuntansi Ketat**:
  - *Pendapatan Kas*: Penjualan Tunai + QRIS + Pembayaran Piutang.
  - *Laba Kotor*: Total Penjualan dikurangi Total HPP Barang Terjual.
  - *Laba Bersih*: Laba Kotor + Pemasukan Non-Penjualan - Beban Operasional.
  - *Saldo Kas Fisik Laci*: Perhitungan akurat uang tunai riil yang seharusnya ada di laci kasir toko.
- **Buku Kas Manual**: Catatan pengeluaran harian (listrik, gaji staf, kebersihan) dan pemasukan lain-lain.

### 💳 5. Buku Piutang (Debt Ledger)
- Daftar pelanggan yang berhutang beserta status *Lunas* atau *Belum Lunas*.
- Fitur pelunasan bertahap (cicilan) atau bayar lunas seketika yang otomatis mengalirkan uang masuk ke Saldo Kas Fisik harian.
- Riwayat pelacakan nomor struk asal muasal timbulnya piutang.

### 🧾 6. Cetak Struk & Ekspor Laporan
- **Universal Thermal Printing**: Menghasilkan struk monospaced berbasis HTML rapi yang dikirim langsung melalui `Android PrintManager` ke printer thermal Bluetooth (58mm/80mm) atau disimpan sebagai PDF.
- **Berbagi Struk WhatsApp**: Kirim rincian nota transaksi belanja ke nomor WhatsApp pelanggan dalam bentuk format teks terstruktur.
- **Ekspor CSV**: Ekspor seluruh histori penjualan dan buku kas ke format file `.csv` yang kompatibel dengan Microsoft Excel atau Google Sheets.

### 💾 7. Disaster Recovery (Pencadangan & Pemulihan Data)
- **Backup Mandiri Tanpa Cloud**: Menjalankan `PRAGMA wal_checkpoint(TRUNCATE)` untuk memastikan database SQLite stabil, lalu membungkus database `kharismart.db` dan seluruh foto produk ke dalam arsip `.zip`.
- **Integrasi Storage Access Framework (SAF)**: Berkas cadangan dapat disimpan langsung ke Flashdisk OTG, Kartu Memori, maupun Google Drive pengguna.
- **Validasi Integritas**: Proses pemulihan (*restore*) melakukan `PRAGMA integrity_check` sebelum mengganti basis data guna mencegah korupsi data.

### 🎵 8. Audio-Visual Haptics & UI Modern
- **Retail Audio Chimes**: Umpan balik suara interaktif untuk scan barcode, penambahan keranjang, checkout berhasil, dan peringatan kesalahan melalui *SoundPool* dan *AudioTrack Direct PCM Synthesis*.
- **Visual Effects (VFX)**: Animasi getar saat salah PIN (*shake error*), perayaan checkout, serta transisi lateral *Material 3 Shared Axis*.
- **Skala Font Interaktif**: Pengaturan ukuran teks antarmuka (*GUI Font Scale*) menggunakan slider interaktif di menu pengaturan.

---

## 🛠️ 4. Teknologi & Dependensi

| Kategori | Teknologi / Pustaka | Versi | Fungsi & Kegunaan |
|---|---|---|---|
| **Bahasa Pemrograman** | [Kotlin](https://kotlinlang.org/) | `2.0.21` | Bahasa utama dengan fitur modern coroutine dan type safety |
| **Android Gradle Plugin**| AGP | `8.5.2` | Otomasi proses kompilasi, packaging, dan optimasi build |
| **KSP** | Google KSP | `2.0.21-1.0.28` | Pemrosesan anotasi berkecepatan tinggi untuk Room Compiler |
| **UI Framework** | [Jetpack Compose BOM](https://developer.android.com/jetpack/compose) | `2024.09.03` | Kerangka kerja deklaratif UI modern Android |
| **Design System** | Material Design 3 | `1.3.x` | Desain antarmuka modern, dynamic color, dan tipografi |
| **Local Database** | [AndroidX Room](https://developer.android.com/training/data-storage/room) | `2.6.1` | Abstraksi SQLite lokal dengan dukungan relasi, migration, & Flow |
| **Konfigurasi Lokal** | Jetpack DataStore Preferences | `1.1.1` | Penyimpanan data preferensi toko, target omset, dan skala font |
| **Asinkronitas** | Kotlin Coroutines & StateFlow | `1.8.1` | Penanganan eksekusi background thread dan UI reactive state |
| **Pemuat Gambar** | [Coil Compose](https://coil-kt.github.io/coil/) | `2.7.0` | Pemuatan dan *caching* gambar asinkron pada Jetpack Compose |
| **Barcode Scanner** | CameraX & ML Kit | `1.3.4` / `17.3.0` | Pemindaian barcode waktu-nyata berbasis kamera perangkat |
| **Testing Suite** | JUnit 4, Coroutines Test, Compose Test | `4.13.2` | Pengujian unit test logika akuntansi, keranjang, dan enkripsi |

---

## 🚀 5. Panduan Menjalankan Proyek (Getting Started)

### 5.1 Prasyarat Sistem
Sebelum memulai, pastikan lingkungan pengembangan Anda telah memenuhi kriteria berikut:
- **Android Studio**: Koala (2024.1.1), Ladybug (2024.2.1), atau versi yang lebih baru.
- **Java Development Kit (JDK)**: **JDK 17** (disarankan Eclipse Temurin atau OpenJDK 17).
- **Android SDK**:
  - `compileSdk`: **35** (Android 15)
  - `targetSdk`: **35**
  - `minSdk`: **26** (Android 8.0 Oreo ke atas)
- **Perangkat Uji**: Smartphone atau Tablet Android fisik (disarankan untuk menguji CameraX ML Kit dan cetak struk Bluetooth Thermal).

### 5.2 Langkah Instalasi & Build

1. **Clone Repositori**:
   ```bash
   git clone https://github.com/sr-skyura-7/Kharismart-Mobile.git
   cd "Kharismart Mobile"
   ```

2. **Buka Proyek di Android Studio**:
   - Jalankan Android Studio, pilih menu **File** > **Open**, lalu arahkan ke direktori `Kharismart Mobile`.
   - Pastikan Gradle JDK diatur ke JDK 17 pada menu:  
     `Settings` > `Build, Execution, Deployment` > `Build Tools` > `Gradle` > `Gradle JDK`.

3. **Sinkronisasi Gradle**:
   - Biarkan Android Studio mengunduh seluruh dependensi secara otomatis, atau jalankan perintah melalui terminal:
     ```bash
     ./gradlew --refresh-dependencies
     ```

4. **Menjalankan Automated Unit Tests**:
   Untuk memastikan seluruh logika kalkulasi matematis akuntansi, formula keranjang belanja, enkripsi PIN, dan simulasi toko berjalan sempurna:
   ```bash
   ./gradlew testDebugUnitTest
   ```

5. **Menjalankan Aplikasi di Perangkat / Emulator**:
   - Hubungkan perangkat Android via USB Debugging atau aktifkan Emulator Android (API 26+).
   - Pasang dan jalankan aplikasi dengan perintah:
     ```bash
     ./gradlew installDebug
     ```
   - Atau klik tombol **Run 'app' (Shift + F10)** pada toolbar Android Studio.

6. **Mem-build APK Release**:
   Untuk menghasilkan file APK teroptimasi R8/ProGuard yang siap digunakan:
   ```bash
   ./gradlew assembleRelease
   ```
   *File APK keluaran dapat ditemukan di: `app/build/outputs/apk/release/Kharismart-v1.10.4-release.apk`.*

---

## 📝 6. Catatan Rilis / Pembaruan (Changelog)

### [v1.10.6] - 2026-11-20 *(Versi Rilis Saat Ini)*
- **Desain Lengkungan Cekung Bottom Navigation Bar & Floating Hero Kasir**:
  - Mengubah estetika bilah navigasi bawah (*Persistent Bottom Navigation Bar*) dengan lekukan melengkung cekung (*concave cradle notch*) di bagian tengah berbasis *C1 Cubic Bezier*.
  - Mengangkat tombol menu Kasir (*Floating POS Hero Button*) sehingga melayang anggun di atas lengkungan cekung dengan pencahayaan bayangan lembut (*ambient elevation drop shadow*) dan kontur garis pembatas (*hairline top border*).
  - Tampilan tombol Kasir yang adaptif dan kontras: gradien *Ocean Blue* menyala dengan ikon serta label tebal saat aktif, dan aksen *Sky Blue* saat berada di luar menu POS.
  - Dukungan penuh mode Gelap (*Dark Theme*) dan akselerasi grafis tanpa batasan *convex outline* pada seluruh perangkat Android.

### [v1.10.5] - 2026-11-18
- **Tampilan Dinamis Menu Barang (List & Grid 2 Kolom)**:
  - Menyediakan opsi tata letak fleksibel pada halaman Menu Barang / Inventaris antara tampilan **List vertikal ke bawah** dan **Card 2 kolom**.
  - Dilengkapi tombol toggle interaktif pada TopAppBar dan control strip header yang memudahkan pergantian tampilan dengan satu ketukan.
  - Kartu produk 2 kolom (*ProductGridItem*) yang proporsional dengan gambar produk, lencana stok mengambang (*floating stock badge*), kategori, barcode monospace, harga jual mencolok (*Ocean Blue*), informasi harga modal (khusus Admin), dan menu aksi cepat (Restock Masuk, Stock Opname, Edit Produk).
  - Pilihan tata letak tersimpan secara persisten melalui Jetpack DataStore (`inventory_layout_mode`), sehingga preferensi pengguna tetap dipertahankan saat membuka kembali aplikasi.

### [v1.10.4] - 2026-11-18
- **Optimalisasi Scanner Barcode & Eliminasi False Positive**:
  - Menghapus format `FORMAT_CODE_39` dari ML Kit untuk mencegah baris teks kecil pada kemasan produk (komposisi, tanggal kedaluwarsa, label netto, dsb.) salah terbaca sebagai barcode.
  - Membatasi pendeteksian hanya pada format barcode ritel ber-checksum wajib dan koreksi error 2D (`EAN-13`, `EAN-8`, `UPC-A`, `UPC-E`, `Code 128`, dan `QR Code`).
  - Menambahkan validasi integritas checksum Modulo-10 standar GS1 dan panjang barcode untuk menolak optical noise (< 3 karakter).
  - Mengimplementasikan filter pembatasan area pindai (Region of Interest / ROI) di tengah reticle bidik kamera dan filter konfirmasi multi-frame consecutive match (2 frame berturut-turut dalam rentang 400ms) guna mengeliminasi transient optical hallucination.
  - Pengelolaan lifecycle dan unbind resource kamera/scanner yang aman untuk mencegah memory leak.

### [v1.10.2] - 2026-11-18
- **Branding & Logo Baru**: Memperkenalkan monogram logo Kharismart (`KM`) dan tipografi ganda pada layar utama serta Store Menu.
- **Aksesibilitas Kasir**: Membuka akses menu Piutang (*Debt Ledger*) bagi peran Kasir agar dapat melayani pelunasan kasbon pelanggan langsung di meja kasir.
- **Navigasi Mulus**: Memperbaiki alur *navigation backstack* antar layar utama untuk menghindari penumpukan memori.

### [v1.8.9] - 2026-11-18
- **Penyempurnaan Tampilan**: Transisi gradien biru laut (*Ocean Blue*) ke putih yang halus pada header dashboard utama.

### [v1.8.8] - 2026-11-16
- **Sistem Audio Interaktif**: Integrasi penuh *SoundPool* dan *AudioTrack Direct PCM Synthesis* untuk efek audio kasir ritel (scan beep, penambahan/pengurangan item, dan bel transaksi berhasil).
- **Efek Visual Interaktif (VFX)**: Animasi goyang saat PIN salah (*shake error*), perayaan checkout, dan *bounce* pada tombol keranjang.
- **Pengaturan Tingkat Lanjut**: Fitur *Granular Reset* per modul database.

### [v1.8.6 - v1.8.7] - 2026-11-16
- **Tombol Kasir Hero**: Tombol aksi kasir menonjol di tengah bottom bar bergaya aplikasi dompet digital modern.
- **Halaman Menu Toko**: Layar menu mandiri yang rapi sebagai pengganti drawer samping.
- **Keamanan Data Toko**: Menjamin akun Admin utama tetap dipertahankan saat melakukan pembersihan data operasional.
- **Komponen Tanggal**: Pop-up DatePicker yang elegan dan responsif.

### [v1.8.0 - v1.8.4] - 2026-11-16
- **Skala Font Dinamis**: Penambahan slider pengaturan ukuran teks aplikasi (*GUI Font Scale*).
- **Buku Panduan & Tentang Aplikasi**: Dialog *About App* dan buku panduan pengguna terintegrasi untuk pengguna pertama kali.
- **Bottom Bar Stabil**: Bottom navigation bar bergaya WhatsApp yang persisten tanpa efek kedip animasi (*flicker-free*).

### [v1.6.0 - v1.7.6] - 2026-11-16
- **Pencetakan Struk Hardware**: Integrasi penuh pencetakan via Android PrintManager ke printer thermal Bluetooth.
- **Ekspor Laporan CSV**: Fitur ekspor histori transaksi dan buku kas ke berkas `.csv`.
- **Disaster Recovery**: Mekanisme pencadangan dan pemulihan arsip ZIP (database SQLite + foto produk) melalui Storage Access Framework (SAF).

### [v1.3.0 - v1.5.2] - 2026-11-15
- **Modul POS Cepat**: Implementasi pemindai barcode kamera Google ML Kit dan input pemindai HID fisik.
- **Atomic Checkout**: Sistem transaksi 3-arah (Tunai, QRIS, Piutang) yang aman dari kegagalan parsial dengan `RoomDatabase.withTransaction`.

### [v1.1.0 - v1.2.0] - 2026-11-15
- **Manajemen Inventaris**: Fitur CRUD Produk dan Kategori, kompresi foto internal, dan relasi ForeignKey SQLite yang ketat.

### [v1.0.0] - 2026-11-15
- **Fondasi Awal**: Setup Jetpack Compose Material 3, sistem otentikasi PIN staf dengan hashing PBKDF2, dan layar kunci (*Lock Screen*).

---

## 👥 7. Lisensi, Kontribusi & Pengembang

### Pengembang Proyek
Aplikasi ini dirancang, dikembangkan, dan dikelola oleh:
- **Pengembang**: [sr-skyura-7](https://github.com/sr-skyura-7)
- **Instagram**: [@sr.skyura_](https://www.instagram.com/sr.skyura_/)
- **Institusi**: UIN Prof. K.H. Saifuddin Zuhri (UIN Saizu)
- **Klien**: Toko Kharisma

### Panduan Kontribusi
Kontribusi pengembangan sangat diapresiasi untuk terus memajukan aplikasi ini:
1. Lakukan **Fork** pada repositori ini.
2. Buat branch fitur baru Anda (`git checkout -b feature/fitur-keren`).
3. Lakukan commit terhadap perubahan yang dibuat (`git commit -m 'feat: menambahkan fitur keren'`).
4. Pastikan semua automated unit test berhasil dilewati (`./gradlew testDebugUnitTest`).
5. Dorong branch Anda ke GitHub (`git push origin feature/fitur-keren`).
6. Ajukan **Pull Request (PR)** dengan menyertakan deskripsi perubahan secara jelas.

### Lisensi
Proyek ini dilisensikan di bawah ketentuan **[MIT License](LICENSE)**. Anda bebas menggunakan, memodifikasi, dan mendistribusikan kode ini sesuai dengan ketentuan yang berlaku.

---
<div align="center">
  <sub>Dibangun dengan sepenuh hati untuk memajukan UMKM ritel modern di Indonesia 🇮🇩</sub>
</div>
