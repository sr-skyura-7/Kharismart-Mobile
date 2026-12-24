package com.tokokharisma.kharismart

import com.tokokharisma.kharismart.ui.screens.settings.ResetTarget
import com.tokokharisma.kharismart.ui.screens.settings.SettingsUiState
import com.tokokharisma.kharismart.utils.audio.SoundEffectHelper
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SoundEffectAndResetTest {

    @Test
    fun testSoundEffectHelperExecutesWithoutCrashingOnJvm() {
        // Test with sound effects disabled
        SoundEffectHelper.isEnabled = false
        SoundEffectHelper.playBeep()
        SoundEffectHelper.playSuccessChime()
        SoundEffectHelper.playErrorAlert()
        SoundEffectHelper.playQuantityIncrease()
        SoundEffectHelper.playQuantityDecrease()
        SoundEffectHelper.playQuantityDecreaseHarmonic()
        SoundEffectHelper.playQuantityDecreaseTactile()
        SoundEffectHelper.playQuantityDecreaseSoft()
        SoundEffectHelper.playCartRemove()
        SoundEffectHelper.playCashPaymentSuccess()
        SoundEffectHelper.playDebitPaymentSuccess()
        SoundEffectHelper.playRestockSuccess()
        SoundEffectHelper.playDebtRepaymentSuccess()
        SoundEffectHelper.playNewDebtRecorded()
        SoundEffectHelper.playStockOpnameMatch()
        SoundEffectHelper.playStockOpnameDiscrepancy()
        SoundEffectHelper.playExpenseRecorded()
        SoundEffectHelper.playIncomeRecorded()
        SoundEffectHelper.playVaultUnlock()
        SoundEffectHelper.playAccessDenied()
        SoundEffectHelper.playCashTabSelected()
        SoundEffectHelper.playDebitTabSelected()

        // Test with sound effects enabled (must catch Throwable on JVM test environment)
        SoundEffectHelper.isEnabled = true
        SoundEffectHelper.playBeep()
        SoundEffectHelper.playSuccessChime()
        SoundEffectHelper.playErrorAlert()
        SoundEffectHelper.playQuantityIncrease()
        SoundEffectHelper.playQuantityDecrease()
        SoundEffectHelper.playQuantityDecreaseHarmonic()
        SoundEffectHelper.playQuantityDecreaseTactile()
        SoundEffectHelper.playQuantityDecreaseSoft()
        SoundEffectHelper.playCartRemove()
        SoundEffectHelper.playCashPaymentSuccess()
        SoundEffectHelper.playDebitPaymentSuccess()
        SoundEffectHelper.playRestockSuccess()
        SoundEffectHelper.playDebtRepaymentSuccess()
        SoundEffectHelper.playNewDebtRecorded()
        SoundEffectHelper.playStockOpnameMatch()
        SoundEffectHelper.playStockOpnameDiscrepancy()
        SoundEffectHelper.playExpenseRecorded()
        SoundEffectHelper.playIncomeRecorded()
        SoundEffectHelper.playVaultUnlock()
        SoundEffectHelper.playAccessDenied()
        SoundEffectHelper.playCashTabSelected()
        SoundEffectHelper.playDebitTabSelected()

        assertTrue(SoundEffectHelper.isEnabled)
    }

    @Test
    fun testResetTargetEnumValues() {
        val targets = ResetTarget.entries
        assertEquals(8, targets.size)
        assertTrue(targets.contains(ResetTarget.TRANSACTIONS))
        assertTrue(targets.contains(ResetTarget.PRODUCTS))
        assertTrue(targets.contains(ResetTarget.FINANCES))
        assertTrue(targets.contains(ResetTarget.DEBTS))
        assertTrue(targets.contains(ResetTarget.BOOK_CLOSINGS))
        assertTrue(targets.contains(ResetTarget.STAFF))
        assertTrue(targets.contains(ResetTarget.STORE_PREFERENCES))
        assertTrue(targets.contains(ResetTarget.FACTORY_RESET))
    }

    @Test
    fun testSettingsUiStateSoundEffectsAndResetTarget() {
        val defaultState = SettingsUiState()
        assertTrue(defaultState.soundEffectsEnabled)
        assertNull(defaultState.resetTargetToConfirm)
        assertFalse(defaultState.isResettingModule)

        val updatedState = defaultState.copy(
            soundEffectsEnabled = false,
            resetTargetToConfirm = ResetTarget.TRANSACTIONS,
            isResettingModule = true
        )
        assertFalse(updatedState.soundEffectsEnabled)
        assertEquals(ResetTarget.TRANSACTIONS, updatedState.resetTargetToConfirm)
        assertTrue(updatedState.isResettingModule)
    }
}
