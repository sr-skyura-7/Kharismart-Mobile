package com.tokokharisma.kharismart.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.tokokharisma.kharismart.data.local.entity.BookClosingEntity
import com.tokokharisma.kharismart.data.local.entity.BookClosingWithUser
import kotlinx.coroutines.flow.Flow

@Dao
interface BookClosingDao {

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertClosing(closing: BookClosingEntity): Long

    @Update
    suspend fun updateClosing(closing: BookClosingEntity): Int

    @Transaction
    @Query("SELECT * FROM book_closings ORDER BY period_date DESC, closing_id DESC")
    fun getAllClosings(): Flow<List<BookClosingWithUser>>

    @Transaction
    @Query("SELECT * FROM book_closings WHERE period_type = :periodType ORDER BY period_date DESC, closing_id DESC")
    fun getClosingsByType(periodType: String): Flow<List<BookClosingWithUser>>

    @Transaction
    @Query("SELECT * FROM book_closings WHERE period_type = :periodType AND period_date = :periodDate LIMIT 1")
    fun getClosingByPeriod(periodType: String, periodDate: String): Flow<BookClosingWithUser?>

    @Query("SELECT * FROM book_closings WHERE period_type = :periodType AND period_date = :periodDate LIMIT 1")
    suspend fun getClosingByPeriodDirect(periodType: String, periodDate: String): BookClosingEntity?

    @Query("""
        SELECT * FROM book_closings
        WHERE period_type = 'daily' AND status = 'closed' AND period_date < :beforeDate
        ORDER BY period_date DESC, closing_id DESC
        LIMIT 1
    """)
    suspend fun getPreviousDailyClosing(beforeDate: String): BookClosingEntity?

    @Query("""
        SELECT * FROM book_closings
        WHERE period_type = 'daily' AND status = 'closed'
        ORDER BY period_date DESC, closing_id DESC
        LIMIT 1
    """)
    suspend fun getLatestDailyClosing(): BookClosingEntity?

    @Query("""
        SELECT * FROM book_closings
        WHERE period_type = 'monthly' AND status = 'closed' AND period_date < :beforeMonth
        ORDER BY period_date DESC, closing_id DESC
        LIMIT 1
    """)
    suspend fun getPreviousMonthlyClosing(beforeMonth: String): BookClosingEntity?

    @Query("""
        SELECT COUNT(*) FROM book_closings
        WHERE status = 'closed'
          AND ((period_type = 'daily' AND period_date = :dayDate)
            OR (period_type = 'monthly' AND period_date = :monthDate))
    """)
    suspend fun getLockedPeriodCountForDate(dayDate: String, monthDate: String): Int

    @Query("""
        SELECT COUNT(*) FROM book_closings
        WHERE period_type = 'daily' AND status = 'closed' AND period_date LIKE :monthPrefix || '%'
    """)
    fun getClosedDailyCountInMonth(monthPrefix: String): Flow<Int>

    @Query("UPDATE book_closings SET status = 'reopened', reopened_reason = :reason WHERE closing_id = :closingId")
    suspend fun reopenClosing(closingId: Long, reason: String): Int
}
