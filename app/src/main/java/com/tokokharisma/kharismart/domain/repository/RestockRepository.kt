package com.tokokharisma.kharismart.domain.repository

import com.tokokharisma.kharismart.domain.model.CategoryRestockAnalysis
import com.tokokharisma.kharismart.domain.model.RestockPlan
import kotlinx.coroutines.flow.Flow

interface RestockRepository {
    fun getActiveDraftPlan(): Flow<RestockPlan?>
    fun getPlanWithItems(planId: Long): Flow<RestockPlan?>
    fun getAllPlans(): Flow<List<RestockPlan>>
    suspend fun getOrCreateActiveDraftPlan(): Result<RestockPlan>
    suspend fun addProductToPlan(planId: Long, productId: Long, quantity: Int = 1): Result<Unit>
    suspend fun autoPopulateLowStock(planId: Long): Result<Int> // Mengembalikan jumlah produk yang dimasukkan
    suspend fun updatePlanItem(itemId: Long, quantity: Int, costPrice: Long, notes: String? = null): Result<Unit>
    suspend fun removePlanItem(itemId: Long): Result<Unit>
    suspend fun clearAllPlanItems(planId: Long): Result<Unit>
    suspend fun updatePlanBudgetLimit(planId: Long, budgetLimit: Long?): Result<Unit>
    suspend fun updatePlanTitleAndNotes(planId: Long, title: String, notes: String?): Result<Unit>
    suspend fun completeRestockPlan(planId: Long): Result<Unit>
    suspend fun cancelRestockPlan(planId: Long): Result<Unit>
    fun getCategoryAnalysis(planId: Long): Flow<List<CategoryRestockAnalysis>>
    fun getAvailableCash(): Flow<Long>
}
