package com.tokokharisma.kharismart.domain.repository

import com.tokokharisma.kharismart.domain.model.BookClosing
import com.tokokharisma.kharismart.domain.model.DailyClosingPreview
import com.tokokharisma.kharismart.domain.model.User
import kotlinx.coroutines.flow.Flow

interface BookClosingRepository {
    fun getDailyClosingPreview(datePrefix: String): Flow<DailyClosingPreview>
    fun getMonthlyClosingPreview(monthPrefix: String): Flow<DailyClosingPreview>
    fun getClosingHistory(periodType: String? = null): Flow<List<BookClosing>>
    fun getClosingByDate(periodDate: String, periodType: String = "daily"): Flow<BookClosing?>
    suspend fun getSuggestedOpeningCash(forDate: String): Long
    suspend fun getSuggestedOpeningCashForMonth(forMonth: String): Long
    suspend fun isDateLocked(dateString: String): Boolean
    suspend fun verifyAdminPin(pin: String): User?
    suspend fun saveDailyClosing(
        periodDate: String,
        openingCash: Long,
        actualCash: Long,
        notes: String?,
        adminPin: String
    ): Result<BookClosing>
    suspend fun saveMonthlyClosing(
        periodMonth: String,
        openingCash: Long,
        actualCash: Long,
        notes: String?,
        adminPin: String
    ): Result<BookClosing>
    suspend fun reopenClosing(
        closingId: Long,
        reason: String,
        adminPin: String
    ): Result<Unit>
}
