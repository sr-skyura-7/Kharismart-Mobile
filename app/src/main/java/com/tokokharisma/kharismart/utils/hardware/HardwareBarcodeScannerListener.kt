package com.tokokharisma.kharismart.utils.hardware

import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.key.utf16CodePoint

/**
 * Captures keystrokes from USB or Bluetooth HID hardware barcode scanners.
 * Hardware scanners behave like high-speed external keyboards ending with an ENTER key.
 */
@Composable
fun HardwareBarcodeScannerListener(
    onBarcodeScanned: (String) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    content: @Composable () -> Unit
) {
    val focusRequester = remember { FocusRequester() }
    val buffer = remember { StringBuilder() }
    var lastKeyTime by remember { mutableLongStateOf(0L) }

    LaunchedEffect(enabled) {
        if (enabled) {
            focusRequester.requestFocus()
        }
    }

    Box(
        modifier = modifier
            .focusRequester(focusRequester)
            .focusable()
            .onKeyEvent { keyEvent ->
                if (!enabled) return@onKeyEvent false

                if (keyEvent.type == KeyEventType.KeyDown) {
                    val currentTime = System.currentTimeMillis()

                    // Reset buffer if delay between keystrokes exceeds 500ms (manual typing filter)
                    if (currentTime - lastKeyTime > 500L && buffer.isNotEmpty()) {
                        buffer.clear()
                    }
                    lastKeyTime = currentTime

                    if (keyEvent.key == Key.Enter || keyEvent.key == Key.NumPadEnter) {
                        val barcode = buffer.toString().trim()
                        buffer.clear()
                        if (barcode.length >= 3) {
                            onBarcodeScanned(barcode)
                            return@onKeyEvent true
                        }
                    } else {
                        val codePoint = keyEvent.utf16CodePoint
                        if (codePoint != 0 && !Character.isISOControl(codePoint)) {
                            buffer.append(codePoint.toChar())
                            return@onKeyEvent false
                        }
                    }
                }
                false
            }
    ) {
        content()
    }
}
