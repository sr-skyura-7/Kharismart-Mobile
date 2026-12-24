package com.tokokharisma.kharismart.data.local

import com.tokokharisma.kharismart.data.local.dao.BookClosingDao

object PeriodLockGuard {
    suspend fun isDateLocked(bookClosingDao: BookClosingDao?, dateString: String): Boolean {
        if (bookClosingDao == null) return false
        val clean = dateString.trim()
        if (clean.length < 7) return false
        val monthDate = clean.substring(0, 7)
        val dayDate = if (clean.length >= 10) clean.substring(0, 10) else ""
        return bookClosingDao.getLockedPeriodCountForDate(dayDate, monthDate) > 0
    }

    suspend fun requireUnlocked(bookClosingDao: BookClosingDao?, dateString: String, actionLabel: String) {
        if (isDateLocked(bookClosingDao, dateString)) {
            val dateLabel = if (dateString.length >= 10) dateString.substring(0, 10) else dateString
            throw IllegalStateException(
                "Periode $dateLabel sudah ditutup dan terkunci. Tidak dapat $actionLabel sebelum Admin membuka kunci periode."
            )
        }
    }
}
