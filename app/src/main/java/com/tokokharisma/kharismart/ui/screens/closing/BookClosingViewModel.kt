package com.tokokharisma.kharismart.ui.screens.closing

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tokokharisma.kharismart.domain.model.BookClosing
import com.tokokharisma.kharismart.domain.repository.BookClosingRepository
import com.tokokharisma.kharismart.utils.audio.SoundEffectHelper
import com.tokokharisma.kharismart.utils.notification.KharismartNotificationManager
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.Calendar
import java.util.Locale

class BookClosingViewModel(
    private val bookClosingRepository: BookClosingRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(BookClosingUiState())
    val uiState: StateFlow<BookClosingUiState> = _uiState.asStateFlow()

    private var previewJob: Job? = null
    private var existingClosingJob: Job? = null
    private var monthlyPreviewJob: Job? = null
    private var existingMonthlyClosingJob: Job? = null

    init {
        observeHistory()
        selectDate(_uiState.value.selectedDate)
        selectMonth(_uiState.value.selectedMonth)
    }

    private fun observeHistory() {
        viewModelScope.launch {
            bookClosingRepository.getClosingHistory(null).collect { list ->
                _uiState.update { state ->
                    val refreshedDetail = state.selectedDetailClosing?.let { detail ->
                        list.firstOrNull { it.closingId == detail.closingId } ?: detail
                    }
                    state.copy(history = list, selectedDetailClosing = refreshedDetail)
                }
            }
        }
    }

    fun selectTab(tabIndex: Int) {
        _uiState.update { it.copy(selectedTab = tabIndex) }
    }

    fun selectHistoryFilter(filter: String?) {
        _uiState.update { it.copy(historyFilter = filter) }
    }

    fun selectDate(datePrefix: String) {
        if (datePrefix.isBlank()) return
        previewJob?.cancel()
        existingClosingJob?.cancel()

        _uiState.update {
            it.copy(
                selectedDate = datePrefix,
                isLoading = true,
                actualCashInput = "",
                notesInput = "",
                notesErrorMessage = null,
                showEmptyActivityDialog = false,
                pinErrorMessage = null
            )
        }

        viewModelScope.launch {
            val suggested = bookClosingRepository.getSuggestedOpeningCash(datePrefix)
            _uiState.update { state ->
                state.copy(
                    suggestedOpeningCash = suggested,
                    openingCashInput = if (suggested > 0L) suggested.toString() else ""
                )
            }
        }

        previewJob = viewModelScope.launch {
            bookClosingRepository.getDailyClosingPreview(datePrefix).collect { preview ->
                _uiState.update {
                    it.copy(preview = preview, isLoading = false)
                }
            }
        }

        existingClosingJob = viewModelScope.launch {
            bookClosingRepository.getClosingByDate(datePrefix, "daily").collect { existing ->
                _uiState.update { it.copy(existingClosing = existing) }
            }
        }
    }

    fun shiftMonth(delta: Int) {
        val parts = _uiState.value.selectedMonth.split("-")
        if (parts.size != 2) return
        val year = parts[0].toIntOrNull() ?: return
        val month = parts[1].toIntOrNull() ?: return
        val cal = Calendar.getInstance().apply {
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, month - 1)
            set(Calendar.DAY_OF_MONTH, 1)
            add(Calendar.MONTH, delta)
        }
        val next = String.format(Locale.US, "%04d-%02d", cal.get(Calendar.YEAR), cal.get(Calendar.MONTH) + 1)
        selectMonth(next)
    }

    fun selectMonth(monthPrefix: String) {
        if (monthPrefix.isBlank()) return
        monthlyPreviewJob?.cancel()
        existingMonthlyClosingJob?.cancel()

        _uiState.update {
            it.copy(
                selectedMonth = monthPrefix,
                isMonthlyLoading = true,
                monthlyActualCashInput = "",
                monthlyNotesInput = "",
                monthlyNotesErrorMessage = null,
                showEmptyActivityDialog = false,
                pinErrorMessage = null
            )
        }

        viewModelScope.launch {
            val suggested = bookClosingRepository.getSuggestedOpeningCashForMonth(monthPrefix)
            _uiState.update { state ->
                state.copy(
                    monthlySuggestedOpeningCash = suggested,
                    monthlyOpeningCashInput = if (suggested > 0L) suggested.toString() else ""
                )
            }
        }

        monthlyPreviewJob = viewModelScope.launch {
            bookClosingRepository.getMonthlyClosingPreview(monthPrefix).collect { preview ->
                _uiState.update {
                    it.copy(monthlyPreview = preview, isMonthlyLoading = false)
                }
            }
        }

        existingMonthlyClosingJob = viewModelScope.launch {
            bookClosingRepository.getClosingByDate(monthPrefix, "monthly").collect { existing ->
                _uiState.update { it.copy(existingMonthlyClosing = existing) }
            }
        }
    }

    fun onOpeningCashChange(raw: String) {
        _uiState.update { it.copy(openingCashInput = raw.filter { ch -> ch.isDigit() }) }
    }

    fun onActualCashChange(raw: String) {
        _uiState.update { it.copy(actualCashInput = raw.filter { ch -> ch.isDigit() }, notesErrorMessage = null) }
    }

    fun fillActualCashWithExpected() {
        val expected = _uiState.value.expectedCash.coerceAtLeast(0L)
        _uiState.update { it.copy(actualCashInput = expected.toString(), notesErrorMessage = null) }
    }

    fun onNotesChange(notes: String) {
        _uiState.update { it.copy(notesInput = notes, notesErrorMessage = null) }
    }

    fun onMonthlyOpeningCashChange(raw: String) {
        _uiState.update { it.copy(monthlyOpeningCashInput = raw.filter { ch -> ch.isDigit() }) }
    }

    fun onMonthlyActualCashChange(raw: String) {
        _uiState.update {
            it.copy(
                monthlyActualCashInput = raw.filter { ch -> ch.isDigit() },
                monthlyNotesErrorMessage = null
            )
        }
    }

    fun fillMonthlyActualCashWithExpected() {
        val expected = _uiState.value.monthlyExpectedCash.coerceAtLeast(0L)
        _uiState.update {
            it.copy(
                monthlyActualCashInput = expected.toString(),
                monthlyNotesErrorMessage = null
            )
        }
    }

    fun onMonthlyNotesChange(notes: String) {
        _uiState.update { it.copy(monthlyNotesInput = notes, monthlyNotesErrorMessage = null) }
    }

    fun requestCloseBook() {
        val state = _uiState.value
        if (state.isAlreadyClosed) {
            KharismartNotificationManager.showInfo("Buku tanggal ${state.selectedDate} sudah ditutup & terkunci")
            return
        }
        if (!state.hasActualCashInput) {
            SoundEffectHelper.playErrorAlert()
            KharismartNotificationManager.showError("Isi jumlah uang tunai fisik di laci terlebih dahulu")
            return
        }
        if (state.cashDifference != 0L && state.notesInput.trim().isEmpty()) {
            SoundEffectHelper.playErrorAlert()
            _uiState.update { it.copy(notesErrorMessage = "Wajib diisi karena ada selisih kas") }
            KharismartNotificationManager.showError("Isi alasan selisih kas di kolom Catatan terlebih dahulu")
            return
        }
        if (!state.hasActivity) {
            _uiState.update {
                it.copy(
                    showEmptyActivityDialog = true,
                    emptyActivityPendingAction = ClosingPinAction.CLOSE_DAILY
                )
            }
            return
        }
        _uiState.update {
            it.copy(
                showPinDialog = true,
                pinAction = ClosingPinAction.CLOSE_DAILY,
                pinErrorMessage = null
            )
        }
    }

    fun requestCloseMonthlyBook() {
        val state = _uiState.value
        if (state.isMonthlyAlreadyClosed) {
            KharismartNotificationManager.showInfo("Buku bulan ${state.selectedMonth} sudah ditutup & terkunci")
            return
        }
        if (!state.hasMonthlyActualCashInput) {
            SoundEffectHelper.playErrorAlert()
            KharismartNotificationManager.showError("Isi jumlah kas tunai akhir bulan terlebih dahulu")
            return
        }
        if (state.monthlyCashDifference != 0L && state.monthlyNotesInput.trim().isEmpty()) {
            SoundEffectHelper.playErrorAlert()
            _uiState.update { it.copy(monthlyNotesErrorMessage = "Wajib diisi karena ada selisih kas") }
            KharismartNotificationManager.showError("Isi alasan selisih kas di kolom Catatan terlebih dahulu")
            return
        }
        if (!state.monthlyHasActivity) {
            _uiState.update {
                it.copy(
                    showEmptyActivityDialog = true,
                    emptyActivityPendingAction = ClosingPinAction.CLOSE_MONTHLY
                )
            }
            return
        }
        _uiState.update {
            it.copy(
                showPinDialog = true,
                pinAction = ClosingPinAction.CLOSE_MONTHLY,
                pinErrorMessage = null
            )
        }
    }

    fun requestReopenClosing(closing: BookClosing) {
        _uiState.update {
            it.copy(
                showReopenReasonDialog = true,
                reopenTargetClosing = closing,
                reopenReasonInput = "",
                reopenReasonError = null
            )
        }
    }

    fun onReopenReasonChange(reason: String) {
        _uiState.update { it.copy(reopenReasonInput = reason, reopenReasonError = null) }
    }

    fun dismissReopenReasonDialog() {
        _uiState.update {
            it.copy(
                showReopenReasonDialog = false,
                reopenTargetClosing = null,
                reopenReasonInput = "",
                reopenReasonError = null
            )
        }
    }

    fun submitReopenReason() {
        val state = _uiState.value
        if (state.reopenReasonInput.trim().isEmpty()) {
            SoundEffectHelper.playErrorAlert()
            _uiState.update { it.copy(reopenReasonError = "Alasan pembukaan kunci wajib diisi") }
            return
        }
        _uiState.update {
            it.copy(
                showReopenReasonDialog = false,
                showPinDialog = true,
                pinAction = ClosingPinAction.REOPEN,
                pinErrorMessage = null
            )
        }
    }

    fun dismissEmptyActivityDialog() {
        _uiState.update { it.copy(showEmptyActivityDialog = false, emptyActivityPendingAction = null) }
    }

    fun confirmProceedEmptyActivity() {
        val action = _uiState.value.emptyActivityPendingAction ?: ClosingPinAction.CLOSE_DAILY
        _uiState.update {
            it.copy(
                showEmptyActivityDialog = false,
                emptyActivityPendingAction = null,
                showPinDialog = true,
                pinAction = action,
                pinErrorMessage = null
            )
        }
    }

    fun dismissPinDialog() {
        _uiState.update { it.copy(showPinDialog = false, pinErrorMessage = null) }
    }

    fun clearPinError() {
        _uiState.update { it.copy(pinErrorMessage = null) }
    }

    fun confirmClosingWithAdminPin(pin: String) {
        val state = _uiState.value
        if (pin.length < 4) {
            _uiState.update { it.copy(pinErrorMessage = "PIN Admin minimal 4 digit") }
            SoundEffectHelper.playAccessDenied()
            return
        }

        when (state.pinAction) {
            ClosingPinAction.CLOSE_DAILY -> {
                viewModelScope.launch {
                    _uiState.update { it.copy(isSaving = true, pinErrorMessage = null) }
                    val result = bookClosingRepository.saveDailyClosing(
                        periodDate = state.selectedDate,
                        openingCash = state.openingCash,
                        actualCash = state.actualCash,
                        notes = state.notesInput,
                        adminPin = pin
                    )
                    handleClosingResult(result, "Tutup buku harian")
                }
            }
            ClosingPinAction.CLOSE_MONTHLY -> {
                viewModelScope.launch {
                    _uiState.update { it.copy(isSaving = true, pinErrorMessage = null) }
                    val result = bookClosingRepository.saveMonthlyClosing(
                        periodMonth = state.selectedMonth,
                        openingCash = state.monthlyOpeningCash,
                        actualCash = state.monthlyActualCash,
                        notes = state.monthlyNotesInput,
                        adminPin = pin
                    )
                    handleClosingResult(result, "Tutup buku bulanan")
                }
            }
            ClosingPinAction.REOPEN -> {
                val target = state.reopenTargetClosing ?: return
                viewModelScope.launch {
                    _uiState.update { it.copy(isSaving = true, pinErrorMessage = null) }
                    val result = bookClosingRepository.reopenClosing(
                        closingId = target.closingId,
                        reason = state.reopenReasonInput,
                        adminPin = pin
                    )
                    result.onSuccess {
                        SoundEffectHelper.playSuccessChime()
                        _uiState.update {
                            it.copy(
                                isSaving = false,
                                showPinDialog = false,
                                pinErrorMessage = null,
                                reopenTargetClosing = null,
                                reopenReasonInput = "",
                                selectedDetailClosing = null
                            )
                        }
                        KharismartNotificationManager.showSuccess(
                            "Kunci periode ${target.periodDate} berhasil dibuka ulang"
                        )
                    }.onFailure { err ->
                        SoundEffectHelper.playAccessDenied()
                        _uiState.update {
                            it.copy(
                                isSaving = false,
                                pinErrorMessage = err.message ?: "Gagal membuka kunci periode"
                            )
                        }
                    }
                }
            }
        }
    }

    private fun handleClosingResult(result: Result<BookClosing>, label: String) {
        result.onSuccess { saved ->
            SoundEffectHelper.playSuccessChime()
            _uiState.update {
                it.copy(
                    isSaving = false,
                    showPinDialog = false,
                    pinErrorMessage = null,
                    lastSavedClosing = saved,
                    selectedDetailClosing = saved
                )
            }
            KharismartNotificationManager.showSuccess(
                "$label ${saved.periodDate} disimpan & dikunci (${saved.closedByName})"
            )
        }.onFailure { err ->
            SoundEffectHelper.playAccessDenied()
            _uiState.update {
                it.copy(
                    isSaving = false,
                    pinErrorMessage = err.message ?: "Gagal memverifikasi PIN Admin"
                )
            }
        }
    }

    fun openClosingDetail(closing: BookClosing) {
        _uiState.update { it.copy(selectedDetailClosing = closing) }
    }

    fun dismissClosingDetail() {
        _uiState.update { it.copy(selectedDetailClosing = null, lastSavedClosing = null) }
    }
}
