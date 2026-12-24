package com.tokokharisma.kharismart.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AcUnit
import androidx.compose.material.icons.filled.BakeryDining
import androidx.compose.material.icons.filled.BatteryChargingFull
import androidx.compose.material.icons.filled.Cable
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.ChildCare
import androidx.compose.material.icons.filled.CleaningServices
import androidx.compose.material.icons.filled.Coffee
import androidx.compose.material.icons.filled.Cookie
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material.icons.filled.Icecream
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.KebabDining
import androidx.compose.material.icons.filled.Kitchen
import androidx.compose.material.icons.filled.LocalDrink
import androidx.compose.material.icons.filled.Medication
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.PropaneTank
import androidx.compose.material.icons.filled.RamenDining
import androidx.compose.material.icons.filled.RiceBowl
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.SetMeal
import androidx.compose.material.icons.filled.SimCard
import androidx.compose.material.icons.filled.SmokingRooms
import androidx.compose.material.icons.filled.Spa
import androidx.compose.material.icons.filled.Work
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import com.tokokharisma.kharismart.domain.model.Category
import com.tokokharisma.kharismart.ui.theme.LocalIsDarkTheme

@Immutable
data class CategoryVisual(
    val icon: ImageVector,
    val container: Color,
    val accent: Color,
    val groupOrder: Int = 99
)

private enum class CategoryPalette(
    val groupOrder: Int,
    val containerLight: Color,
    val accentLight: Color,
    val containerDark: Color,
    val accentDark: Color
) {
    // Makanan, sembako, dapur, roti, snack
    FOOD(
        groupOrder = 0,
        containerLight = Color(0xFFFEF3C7),
        accentLight = Color(0xFFB45309),
        containerDark = Color(0xFF3B280D),
        accentDark = Color(0xFFFBBF24)
    ),
    // Minuman, kopi, teh
    DRINK(
        groupOrder = 1,
        containerLight = Color(0xFFE0F2FE),
        accentLight = Color(0xFF0369A1),
        containerDark = Color(0xFF0E2F44),
        accentDark = Color(0xFF38BDF8)
    ),
    // Perawatan tubuh, kebersihan, bayi
    CARE(
        groupOrder = 2,
        containerLight = Color(0xFFCCFBF1),
        accentLight = Color(0xFF0F766E),
        containerDark = Color(0xFF133432),
        accentDark = Color(0xFF2DD4BF)
    ),
    // Obat, kesehatan, sayur & buah
    HEALTH_FRESH(
        groupOrder = 3,
        containerLight = Color(0xFFDCFCE7),
        accentLight = Color(0xFF15803D),
        containerDark = Color(0xFF13301E),
        accentDark = Color(0xFF4ADE80)
    ),
    // Frozen / es krim / bahan beku
    FROZEN(
        groupOrder = 4,
        containerLight = Color(0xFFCFFAFE),
        accentLight = Color(0xFF0E7490),
        containerDark = Color(0xFF0F313B),
        accentDark = Color(0xFF22D3EE)
    ),
    // Rokok, gas & galon, daging/olahan
    ALERT_WARM(
        groupOrder = 5,
        containerLight = Color(0xFFFFE4E6),
        accentLight = Color(0xFFBE123C),
        containerDark = Color(0xFF3B1520),
        accentDark = Color(0xFFFB7185)
    ),
    // ATK & Fotokopi
    STATIONERY(
        groupOrder = 6,
        containerLight = Color(0xFFE0E7FF),
        accentLight = Color(0xFF4338CA),
        containerDark = Color(0xFF1E2547),
        accentDark = Color(0xFFA5B4FC)
    ),
    // Konter & Aksesoris
    COUNTER(
        groupOrder = 7,
        containerLight = Color(0xFFF3E8FF),
        accentLight = Color(0xFF7E22CE),
        containerDark = Color(0xFF2E1D42),
        accentDark = Color(0xFFC084FC)
    ),
    // Lain-lain / fallback
    NEUTRAL(
        groupOrder = 8,
        containerLight = Color(0xFFF1F5F9),
        accentLight = Color(0xFF475569),
        containerDark = Color(0xFF293548),
        accentDark = Color(0xFF94A3B8)
    );

    fun toVisual(icon: ImageVector, isDark: Boolean): CategoryVisual = CategoryVisual(
        icon = icon,
        container = if (isDark) containerDark else containerLight,
        accent = if (isDark) accentDark else accentLight,
        groupOrder = groupOrder
    )
}

fun List<Category>.sortedByGroup(): List<Category> {
    return this.sortedWith(
        compareBy<Category> { getCategoryVisual(it.name, isDark = false).groupOrder }
            .thenBy { it.name.trim().lowercase() }
    )
}

@Composable
fun rememberCategoryVisual(categoryName: String): CategoryVisual {
    return getCategoryVisual(categoryName, LocalIsDarkTheme.current)
}

fun getCategoryVisual(categoryName: String, isDark: Boolean): CategoryVisual {
    val n = categoryName.trim().lowercase()
    val words = n.split(Regex("[^a-z0-9]+")).filter { it.isNotBlank() }.toSet()

    fun pick(icon: ImageVector, palette: CategoryPalette) = palette.toVisual(icon, isDark)
    fun hasWord(vararg tokens: String): Boolean = tokens.any { token ->
        if (token.contains(' ')) n.contains(token) else token in words
    }

    // 1. Exact match for all 30 preset categories (guaranteed unique icons)
    val exact = when (n) {
        // Toko Kelontong
        "sembako & bahan pokok" -> pick(Icons.Default.RiceBowl, CategoryPalette.FOOD)
        "mie & makanan instan" -> pick(Icons.Default.RamenDining, CategoryPalette.FOOD)
        "minuman" -> pick(Icons.Default.LocalDrink, CategoryPalette.DRINK)
        "kopi, teh & seduhan" -> pick(Icons.Default.Coffee, CategoryPalette.DRINK)
        "makanan ringan / snack" -> pick(Icons.Default.Cookie, CategoryPalette.FOOD)
        "roti & kue" -> pick(Icons.Default.BakeryDining, CategoryPalette.FOOD)
        "bumbu & kebutuhan dapur" -> pick(Icons.Default.Kitchen, CategoryPalette.FOOD)
        "perawatan tubuh" -> pick(Icons.Default.Spa, CategoryPalette.CARE)
        "kebersihan & rumah tangga" -> pick(Icons.Default.CleaningServices, CategoryPalette.CARE)
        "produk bayi & ibu" -> pick(Icons.Default.ChildCare, CategoryPalette.CARE)
        "obat & kesehatan ringan" -> pick(Icons.Default.Medication, CategoryPalette.HEALTH_FRESH)
        "rokok & tembakau" -> pick(Icons.Default.SmokingRooms, CategoryPalette.ALERT_WARM)
        "gas & galon" -> pick(Icons.Default.PropaneTank, CategoryPalette.ALERT_WARM)
        "lain-lain" -> pick(Icons.Default.Inventory2, CategoryPalette.NEUTRAL)

        // ATK & Fotokopi
        "alat tulis" -> pick(Icons.Default.Edit, CategoryPalette.STATIONERY)
        "kertas & buku" -> pick(Icons.Default.Description, CategoryPalette.STATIONERY)
        "tinta & printer" -> pick(Icons.Default.Print, CategoryPalette.STATIONERY)
        "map & binder" -> pick(Icons.Default.Folder, CategoryPalette.STATIONERY)
        "perlengkapan sekolah" -> pick(Icons.Default.School, CategoryPalette.STATIONERY)
        "perlengkapan kantor" -> pick(Icons.Default.Work, CategoryPalette.STATIONERY)

        // Konter & Aksesoris
        "kartu perdana & voucher" -> pick(Icons.Default.SimCard, CategoryPalette.COUNTER)
        "kabel & charger" -> pick(Icons.Default.Cable, CategoryPalette.COUNTER)
        "audio & headset" -> pick(Icons.Default.Headphones, CategoryPalette.COUNTER)
        "casing & pelindung" -> pick(Icons.Default.PhoneAndroid, CategoryPalette.COUNTER)
        "baterai & daya" -> pick(Icons.Default.BatteryChargingFull, CategoryPalette.COUNTER)

        // Frozen & Segar
        "daging & unggas" -> pick(Icons.Default.SetMeal, CategoryPalette.ALERT_WARM)
        "sosis & nugget" -> pick(Icons.Default.KebabDining, CategoryPalette.FROZEN)
        "sayur & buah" -> pick(Icons.Default.Eco, CategoryPalette.HEALTH_FRESH)
        "es krim" -> pick(Icons.Default.Icecream, CategoryPalette.FROZEN)
        "bahan beku lainnya" -> pick(Icons.Default.AcUnit, CategoryPalette.FROZEN)
        else -> null
    }
    if (exact != null) return exact

    // 2. Word-boundary keyword matching for custom categories (avoids substring traps
    //    like "gas" in "unggas", "pel" in "pelindung", "tas" in "kertas", etc.)
    return when {
        hasWord("obat", "kesehatan", "vitamin", "apotek", "herbal", "jamu", "p3k", "masker") ->
            pick(Icons.Default.Medication, CategoryPalette.HEALTH_FRESH)
        hasWord("daging", "unggas", "ayam", "sapi", "ikan", "seafood", "udang") ->
            pick(Icons.Default.SetMeal, CategoryPalette.ALERT_WARM)
        hasWord("sosis", "nugget", "bakso", "siomay", "dimsum", "frozen food") ->
            pick(Icons.Default.KebabDining, CategoryPalette.FROZEN)
        hasWord("es krim", "ice cream", "gelato") ->
            pick(Icons.Default.Icecream, CategoryPalette.FROZEN)
        hasWord("beku", "frozen", "es batu") ->
            pick(Icons.Default.AcUnit, CategoryPalette.FROZEN)
        hasWord("sayur", "buah", "segar", "fresh", "organik") ->
            pick(Icons.Default.Eco, CategoryPalette.HEALTH_FRESH)

        hasWord("sembako", "bahan pokok", "beras", "gula", "minyak", "tepung", "telur") ->
            pick(Icons.Default.RiceBowl, CategoryPalette.FOOD)
        hasWord("mie", "mi", "instan", "indomie", "ramen", "bihun", "soun", "pasta") ->
            pick(Icons.Default.RamenDining, CategoryPalette.FOOD)
        hasWord("kopi", "teh", "seduh", "seduhan", "sachet", "cappuccino", "matcha") ->
            pick(Icons.Default.Coffee, CategoryPalette.DRINK)
        hasWord("minuman", "minum", "susu", "jus", "sirup", "soda", "air mineral") ->
            pick(Icons.Default.LocalDrink, CategoryPalette.DRINK)
        hasWord("makanan ringan", "snack", "keripik", "biskuit", "permen", "coklat", "cokelat", "kacang", "wafer", "jajan", "jajanan") ->
            pick(Icons.Default.Cookie, CategoryPalette.FOOD)
        hasWord("roti", "kue", "bakery", "cake", "bolu", "donat") ->
            pick(Icons.Default.BakeryDining, CategoryPalette.FOOD)
        hasWord("bumbu", "dapur", "kecap", "saus", "saos", "sambal", "penyedap", "garam", "lada", "rempah") ->
            pick(Icons.Default.Kitchen, CategoryPalette.FOOD)

        hasWord("perawatan", "tubuh", "sabun", "sampo", "shampoo", "odol", "pasta gigi", "skincare", "lotion", "parfum", "kosmetik") ->
            pick(Icons.Default.Spa, CategoryPalette.CARE)
        hasWord("bayi", "ibu", "popok", "diaper", "bedak bayi", "baby") ->
            pick(Icons.Default.ChildCare, CategoryPalette.CARE)
        hasWord("kebersihan", "rumah tangga", "deterjen", "pewangi", "pel", "tisu", "tissue", "cuci", "sapu", "sikat") ->
            pick(Icons.Default.CleaningServices, CategoryPalette.CARE)

        hasWord("rokok", "tembakau", "korek", "vape", "liquid") ->
            pick(Icons.Default.SmokingRooms, CategoryPalette.ALERT_WARM)
        hasWord("gas", "galon", "lpg", "elpiji", "tabung") ->
            pick(Icons.Default.PropaneTank, CategoryPalette.ALERT_WARM)

        hasWord("alat tulis", "pulpen", "pena", "pensil", "spidol", "penghapus", "penggaris") ->
            pick(Icons.Default.Edit, CategoryPalette.STATIONERY)
        hasWord("kertas", "buku", "hvs", "folio", "notebook", "amplop") ->
            pick(Icons.Default.Description, CategoryPalette.STATIONERY)
        hasWord("tinta", "printer", "fotokopi", "toner", "cartridge") ->
            pick(Icons.Default.Print, CategoryPalette.STATIONERY)
        hasWord("map", "binder", "ordner", "stopmap", "file", "arsip") ->
            pick(Icons.Default.Folder, CategoryPalette.STATIONERY)
        hasWord("sekolah", "seragam", "tas", "krayon") ->
            pick(Icons.Default.School, CategoryPalette.STATIONERY)
        hasWord("kantor", "staples", "klip", "lakban", "isolasi", "lem") ->
            pick(Icons.Default.Work, CategoryPalette.STATIONERY)

        hasWord("perdana", "voucher", "pulsa", "kuota", "sim", "paket data") ->
            pick(Icons.Default.SimCard, CategoryPalette.COUNTER)
        hasWord("kabel", "charger", "adaptor", "usb", "type-c") ->
            pick(Icons.Default.Cable, CategoryPalette.COUNTER)
        hasWord("audio", "headset", "earphone", "speaker", "tws", "headphone") ->
            pick(Icons.Default.Headphones, CategoryPalette.COUNTER)
        hasWord("casing", "pelindung", "tempered", "case", "softcase", "hp", "aksesoris") ->
            pick(Icons.Default.PhoneAndroid, CategoryPalette.COUNTER)
        hasWord("baterai", "daya", "powerbank", "batre", "aki") ->
            pick(Icons.Default.BatteryChargingFull, CategoryPalette.COUNTER)

        hasWord("lain-lain", "lainnya", "umum", "serba-serbi") ->
            pick(Icons.Default.Inventory2, CategoryPalette.NEUTRAL)

        else -> pick(Icons.Default.Category, CategoryPalette.NEUTRAL)
    }
}

private fun String.containsAny(vararg keywords: String): Boolean {
    return keywords.any { this.contains(it) }
}
