package com.tokokharisma.kharismart

import com.google.mlkit.vision.barcode.common.Barcode
import com.tokokharisma.kharismart.utils.camera.BarcodeBox
import com.tokokharisma.kharismart.utils.camera.BarcodeCandidateSelector
import com.tokokharisma.kharismart.utils.camera.BarcodeConfirmationFilter
import com.tokokharisma.kharismart.utils.camera.BarcodeRoiFilter
import com.tokokharisma.kharismart.utils.camera.BarcodeValidator
import com.tokokharisma.kharismart.utils.camera.ScannedBarcodeCandidate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class BarcodeScannerRobustnessTest {

    // =========================================================================
    // 1. BarcodeValidator Tests
    // =========================================================================

    @Test
    fun `valid standard EAN-13 barcodes pass validation`() {
        // 4006381333931: Standard EAN-13
        assertTrue(BarcodeValidator.isValidBarcode("4006381333931", Barcode.FORMAT_EAN_13))
        // 8999999123451: Indonesian prefix 899 with valid checksum
        assertTrue(BarcodeValidator.isValidBarcode("8999999123451", Barcode.FORMAT_EAN_13))
        // 8991002101340: Indonesian barcode with check digit 0 (sum multiple of 10)
        assertTrue(BarcodeValidator.isValidBarcode("8991002101340", Barcode.FORMAT_EAN_13))
    }

    @Test
    fun `invalid EAN-13 checksum fails validation`() {
        // Last digit should be 1, but we give 2, 0, or 9
        assertFalse(BarcodeValidator.isValidBarcode("4006381333932", Barcode.FORMAT_EAN_13))
        assertFalse(BarcodeValidator.isValidBarcode("8999999123450", Barcode.FORMAT_EAN_13))
    }

    @Test
    fun `EAN-13 with incorrect length or non-digits fails`() {
        assertFalse(BarcodeValidator.isValidBarcode("400638133393", Barcode.FORMAT_EAN_13)) // 12 digits
        assertFalse(BarcodeValidator.isValidBarcode("40063813339310", Barcode.FORMAT_EAN_13)) // 14 digits
        assertFalse(BarcodeValidator.isValidBarcode("40063813339A1", Barcode.FORMAT_EAN_13)) // letter inside
    }

    @Test
    fun `valid EAN-8 barcodes pass validation`() {
        // 96385074: standard EAN-8 with valid checksum
        assertTrue(BarcodeValidator.isValidBarcode("96385074", Barcode.FORMAT_EAN_8))
    }

    @Test
    fun `invalid EAN-8 checksum or length fails`() {
        assertFalse(BarcodeValidator.isValidBarcode("96385075", Barcode.FORMAT_EAN_8)) // wrong check digit
        assertFalse(BarcodeValidator.isValidBarcode("9638507", Barcode.FORMAT_EAN_8)) // 7 digits
        assertFalse(BarcodeValidator.isValidBarcode("963850740", Barcode.FORMAT_EAN_8)) // 9 digits
    }

    @Test
    fun `valid UPC-A barcodes pass validation`() {
        // 036000291452: standard UPC-A with valid checksum
        assertTrue(BarcodeValidator.isValidBarcode("036000291452", Barcode.FORMAT_UPC_A))
    }

    @Test
    fun `invalid UPC-A checksum or length fails`() {
        assertFalse(BarcodeValidator.isValidBarcode("036000291453", Barcode.FORMAT_UPC_A)) // wrong check digit
        assertFalse(BarcodeValidator.isValidBarcode("03600029145", Barcode.FORMAT_UPC_A)) // 11 digits
    }

    @Test
    fun `valid UPC-E barcodes pass validation`() {
        assertTrue(BarcodeValidator.isValidBarcode("0123456", Barcode.FORMAT_UPC_E))
        assertTrue(BarcodeValidator.isValidBarcode("01234567", Barcode.FORMAT_UPC_E))
        assertFalse(BarcodeValidator.isValidBarcode("1234", Barcode.FORMAT_UPC_E)) // too short
        assertFalse(BarcodeValidator.isValidBarcode("0123456A", Barcode.FORMAT_UPC_E)) // non-digits
    }

    @Test
    fun `valid Code 128 barcodes pass validation`() {
        assertTrue(BarcodeValidator.isValidBarcode("ABC-12345", Barcode.FORMAT_CODE_128))
        assertTrue(BarcodeValidator.isValidBarcode("KHARISMA-01", Barcode.FORMAT_CODE_128))
        assertTrue(BarcodeValidator.isValidBarcode("8991001", Barcode.FORMAT_CODE_128))
    }

    @Test
    fun `short Code 128 or non-printable ASCII fails validation`() {
        assertFalse(BarcodeValidator.isValidBarcode("A", Barcode.FORMAT_CODE_128)) // 1 char
        assertFalse(BarcodeValidator.isValidBarcode("12", Barcode.FORMAT_CODE_128)) // 2 chars
        assertFalse(BarcodeValidator.isValidBarcode("AB\u0000C", Barcode.FORMAT_CODE_128)) // non-printable char
    }

    @Test
    fun `Code 39 is strictly rejected even if text looks like a barcode`() {
        // FORMAT_CODE_39 = 2
        assertFalse(BarcodeValidator.isValidBarcode("EXP1226", Barcode.FORMAT_CODE_39))
        assertFalse(BarcodeValidator.isValidBarcode("8999999123451", Barcode.FORMAT_CODE_39))
    }

    @Test
    fun `small product packaging text fails barcode validation`() {
        // Product ingredients / dates / descriptions mistakenly read as EAN barcodes
        assertFalse(BarcodeValidator.isValidBarcode("EXP: 12/26", Barcode.FORMAT_EAN_13))
        assertFalse(BarcodeValidator.isValidBarcode("NETTO 250G", Barcode.FORMAT_EAN_13))
        assertFalse(BarcodeValidator.isValidBarcode("GULA, AIR, GARAM", Barcode.FORMAT_EAN_8))
        assertFalse(BarcodeValidator.isValidBarcode("PT KHARISMA JAYA", Barcode.FORMAT_UPC_A))
    }

    @Test
    fun `blank and null inputs fail validation`() {
        assertFalse(BarcodeValidator.isValidBarcode(null, Barcode.FORMAT_EAN_13))
        assertFalse(BarcodeValidator.isValidBarcode("", Barcode.FORMAT_EAN_13))
        assertFalse(BarcodeValidator.isValidBarcode("   ", Barcode.FORMAT_EAN_13))
    }

    // =========================================================================
    // 2. BarcodeRoiFilter Tests
    // =========================================================================

    @Test
    fun `center viewfinder barcode is inside ROI`() {
        val imageW = 1080
        val imageH = 1920

        // Barcode centered at (540, 960) with dimensions 300x100
        val centerBox = BarcodeBox(left = 390, top = 910, right = 690, bottom = 1010)
        assertTrue(BarcodeRoiFilter.isInsideRoi(centerBox, imageW, imageH))
    }

    @Test
    fun `packaging text at top or bottom of product is outside ROI`() {
        val imageW = 1080
        val imageH = 1920

        // Small text at top of product packaging (y around 200, ROI top is 480)
        val topTextBox = BarcodeBox(left = 400, top = 180, right = 680, bottom = 220)
        assertFalse(BarcodeRoiFilter.isInsideRoi(topTextBox, imageW, imageH))

        // Expiry date / batch code at bottom flap (y around 1650, ROI bottom is 1440)
        val bottomFlapBox = BarcodeBox(left = 400, top = 1630, right = 680, bottom = 1670)
        assertFalse(BarcodeRoiFilter.isInsideRoi(bottomFlapBox, imageW, imageH))
    }

    @Test
    fun `neighboring items at left or right frame borders are outside ROI`() {
        val imageW = 1080
        val imageH = 1920

        // Barcode on a neighboring product on the table far to the left (x center = 50, ROI left is 108)
        val leftBorderBox = BarcodeBox(left = 10, top = 900, right = 90, bottom = 1000)
        assertFalse(BarcodeRoiFilter.isInsideRoi(leftBorderBox, imageW, imageH))

        // Barcode far to the right (x center = 1030, ROI right is 972)
        val rightBorderBox = BarcodeBox(left = 990, top = 900, right = 1070, bottom = 1000)
        assertFalse(BarcodeRoiFilter.isInsideRoi(rightBorderBox, imageW, imageH))
    }

    @Test
    fun `microscopic noise and full-screen glitches are rejected by ROI filter`() {
        val imageW = 1080
        val imageH = 1920

        // 5x5 px noise artifact in center
        val tinyNoise = BarcodeBox(left = 538, top = 958, right = 543, bottom = 963)
        assertFalse(BarcodeRoiFilter.isInsideRoi(tinyNoise, imageW, imageH))

        // Full-frame glitch spanning 1070x1800 px
        val hugeGlitch = BarcodeBox(left = 5, top = 50, right = 1075, bottom = 1850)
        assertFalse(BarcodeRoiFilter.isInsideRoi(hugeGlitch, imageW, imageH))
    }

    @Test
    fun `distance squared correctly orders candidate closest to center`() {
        val imageW = 1080
        val imageH = 1920

        val rightAtCenter = BarcodeBox(left = 500, top = 900, right = 580, bottom = 1020) // center at (540, 960)
        val offsetCandidate = BarcodeBox(left = 200, top = 700, right = 300, bottom = 800) // center at (250, 750)

        val dist1 = BarcodeRoiFilter.distanceSquaredToCenter(rightAtCenter, imageW, imageH)
        val dist2 = BarcodeRoiFilter.distanceSquaredToCenter(offsetCandidate, imageW, imageH)

        assertTrue(dist1 < dist2)
        assertEquals(0f, dist1, 0.001f)
    }

    // =========================================================================
    // 3. BarcodeConfirmationFilter Tests
    // =========================================================================

    @Test
    fun `single frame candidate does not trigger confirmation`() {
        val filter = BarcodeConfirmationFilter(requiredConsecutiveMatches = 2, maxFrameIntervalMs = 400L)
        val confirmed = filter.onCandidateDetected("8999999123451", currentTimeMs = 1000L)
        assertFalse(confirmed)
        assertEquals("8999999123451", filter.currentCandidate)
        assertEquals(1, filter.currentCount)
    }

    @Test
    fun `two consecutive matching frames within 400ms confirms detection`() {
        val filter = BarcodeConfirmationFilter(requiredConsecutiveMatches = 2, maxFrameIntervalMs = 400L)
        assertFalse(filter.onCandidateDetected("8999999123451", currentTimeMs = 1000L))

        // Frame 2 arrives 40ms later with same barcode
        val confirmed = filter.onCandidateDetected("8999999123451", currentTimeMs = 1040L)
        assertTrue(confirmed)

        // After confirmation, state is reset for the next cycle
        assertNull(filter.currentCandidate)
        assertEquals(0, filter.currentCount)
    }

    @Test
    fun `different candidate resets match count`() {
        val filter = BarcodeConfirmationFilter(requiredConsecutiveMatches = 2, maxFrameIntervalMs = 400L)
        assertFalse(filter.onCandidateDetected("1111111111111", currentTimeMs = 1000L))

        // Frame 2 has a different candidate
        assertFalse(filter.onCandidateDetected("2222222222222", currentTimeMs = 1040L))
        assertEquals("2222222222222", filter.currentCandidate)
        assertEquals(1, filter.currentCount)

        // Frame 3 matches second candidate
        assertTrue(filter.onCandidateDetected("2222222222222", currentTimeMs = 1080L))
    }

    @Test
    fun `time gap exceeding maxFrameIntervalMs resets confirmation`() {
        val filter = BarcodeConfirmationFilter(requiredConsecutiveMatches = 2, maxFrameIntervalMs = 400L)
        assertFalse(filter.onCandidateDetected("8999999123451", currentTimeMs = 1000L))

        // Next frame arrives 500ms later (> 400ms threshold)
        val confirmed = filter.onCandidateDetected("8999999123451", currentTimeMs = 1500L)
        assertFalse(confirmed)
        assertEquals(1, filter.currentCount)
    }

    // =========================================================================
    // 4. BarcodeCandidateSelector Tests
    // =========================================================================

    @Test
    fun `selects center genuine barcode over spurious packaging text and border items`() {
        val imageW = 1080
        val imageH = 1920

        val candidates = listOf(
            // 1. Spurious Code 39 detection of small text (should be rejected)
            ScannedBarcodeCandidate(
                rawValue = "EXP1226",
                format = Barcode.FORMAT_CODE_39,
                box = BarcodeBox(left = 400, top = 900, right = 680, bottom = 950)
            ),
            // 2. Barcode on another product at top flap outside ROI (should be rejected)
            ScannedBarcodeCandidate(
                rawValue = "4006381333931",
                format = Barcode.FORMAT_EAN_13,
                box = BarcodeBox(left = 400, top = 100, right = 680, bottom = 180)
            ),
            // 3. Genuine product barcode in center viewfinder reticle (should be chosen)
            ScannedBarcodeCandidate(
                rawValue = "8999999123451",
                format = Barcode.FORMAT_EAN_13,
                box = BarcodeBox(left = 400, top = 920, right = 680, bottom = 1000)
            )
        )

        val best = BarcodeCandidateSelector.selectBestCandidate(candidates, imageW, imageH)
        assertEquals("8999999123451", best)
    }

    @Test
    fun `selects barcode closest to center reticle when multiple valid barcodes exist`() {
        val imageW = 1080
        val imageH = 1920

        val candidates = listOf(
            // Valid barcode 1: offset from center (left = 150, center X = 250)
            ScannedBarcodeCandidate(
                rawValue = "4006381333931",
                format = Barcode.FORMAT_EAN_13,
                box = BarcodeBox(left = 150, top = 900, right = 350, bottom = 1020)
            ),
            // Valid barcode 2: precisely in the center reticle (center X = 540, center Y = 960)
            ScannedBarcodeCandidate(
                rawValue = "8999999123451",
                format = Barcode.FORMAT_EAN_13,
                box = BarcodeBox(left = 400, top = 910, right = 680, bottom = 1010)
            )
        )

        val best = BarcodeCandidateSelector.selectBestCandidate(candidates, imageW, imageH)
        assertEquals("8999999123451", best)
    }

    @Test
    fun `returns null if all detected items are outside ROI or invalid formats`() {
        val imageW = 1080
        val imageH = 1920

        val candidates = listOf(
            // Code 39 format
            ScannedBarcodeCandidate(
                rawValue = "123456",
                format = Barcode.FORMAT_CODE_39,
                box = BarcodeBox(left = 400, top = 900, right = 680, bottom = 1000)
            ),
            // Outside ROI (at top)
            ScannedBarcodeCandidate(
                rawValue = "8999999123451",
                format = Barcode.FORMAT_EAN_13,
                box = BarcodeBox(left = 400, top = 50, right = 680, bottom = 120)
            )
        )

        val best = BarcodeCandidateSelector.selectBestCandidate(candidates, imageW, imageH)
        assertNull(best)
    }

    // =========================================================================
    // 5. Advanced Robustness & Edge Cases
    // =========================================================================

    @Test
    fun `inverted coordinate bounding boxes are handled safely without negative dimensions`() {
        val imageW = 1080
        val imageH = 1920

        // Bounding box with inverted left-right and top-bottom
        val invertedBox = BarcodeBox(left = 690, top = 1010, right = 390, bottom = 910)
        assertEquals(300, invertedBox.width)
        assertEquals(100, invertedBox.height)
        assertEquals(540f, invertedBox.centerX, 0.001f)
        assertEquals(960f, invertedBox.centerY, 0.001f)

        assertTrue(BarcodeRoiFilter.isInsideRoi(invertedBox, imageW, imageH))
    }

    @Test
    fun `text immediately above reticle box is rejected by refined ROI`() {
        val imageW = 1080
        val imageH = 1920

        // Text centered at y = 490 (outside the 45% ROI window where top is 528)
        val textJustAboveBox = BarcodeBox(left = 400, top = 470, right = 680, bottom = 510)
        assertFalse(BarcodeRoiFilter.isInsideRoi(textJustAboveBox, imageW, imageH))

        // Text centered at y = 1430 (outside the 45% ROI window where bottom is 1392)
        val textJustBelowBox = BarcodeBox(left = 400, top = 1410, right = 680, bottom = 1450)
        assertFalse(BarcodeRoiFilter.isInsideRoi(textJustBelowBox, imageW, imageH))
    }

    @Test
    fun `manual reset clears confirmation state`() {
        val filter = BarcodeConfirmationFilter(requiredConsecutiveMatches = 2, maxFrameIntervalMs = 400L)
        assertFalse(filter.onCandidateDetected("8999999123451", currentTimeMs = 1000L))
        assertEquals(1, filter.currentCount)

        filter.reset()
        assertNull(filter.currentCandidate)
        assertEquals(0, filter.currentCount)

        // After reset, same barcode must re-accumulate from count 1
        assertFalse(filter.onCandidateDetected("8999999123451", currentTimeMs = 1050L))
        assertEquals(1, filter.currentCount)
    }
}
