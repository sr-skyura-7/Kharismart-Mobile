# 📱 Panduan Lengkap Import UI Kharismart Mobile ke Figma

Koleksi berkas HTML ini mencakup **100% seluruh tampilan aplikasi Kharismart Mobile** siap import ke Figma, terdiri dari:
- **13 Layar Penuh (Splash, Layar Kunci, Dashboard, POS, Menu Toko, Sub-Menu Form & Staf)**
- **8 Tampilan Pop-Up & Modal Dialog (Transaksi Sukses, Scanner Barcode, Kulakan, Stock Opname, Pelunasan Kasbon, Catat Kas, dll.)**
- **1 Lembar Komponen Interaktif / Button State Matrix (Default, Hover, Pressed, Disabled)**
- **1 Paket Layar Loading & Transisi (Skeleton Shimmer, Processing Checkout Modal, Disaster Recovery ZIP)**

---

## 📂 Struktur & Daftar Berkas Lengkap

Folder penyimpanan: [`figma_html/`](file:///D:/Documents/My/Kharismart/Kharismart%20Mobile/figma_html/)

### 🌐 Kanvas Showcase Utama
- [**`index.html`**](file:///D:/Documents/My/Kharismart/Kharismart%20Mobile/figma_html/index.html): Menampilkan **seluruh layar, pop-up dialog, status tombol, dan loading screen sekaligus** di dalam satu kanvas web presentation responsif.

---

### 📱 Bagian 1: Layar Utama, Halaman Menu, & Sub-Menu (14 Berkas)

| No | Berkas HTML | Layar / Fitur | Deskripsi |
|---|---|---|---|
| 10 | [`screens/10_splash_screen.html`](file:///D:/Documents/My/Kharismart/Kharismart%20Mobile/figma_html/screens/10_splash_screen.html) | **Splash Screen** | Logo KM monogram, teks brand "Kharismart POS", spinner, dan versi. |
| 01 | [`screens/01_lock_screen.html`](file:///D:/Documents/My/Kharismart/Kharismart%20Mobile/figma_html/screens/01_lock_screen.html) | **Layar Kunci & PIN** | Numpad sentuh 3x4, indikator 6 titik PIN, ganti kasir, dan mode monitoring. |
| 02 | [`screens/02_dashboard.html`](file:///D:/Documents/My/Kharismart/Kharismart%20Mobile/figma_html/screens/02_dashboard.html) | **Dashboard Analitik** | Ring progress target omset, hero saldo kas fisik laci, peringatan stok, dan produk terlaris. |
| 11 | [`screens/11_store_menu.html`](file:///D:/Documents/My/Kharismart/Kharismart%20Mobile/figma_html/screens/11_store_menu.html) | **Halaman Menu Toko** | Grid pusat navigasi cepat toko, profil admin aktif, status printer & database. |
| 03 | [`screens/03_pos_cashier.html`](file:///D:/Documents/My/Kharismart/Kharismart%20Mobile/figma_html/screens/03_pos_cashier.html) | **POS Kasir** | Scanner barcode, search, filter kategori, katalog produk grid, dan floating cart bar. |
| 04 | [`screens/04_pos_checkout.html`](file:///D:/Documents/My/Kharismart/Kharismart%20Mobile/figma_html/screens/04_pos_checkout.html) | **Checkout Sheet** | Rincian keranjang, metode bayar (Tunai, QRIS, Kasbon, Split), dan uang pas. |
| 05 | [`screens/05_inventory.html`](file:///D:/Documents/My/Kharismart/Kharismart%20Mobile/figma_html/screens/05_inventory.html) | **Master Inventaris** | List produk, perbandingan HPP vs Jual, badge status stok (*Aman/Menipis/Habis*). |
| 12 | [`screens/12_add_edit_product.html`](file:///D:/Documents/My/Kharismart/Kharismart%20Mobile/figma_html/screens/12_add_edit_product.html) | **Sub-Menu: Form Produk** | Upload foto produk, scanner barcode, dropdown kategori, kalkulator margin laba. |
| 06 | [`screens/06_debt_ledger.html`](file:///D:/Documents/My/Kharismart/Kharismart%20Mobile/figma_html/screens/06_debt_ledger.html) | **Buku Piutang** | Total kasbon aktif, daftar tagihan langganan, dan progress bar cicilan. |
| 07 | [`screens/07_finance.html`](file:///D:/Documents/My/Kharismart/Kharismart%20Mobile/figma_html/screens/07_finance.html) | **Buku Kas & Keuangan** | Saldo kas bersih, total masuk/keluar, dan mutasi pengeluaran operasional. |
| 08 | [`screens/08_history_receipt.html`](file:///D:/Documents/My/Kharismart/Kharismart%20Mobile/figma_html/screens/08_history_receipt.html) | **Riwayat & Struk Thermal** | Riwayat transaksi nota dan kartu preview cetak struk kasir thermal 58mm realistis. |
| 13 | [`screens/13_staff_management.html`](file:///D:/Documents/My/Kharismart/Kharismart%20Mobile/figma_html/screens/13_staff_management.html) | **Sub-Menu: Kelola Staf** | Manajemen akun kasir, pembatasan hak akses (Admin vs Kasir), dan status aktif. |
| 09 | [`screens/09_settings.html`](file:///D:/Documents/My/Kharismart/Kharismart%20Mobile/figma_html/screens/09_settings.html) | **Pengaturan Sistem** | Profil toko, target omset, printer thermal bluetooth, backup ZIP, slider font GUI. |
| 14 | [`screens/14_loading_screens.html`](file:///D:/Documents/My/Kharismart/Kharismart%20Mobile/figma_html/screens/14_loading_screens.html) | **Layar Loading & Transisi** | Berisi 3 artboard: Skeleton Shimmer Dashboard, Processing Checkout Modal, dan Disaster Recovery ZIP. |

---

### 💬 Bagian 2: Tampilan Pop-Up & Modal Dialog (8 Berkas)

Semua pop-up diletakkan di dalam: [`figma_html/screens/dialogs/`](file:///D:/Documents/My/Kharismart/Kharismart%20Mobile/figma_html/screens/dialogs/)

| No | Berkas HTML | Tampilan Pop-up | Isi & Fungsi Dialog |
|---|---|---|---|
| P1 | [`dialog_checkout_success.html`](file:///D:/Documents/My/Kharismart/Kharismart%20Mobile/figma_html/screens/dialogs/dialog_checkout_success.html) | **Checkout Sukses** | Animasi centang hijau perayaan, nominal kembalian uang tunai, tombol Cetak Struk, WhatsApp, dan Transaksi Baru. |
| P2 | [`dialog_camera_scanner.html`](file:///D:/Documents/My/Kharismart/Kharismart%20Mobile/figma_html/screens/dialogs/dialog_camera_scanner.html) | **Scanner Barcode Kamera** | Viewfinder kamera dengan kotak bidik berbingkai (corner brackets), garis laser bergerak, tombol senter, dan input manual. |
| P3 | [`dialog_restock.html`](file:///D:/Documents/My/Kharismart/Kharismart%20Mobile/figma_html/screens/dialogs/dialog_restock.html) | **Kulakan / Restock** | Tambah stok fisik, input harga modal baru (HPP), kalkulasi total biaya kulakan, dan nama supplier. |
| P4 | [`dialog_stock_opname.html`](file:///D:/Documents/My/Kharismart/Kharismart%20Mobile/figma_html/screens/dialogs/dialog_stock_opname.html) | **Stock Opname** | Koreksi stok riil, badge indikator selisih (berkurang/bertambah), dan catatan alasan (pecah/hilang). |
| P5 | [`dialog_pay_debt.html`](file:///D:/Documents/My/Kharismart/Kharismart%20Mobile/figma_html/screens/dialogs/dialog_pay_debt.html) | **Bayar Cicilan Kasbon** | Informasi sisa hutang pelanggan, tombol cepat nominal bayar (Bayar Lunas, 100k, 200k), dan sisa hutang baru. |
| P6 | [`dialog_add_finance.html`](file:///D:/Documents/My/Kharismart/Kharismart%20Mobile/figma_html/screens/dialogs/dialog_add_finance.html) | **Catat Kas Masuk/Keluar** | Tab switcher pemasukan vs pengeluaran, input uang tunai, kategori pos kas (Listrik, Gaji, Operasional, dll). |
| P7 | [`dialog_category_manage.html`](file:///D:/Documents/My/Kharismart/Kharismart%20Mobile/figma_html/screens/dialogs/dialog_category_manage.html) | **Kelola Kategori** | Daftar kategori barang aktif, tombol hapus kategori, dan form input kategori baru. |
| P8 | [`dialog_edit_target.html`](file:///D:/Documents/My/Kharismart/Kharismart%20Mobile/figma_html/screens/dialogs/dialog_edit_target.html) | **Ubah Target Omset** | Input target penjualan toko bulanan dengan chip preset cepat (15 Juta, 20 Juta, 25 Juta, 50 Juta). |

---

### 🔘 Bagian 3: Component State Matrix Kit (1 Berkas)

- Berkas: [**`screens/components/button_states_uikit.html`**](file:///D:/Documents/My/Kharismart/Kharismart%20Mobile/figma_html/screens/components/button_states_uikit.html)
- Berisi matrix lengkap 9 ragam komponen tombol dalam 4 state visual:
  1. **Default (Idle)**: Tampilan diam saat tombol belum disentuh.
  2. **Hover**: Tampilan saat kursor melayang (atau state fokus aksesibilitas).
  3. **Pressed (Active/Clicked)**: Tampilan saat jari menekan layar (warna lebih gelap/pekat, active scale 0.98, shadow tertekan).
  4. **Disabled**: Tampilan tombol saat non-aktif / data input belum valid.

Daftar 9 Komponen Tombol:
1. Primary Action Pill (Tombol Simpan / Bayar)
2. Secondary Ghost / Outline Button (Batal / Tutup)
3. Floating Action Button (FAB Tambah Produk `+`)
4. POS PIN Keypad Button (Angka PIN & Numpad Kasir)
5. Quick Cash Chip (Pilihan Nominal Uang Pas / Rp 50.000)
6. POS Product Item Card (Kartu Produk saat disentuh kasir)
7. Counter Quantity Stepper Button (`-` dan `+`)
8. Danger / Destructive Action Button (Hapus Data)
9. Segmented Tab Pill (Kategori Produk / Filter Waktu)

---

## 🚀 Cara Import ke Figma

1. **Buka Aplikasi Figma**: Buat berkas baru (*New Design File*).
2. **Jalankan Plugin**: Klik kanan kanvas > **Plugins** > pilih **"html.to.design"** (atau plugin **"Builder.io"** / **"Anima"**).
3. **Pilih Berkas HTML**:
   - Jika ingin **seluruh tampilan masuk sekaligus**, pilih file [**`figma_html/index.html`**](file:///D:/Documents/My/Kharismart/Kharismart%20Mobile/figma_html/index.html).
   - Jika ingin mengimpor komponen tombol saja, pilih [**`screens/components/button_states_uikit.html`**](file:///D:/Documents/My/Kharismart/Kharismart%20Mobile/figma_html/screens/components/button_states_uikit.html).
   - Jika ingin mengimpor layar loading saja, pilih [**`screens/14_loading_screens.html`**](file:///D:/Documents/My/Kharismart/Kharismart%20Mobile/figma_html/screens/14_loading_screens.html).
4. Klik **"Import"** — Figma akan mengonversi kode HTML dan CSS flexbox menjadi layer Frame native lengkap dengan Auto-Layout!

---

## ⚡ Panduan Membuat Prototype Interaktif di Figma

### 1. Interaksi Tombol (Micro-interaction Klik)
- Di Figma, pilih Frame Tombol `Default` dan `Pressed` dari `button_states_uikit.html`.
- Klik kanan > **Create Component Set** (akan menjadi varian `State=Default` dan `State=Pressed`).
- Masuk ke tab **Prototype**: Tarik noodle/panah dari varian `Default` ke `Pressed`.
- Pilih trigger: **"While pressing"** (atau **"On touch down"**), animasikan dengan **Smart Animate** (100ms Ease-Out).
- *Hasilnya:* Ketika dijalankan di Figma Mirror di HP, tombol akan memberikan tactile feedback responsif persis aplikasi asli saat ditekan jari!

### 2. Alur Transisi Loading (Checkout -> Loading -> Sukses)
- Dari Layar Checkout ([`04_pos_checkout.html`](file:///D:/Documents/My/Kharismart/Kharismart%20Mobile/figma_html/screens/04_pos_checkout.html)), tarik panah dari tombol **"Bayar Sekarang"** ke Artboard **Processing Checkout Modal** ([`14_loading_screens.html`](file:///D:/Documents/My/Kharismart/Kharismart%20Mobile/figma_html/screens/14_loading_screens.html)). Trigger: **On tap**.
- Dari Artboard Processing Checkout Modal, tarik panah ke Layar **Checkout Sukses** ([`dialog_checkout_success.html`](file:///D:/Documents/My/Kharismart/Kharismart%20Mobile/figma_html/screens/dialogs/dialog_checkout_success.html)). Trigger: **After delay: 1000ms**, animasi: **Instant / Dissolve**.
- *Hasilnya:* Penguji prototipe akan melihat animasi loading kalkulasi database selama 1 detik sebelum struk dan notifikasi sukses muncul!
