package com.example.ternakku.ui.hewan.form

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class FormViewModelTest {

    @Test
    fun sanitizeHargaDigits_keepsOnlyDigitsUpToMaxLength() {
        assertEquals("12500000", sanitizeHargaDigits("Rp 12.500.000"))
        assertEquals("", sanitizeHargaDigits("abc"))
        assertEquals("123456789012", sanitizeHargaDigits("123456789012345"))
    }

    @Test
    fun validateHewanForm_enforcesBackendAndDateRules() {
        val today = LocalDate.of(2026, 12, 9)

        val empty = validateHewanForm("", "", "", "", today)
        assertFalse(empty.isValid)
        assertNotNull(empty.namaError)
        assertNotNull(empty.jenisError)
        assertNotNull(empty.tanggalError)
        assertNotNull(empty.hargaError)

        val futureDate = validateHewanForm("Sapi", "Sapi", "2026-12-10", "18500000", today)
        assertFalse(futureDate.isValid)
        assertNotNull(futureDate.tanggalError)

        val zeroPrice = validateHewanForm("Sapi", "Sapi", "2024-03-15", "0", today)
        assertFalse(zeroPrice.isValid)
        assertNotNull(zeroPrice.hargaError)

        val valid = validateHewanForm(" Sapi Limosin ", " Sapi ", "2024-03-15", "18500000", today)
        assertTrue(valid.isValid)
        assertNull(valid.namaError)
        assertNull(valid.jenisError)
        assertNull(valid.tanggalError)
        assertNull(valid.hargaError)
        assertEquals(18_500_000L, valid.parsedHarga)
    }
}
