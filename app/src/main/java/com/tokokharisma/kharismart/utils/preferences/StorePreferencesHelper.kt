package com.tokokharisma.kharismart.utils.preferences

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "store_preferences")

class StorePreferencesHelper(private val context: Context) {

    private val targetKey = longPreferencesKey("monthly_revenue_target")
    private val storeNameKey = stringPreferencesKey("store_name")
    private val storeAddressKey = stringPreferencesKey("store_address")
    private val receiptFooterKey = stringPreferencesKey("receipt_footer")
    private val fontScaleKey = floatPreferencesKey("app_font_scale")
    private val displayDensityModeKey = stringPreferencesKey("display_density_mode")
    private val hideSensitiveAmountsKey = booleanPreferencesKey("hide_sensitive_amounts")
    private val sidebarCollapsedKey = booleanPreferencesKey("sidebar_collapsed")
    private val soundEffectsKey = booleanPreferencesKey("sound_effects_enabled")
    private val darkModeKey = stringPreferencesKey("dark_mode_option")
    private val inventoryLayoutModeKey = stringPreferencesKey("inventory_layout_mode")
    private val financeLayoutModeKey = stringPreferencesKey("finance_layout_mode")
    private val historyLayoutModeKey = stringPreferencesKey("history_layout_mode")
    private val debtLayoutModeKey = stringPreferencesKey("debt_layout_mode")
    private val posLayoutModeKey = stringPreferencesKey("pos_layout_mode")

    val darkModeOption: Flow<String> = context.dataStore.data.map { preferences ->
        preferences[darkModeKey] ?: "SYSTEM"
    }

    val inventoryLayoutMode: Flow<String> = context.dataStore.data.map { preferences ->
        preferences[inventoryLayoutModeKey] ?: "LIST"
    }

    val financeLayoutMode: Flow<String> = context.dataStore.data.map { preferences ->
        preferences[financeLayoutModeKey] ?: "CARD"
    }

    val historyLayoutMode: Flow<String> = context.dataStore.data.map { preferences ->
        preferences[historyLayoutModeKey] ?: "CARD"
    }

    val debtLayoutMode: Flow<String> = context.dataStore.data.map { preferences ->
        preferences[debtLayoutModeKey] ?: "CARD"
    }

    val posLayoutMode: Flow<String> = context.dataStore.data.map { preferences ->
        preferences[posLayoutModeKey] ?: "GRID"
    }

    val soundEffectsEnabled: Flow<Boolean> = context.dataStore.data.map { preferences ->
        preferences[soundEffectsKey] ?: true
    }

    val fontScale: Flow<Float> = context.dataStore.data.map { preferences ->
        preferences[fontScaleKey] ?: 1.0f
    }

    val displayDensityMode: Flow<String> = context.dataStore.data.map { preferences ->
        preferences[displayDensityModeKey] ?: "STANDARD"
    }

    val hideSensitiveAmounts: Flow<Boolean> = context.dataStore.data.map { preferences ->
        preferences[hideSensitiveAmountsKey] ?: false
    }

    val sidebarCollapsed: Flow<Boolean> = context.dataStore.data.map { preferences ->
        preferences[sidebarCollapsedKey] ?: false
    }

    val monthlyRevenueTarget: Flow<Long> = context.dataStore.data.map { preferences ->
        preferences[targetKey] ?: 10_000_000L
    }

    val storeName: Flow<String> = context.dataStore.data.map { preferences ->
        preferences[storeNameKey] ?: "TOKO KHARISMA"
    }

    val storeAddress: Flow<String> = context.dataStore.data.map { preferences ->
        preferences[storeAddressKey] ?: "Jl. Raya Kharisma • POS Kharismart"
    }

    val receiptFooter: Flow<String> = context.dataStore.data.map { preferences ->
        preferences[receiptFooterKey] ?: "Terima kasih atas kunjungan Anda"
    }

    suspend fun setMonthlyRevenueTarget(newTarget: Long) {
        context.dataStore.edit { preferences ->
            preferences[targetKey] = newTarget
        }
    }

    suspend fun setStoreName(name: String) {
        context.dataStore.edit { preferences ->
            preferences[storeNameKey] = name.trim()
        }
    }

    suspend fun setStoreAddress(address: String) {
        context.dataStore.edit { preferences ->
            preferences[storeAddressKey] = address.trim()
        }
    }

    suspend fun setReceiptFooter(footer: String) {
        context.dataStore.edit { preferences ->
            preferences[receiptFooterKey] = footer.trim()
        }
    }

    suspend fun setFontScale(scale: Float) {
        context.dataStore.edit { preferences ->
            preferences[fontScaleKey] = scale
        }
    }

    suspend fun setDisplayDensityMode(mode: String) {
        context.dataStore.edit { preferences ->
            preferences[displayDensityModeKey] = mode.uppercase().trim()
        }
    }

    suspend fun setHideSensitiveAmounts(hidden: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[hideSensitiveAmountsKey] = hidden
        }
    }

    suspend fun setSidebarCollapsed(collapsed: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[sidebarCollapsedKey] = collapsed
        }
    }

    suspend fun setSoundEffectsEnabled(enabled: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[soundEffectsKey] = enabled
        }
    }

    suspend fun setDarkModeOption(option: String) {
        context.dataStore.edit { preferences ->
            preferences[darkModeKey] = option.uppercase().trim()
        }
    }

    suspend fun setInventoryLayoutMode(mode: String) {
        context.dataStore.edit { preferences ->
            preferences[inventoryLayoutModeKey] = mode.uppercase().trim()
        }
    }

    suspend fun setFinanceLayoutMode(mode: String) {
        context.dataStore.edit { preferences ->
            preferences[financeLayoutModeKey] = mode.uppercase().trim()
        }
    }

    suspend fun setHistoryLayoutMode(mode: String) {
        context.dataStore.edit { preferences ->
            preferences[historyLayoutModeKey] = mode.uppercase().trim()
        }
    }

    suspend fun setDebtLayoutMode(mode: String) {
        context.dataStore.edit { preferences ->
            preferences[debtLayoutModeKey] = mode.uppercase().trim()
        }
    }

    suspend fun setPosLayoutMode(mode: String) {
        context.dataStore.edit { preferences ->
            preferences[posLayoutModeKey] = mode.uppercase().trim()
        }
    }

    suspend fun clearAllPreferences() {
        context.dataStore.edit { preferences ->
            preferences.clear()
        }
    }
}
