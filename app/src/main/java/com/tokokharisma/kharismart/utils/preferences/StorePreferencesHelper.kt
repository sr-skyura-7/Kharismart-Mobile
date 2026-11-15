package com.tokokharisma.kharismart.utils.preferences

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "store_preferences")

class StorePreferencesHelper(private val context: Context) {

    private val targetKey = longPreferencesKey("monthly_revenue_target")

    val monthlyRevenueTarget: Flow<Long> = context.dataStore.data.map { preferences ->
        preferences[targetKey] ?: 10_000_000L
    }

    suspend fun setMonthlyRevenueTarget(newTarget: Long) {
        context.dataStore.edit { preferences ->
            preferences[targetKey] = newTarget
        }
    }
}
