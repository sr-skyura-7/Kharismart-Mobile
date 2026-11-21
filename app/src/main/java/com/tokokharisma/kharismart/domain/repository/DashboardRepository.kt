package com.tokokharisma.kharismart.domain.repository

import com.tokokharisma.kharismart.domain.model.CategoryRevenueAnalytics
import com.tokokharisma.kharismart.domain.model.DashboardOverview
import com.tokokharisma.kharismart.domain.model.Product
import kotlinx.coroutines.flow.Flow

interface DashboardRepository {
    fun getDashboardOverview(): Flow<DashboardOverview>
    fun getLowStockProducts(): Flow<List<Product>>
    suspend fun updateMonthlyRevenueTarget(newTarget: Long)
    fun getMonthlyRevenueTarget(): Flow<Long>
    fun getCategoryRevenueAnalytics(startDate: String?, endDate: String?): Flow<List<CategoryRevenueAnalytics>>
}
