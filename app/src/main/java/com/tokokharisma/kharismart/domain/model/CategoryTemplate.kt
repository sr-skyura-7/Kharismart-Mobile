package com.tokokharisma.kharismart.domain.model

data class CategoryTemplateGroup(
    val id: String,
    val title: String,
    val description: String,
    val categories: List<String>
)

object CategoryTemplates {

    val GROCERY = CategoryTemplateGroup(
        id = "grocery",
        title = "Toko Kelontong",
        description = "Paket lengkap sembako, makanan, minuman, dan kebutuhan rumah tangga.",
        categories = listOf(
            "Sembako & Bahan Pokok",
            "Mie & Makanan Instan",
            "Minuman",
            "Kopi, Teh & Seduhan",
            "Makanan Ringan / Snack",
            "Roti & Kue",
            "Bumbu & Kebutuhan Dapur",
            "Perawatan Tubuh",
            "Kebersihan & Rumah Tangga",
            "Produk Bayi & Ibu",
            "Obat & Kesehatan Ringan",
            "Rokok & Tembakau",
            "Gas & Galon",
            "Lain-lain"
        )
    )

    val STATIONERY = CategoryTemplateGroup(
        id = "stationery",
        title = "ATK & Fotokopi",
        description = "Alat tulis, kertas, buku, serta perlengkapan sekolah dan kantor.",
        categories = listOf(
            "Alat Tulis",
            "Kertas & Buku",
            "Tinta & Printer",
            "Map & Binder",
            "Perlengkapan Sekolah",
            "Perlengkapan Kantor"
        )
    )

    val COUNTER = CategoryTemplateGroup(
        id = "counter",
        title = "Konter & Aksesoris",
        description = "Voucher, kartu perdana, kabel charger, dan aksesoris HP.",
        categories = listOf(
            "Kartu Perdana & Voucher",
            "Kabel & Charger",
            "Audio & Headset",
            "Casing & Pelindung",
            "Baterai & Daya"
        )
    )

    val FROZEN = CategoryTemplateGroup(
        id = "frozen",
        title = "Frozen & Segar",
        description = "Produk beku, olahan daging, es krim, serta sayur dan buah.",
        categories = listOf(
            "Daging & Unggas",
            "Sosis & Nugget",
            "Sayur & Buah",
            "Es Krim",
            "Bahan Beku Lainnya"
        )
    )

    val ALL_GROUPS: List<CategoryTemplateGroup> = listOf(
        GROCERY,
        STATIONERY,
        COUNTER,
        FROZEN
    )

    /**
     * Filters out blank entries, trims whitespace, deduplicates case-insensitively,
     * and excludes names that already exist in [existingNames].
     */
    fun filterNewCategories(
        candidates: List<String>,
        existingNames: Collection<String>
    ): List<String> {
        val existingNormalized = existingNames.map { it.trim().lowercase() }.toSet()
        return candidates
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .distinctBy { it.lowercase() }
            .filterNot { it.lowercase() in existingNormalized }
    }
}
