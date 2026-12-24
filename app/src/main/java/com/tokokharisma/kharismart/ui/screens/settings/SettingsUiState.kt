package com.tokokharisma.kharismart.ui.screens.settings

import com.tokokharisma.kharismart.domain.model.User
import java.io.File

enum class ResetTarget(
    val title: String,
    val subtitle: String,
    val confirmationWarning: String,
    val isTotalReset: Boolean = false
) {
    TRANSACTIONS(
        title = "Reset Riwayat Transaksi",
        subtitle = "Hapus seluruh riwayat transaksi & nota penjualan",
        confirmationWarning = "Seluruh riwayat transaksi penjualan dan rincian item transaksi akan dihapus bersih dari perangkat. Data master produk, sisa stok, kas toko, dan piutang TIDAK akan terpengaruh."
    ),
    PRODUCTS(
        title = "Reset Data Produk & Stok",
        subtitle = "Hapus seluruh katalog produk, kategori, stok, & foto",
        confirmationWarning = "Seluruh master produk, kategori, riwayat mutasi stok, rencana restock, dan foto produk akan dihapus bersih. Riwayat transaksi lama dan buku kas tetap aman."
    ),
    FINANCES(
        title = "Reset Catatan Kas & Keuangan",
        subtitle = "Hapus buku kas, arus kas masuk & pengeluaran",
        confirmationWarning = "Seluruh catatan arus kas masuk, pengeluaran kas, dan buku keuangan toko akan dihapus bersih. Data transaksi dan produk tetap aman."
    ),
    DEBTS(
        title = "Reset Buku Hutang & Piutang",
        subtitle = "Hapus daftar piutang & riwayat pembayaran tempo",
        confirmationWarning = "Seluruh catatan piutang pelanggan dan riwayat cicilan/pelunasan tempo akan dihapus bersih. Data transaksi dan produk tetap aman."
    ),
    BOOK_CLOSINGS(
        title = "Reset Riwayat Tutup Buku",
        subtitle = "Hapus seluruh arsip tutup buku harian & bulanan",
        confirmationWarning = "Seluruh riwayat dan arsip tutup buku harian maupun bulanan akan dihapus bersih sehingga semua kunci periode terbuka. Data transaksi, produk, kas, dan piutang tetap aman."
    ),
    STAFF(
        title = "Reset Akun Staf & Kasir",
        subtitle = "Hapus akun kasir tambahan (Akun Admin tetap aman)",
        confirmationWarning = "Seluruh akun staf kasir tambahan akan dihapus. Akun utama Admin tetap dipertahankan untuk keamanan login."
    ),
    STORE_PREFERENCES(
        title = "Reset Setelan Profil Toko",
        subtitle = "Kembalikan nama toko, alamat, struk & target ke default",
        confirmationWarning = "Nama toko, alamat, catatan footer struk, dan target omzet bulanan akan dikembalikan ke nilai awal default pabrik."
    ),
    FACTORY_RESET(
        title = "Kembalikan ke Setelan Pabrik (Reset Total)",
        subtitle = "Reset seluruh data operasional toko (Akun Admin aman)",
        confirmationWarning = "PERINGATAN TOTAL: Seluruh data toko, produk, transaksi penjualan, catatan piutang, buku kas, riwayat tutup buku, foto produk, dan staf kasir akan dihapus bersih. Akun utama Admin tetap dipertahankan.",
        isTotalReset = true
    )
}

data class SettingsUiState(
    val storeName: String = "TOKO KHARISMA",
    val storeAddress: String = "Jl. Raya Kharisma • POS Kharismart",
    val receiptFooter: String = "Terima kasih atas kunjungan Anda",
    val monthlyRevenueTarget: Long = 10_000_000L,
    val fontScale: Float = 1.0f,
    val soundEffectsEnabled: Boolean = true,
    val darkModeOption: String = "SYSTEM",
    val staffList: List<User> = emptyList(),
    val isLoading: Boolean = false,
    val showAddStaffDialog: Boolean = false,
    val staffForPinReset: User? = null,
    val staffToDeactivate: User? = null,
    val staffToDelete: User? = null,
    val isBackingUp: Boolean = false,
    val isRestoring: Boolean = false,
    val backupFileReady: File? = null,
    val showFactoryResetDialog: Boolean = false,
    val isFactoryResetting: Boolean = false,
    val resetTargetToConfirm: ResetTarget? = null,
    val isResettingModule: Boolean = false,
    val successMessage: String? = null,
    val errorMessage: String? = null
)
