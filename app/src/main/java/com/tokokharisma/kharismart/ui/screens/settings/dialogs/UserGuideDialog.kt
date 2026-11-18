package com.tokokharisma.kharismart.ui.screens.settings.dialogs

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.filled.Backup
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Inventory
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tokokharisma.kharismart.ui.theme.BackgroundWhite
import com.tokokharisma.kharismart.ui.theme.BorderStroke
import com.tokokharisma.kharismart.ui.theme.OceanBluePrimary
import com.tokokharisma.kharismart.ui.theme.SkyBlueContainer
import com.tokokharisma.kharismart.ui.theme.StatusSafe
import com.tokokharisma.kharismart.ui.theme.StatusWarning
import com.tokokharisma.kharismart.ui.theme.SurfaceVariant
import com.tokokharisma.kharismart.ui.theme.SurfaceWhite
import com.tokokharisma.kharismart.ui.theme.TextPrimary
import com.tokokharisma.kharismart.ui.theme.TextSecondary

@Composable
fun UserGuideDialog(
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            Button(
                onClick = onDismiss,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = OceanBluePrimary,
                    contentColor = Color.White
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(
                    imageVector = Icons.Default.CheckCircle,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text("Saya Mengerti, Mulai Pakai", fontWeight = FontWeight.Bold, color = Color.White)
            }
        },
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(SkyBlueContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.MenuBook,
                        contentDescription = null,
                        tint = OceanBluePrimary,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        text = "Panduan Pengguna Baru",
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                    Text(
                        text = "Langkah awal mengoperasikan Kharismart POS",
                        fontSize = 11.sp,
                        color = TextSecondary
                    )
                }
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Step 1: Setelan Toko & Akun
                GuideStepCard(
                    stepNumber = "1",
                    title = "Atur Identitas Toko & Kasir",
                    icon = Icons.Default.Storefront,
                    descriptions = listOf(
                        "Buka menu Pengaturan untuk mengisi Nama Toko, Alamat, dan Pesan Footer Struk.",
                        "Atur Target Omset Bulanan untuk memantau performa penjualan di Dashboard.",
                        "Tambahkan akun staf kasir dengan hak akses terpisah agar kasir hanya melihat transaksi hari ini."
                    ),
                    tip = "Ganti PIN Admin default secara berkala untuk menjaga keamanan data toko."
                )

                // Step 2: Input Data Barang & Stok
                GuideStepCard(
                    stepNumber = "2",
                    title = "Tambah Produk & Stok Barang",
                    icon = Icons.Default.Inventory,
                    descriptions = listOf(
                        "Masuk ke menu Barang di bilah navigasi bawah, lalu tekan tombol (+) Tambah Produk.",
                        "Isi nama produk, kategori, harga jual, harga beli/modal, dan stok awal.",
                        "Untuk barcode: gunakan tombol Pindai Kamera untuk scan barcode kemasan atau tombol Acak untuk generate kode SKU otomatis.",
                        "Tentukan Stok Minimum untuk menerima peringatan otomatis saat barang hampir habis."
                    ),
                    tip = "Foto produk bisa diambil langsung via kamera HP atau galeri gambar."
                )

                // Step 3: Transaksi Kasir POS
                GuideStepCard(
                    stepNumber = "3",
                    title = "Transaksi Kasir & Cetak Struk",
                    icon = Icons.Default.ShoppingCart,
                    descriptions = listOf(
                        "Tekan tombol KASIR di tengah bilah menu bawah.",
                        "Cari produk atau scan barcode kemasan untuk memasukkannya ke keranjang.",
                        "Buka keranjang belanja untuk mengatur kuantitas (+/-), memberi diskon, atau mengubah harga khusus.",
                        "Tekan Bayar, pilih metode pembayaran (Tunai, QRIS, Transfer, atau Bon/Hutang).",
                        "Masukkan nominal uang tunai yang diterima untuk menghitung kembalian otomatis.",
                        "Tekan Cetak Struk untuk mencetak ke printer thermal bluetooth (58/80mm)."
                    ),
                    tip = "Mendukung scanner barcode USB/Bluetooth yang tersambung ke HP/Tablet."
                )

                // Step 4: Buku Kas & Pengeluaran
                GuideStepCard(
                    stepNumber = "4",
                    title = "Catat Buku Kas & Biaya Operasional",
                    icon = Icons.Default.MonetizationOn,
                    descriptions = listOf(
                        "Buka menu Buku Kas untuk mencatat setiap uang keluar (listrik, sewa, gaji, belanja toko).",
                        "Catat juga uang masuk di luar transaksi penjualan (misal setoran modal awal).",
                        "Pantau saldo kas fisik harian di Dashboard untuk mencocokkan uang di laci kasir."
                    ),
                    tip = "Rutin mencatat biaya harian agar perhitungan Laba Bersih toko Anda akurat."
                )

                // Step 5: Buku Hutang & Tempo
                GuideStepCard(
                    stepNumber = "5",
                    title = "Kelola Hutang & Piutang Pelanggan",
                    icon = Icons.Default.Payments,
                    descriptions = listOf(
                        "Jika ada pelanggan berbelanja tempo, pilih metode Hutang saat kasir checkout, atau catat manual di kartu Buku Hutang di halaman Dashboard.",
                        "Isi nama pelanggan, nomor telepon, dan tanggal jatuh tempo.",
                        "Ketika pelanggan membayar, tekan Catat Pembayaran untuk mencatat angsuran atau pelunasan."
                    ),
                    tip = "Uang pelunasan hutang akan otomatis menambah saldo kas riil toko Anda."
                )

                // Step 6: Backup & Disaster Recovery
                GuideStepCard(
                    stepNumber = "6",
                    title = "Cadangkan Data (100% Offline)",
                    icon = Icons.Default.Backup,
                    descriptions = listOf(
                        "Aplikasi berjalan 100% offline tanpa kuota internet, seluruh data tersimpan di HP Anda.",
                        "Lakukan Backup ZIP secara berkala di menu Pengaturan.",
                        "Simpan berkas cadangan (.zip) ke Flashdisk (OTG), komputer, atau Google Drive.",
                        "Jika berganti perangkat baru, gunakan tombol Restore ZIP untuk mengembalikan seluruh data toko seketika."
                    ),
                    tip = "Ekspor laporan ke format Excel/CSV juga tersedia di menu Pengaturan."
                )
            }
        },
        containerColor = SurfaceWhite,
        shape = RoundedCornerShape(20.dp)
    )
}

@Composable
private fun GuideStepCard(
    stepNumber: String,
    title: String,
    icon: ImageVector,
    descriptions: List<String>,
    tip: String? = null
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceVariant),
        border = CardDefaults.outlinedCardBorder().copy(
            brush = androidx.compose.ui.graphics.SolidColor(BorderStroke)
        )
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Surface(
                    shape = CircleShape,
                    color = OceanBluePrimary,
                    modifier = Modifier.size(24.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = stepNumber,
                            color = Color.White,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Spacer(modifier = Modifier.width(8.dp))

                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = OceanBluePrimary,
                    modifier = Modifier.size(18.dp)
                )

                Spacer(modifier = Modifier.width(6.dp))

                Text(
                    text = title,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                descriptions.forEach { desc ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.Top
                    ) {
                        Text(
                            text = "•",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = OceanBluePrimary,
                            modifier = Modifier.padding(end = 6.dp)
                        )
                        Text(
                            text = desc,
                            fontSize = 11.sp,
                            color = TextSecondary,
                            lineHeight = 16.sp,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            if (tip != null) {
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(SkyBlueContainer)
                        .padding(horizontal = 8.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "💡 Tips: $tip",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Medium,
                        color = TextPrimary,
                        lineHeight = 14.sp
                    )
                }
            }
        }
    }
}
