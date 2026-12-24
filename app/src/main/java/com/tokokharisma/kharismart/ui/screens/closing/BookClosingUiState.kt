package com.tokokharisma.kharismart.ui.screens.closing

import com.tokokharisma.kharismart.domain.model.BookClosing
import com.tokokharisma.kharismart.domain.model.ClosingDifferenceStatus
import com.tokokharisma.kharismart.domain.model.DailyClosingPreview
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

enum class ClosingPinAction {
    CLOSE_DAILY,
    CLOSE_MONTHLY,
    REOPEN
}

data class BookClosingUiState(
    val selectedDate: String = todayDateString(),
    val selectedMonth: String = currentMonthString(),
    val selectedTab: Int = 0, // 0 = Harian, 1 = Bulanan, 2 = Riwayat
    val historyFilter: String? = null, // null = Semua, "daily" = Harian, "monthly" = Bulanan
    val preview: DailyClosingPreview = DailyClosingPreview(periodDate = todayDateString()),
    val monthlyPreview: DailyClosingPreview = DailyClosingPreview(periodDate = currentMonthString()),
    val existingClosing: BookClosing? = null,
    val existingMonthlyClosing: BookClosing? = null,
    val history: List<BookClosing> = emptyList(),
    val openingCashInput: String = "",
    val actualCashInput: String = "",
    val notesInput: String = "",
    val suggestedOpeningCash: Long = 0L,
    val monthlyOpeningCashInput: String = "",
    val monthlyActualCashInput: String = "",
    val monthlyNotesInput: String = "",
    val monthlySuggestedOpeningCash: Long = 0L,
    val isLoading: Boolean = true,
    val isMonthlyLoading: Boolean = true,
    val isSaving: Boolean = false,
    val showEmptyActivityDialog: Boolean = false,
    val emptyActivityPendingAction: ClosingPinAction? = null,
    val showPinDialog: Boolean = false,
    val pinAction: ClosingPinAction = ClosingPinAction.CLOSE_DAILY,
    val notesErrorMessage: String? = null,
    val monthlyNotesErrorMessage: String? = null,
    val pinErrorMessage: String? = null,
    val showReopenReasonDialog: Boolean = false,
    val reopenTargetClosing: BookClosing? = null,
    val reopenReasonInput: String = "",
    val reopenReasonError: String? = null,
    val lastSavedClosing: BookClosing? = null,
    val selectedDetailClosing: BookClosing? = null
) {
    val openingCash: Long
        get() = openingCashInput.filter { it.isDigit() }.toLongOrNull() ?: 0L

    val actualCash: Long
        get() = actualCashInput.filter { it.isDigit() }.toLongOrNull() ?: 0L

    val hasActualCashInput: Boolean
        get() = actualCashInput.any { it.isDigit() }

    val expectedCash: Long
        get() = preview.expectedCash(openingCash)

    val cashDifference: Long
        get() = actualCash - expectedCash

    val differenceStatus: ClosingDifferenceStatus
        get() = differenceOf(cashDifference)

    val isAlreadyClosed: Boolean
        get() = existingClosing?.isLocked == true

    val hasActivity: Boolean
        get() = preview.hasActivity

    val requiresNotes: Boolean
        get() = hasActualCashInput && cashDifference != 0L

    val monthlyOpeningCash: Long
        get() = monthlyOpeningCashInput.filter { it.isDigit() }.toLongOrNull() ?: 0L

    val monthlyActualCash: Long
        get() = monthlyActualCashInput.filter { it.isDigit() }.toLongOrNull() ?: 0L

    val hasMonthlyActualCashInput: Boolean
        get() = monthlyActualCashInput.any { it.isDigit() }

    val monthlyExpectedCash: Long
        get() = monthlyPreview.expectedCash(monthlyOpeningCash)

    val monthlyCashDifference: Long
        get() = monthlyActualCash - monthlyExpectedCash

    val monthlyDifferenceStatus: ClosingDifferenceStatus
        get() = differenceOf(monthlyCashDifference)

    val isMonthlyAlreadyClosed: Boolean
        get() = existingMonthlyClosing?.isLocked == true

    val monthlyHasActivity: Boolean
        get() = monthlyPreview.hasActivity

    val monthlyRequiresNotes: Boolean
        get() = hasMonthlyActualCashInput && monthlyCashDifference != 0L

    val filteredHistory: List<BookClosing>
        get() = if (historyFilter == null) history else history.filter { it.periodType == historyFilter }

    private fun differenceOf(diff: Long): ClosingDifferenceStatus = when {
        diff == 0L -> ClosingDifferenceStatus.MATCH
        diff < 0L -> ClosingDifferenceStatus.SHORTAGE
        else -> ClosingDifferenceStatus.SURPLUS
    }
}

fun todayDateString(): String {
    return SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
}

fun currentMonthString(): String {
    return SimpleDateFormat("yyyy-MM", Locale.US).format(Date())
}
