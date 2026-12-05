package com.example.ternakku.util

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.ZoneId

class FormatTest {

    @Test
    fun rupiah_formatsIndonesianCurrency() {
        assertEquals("Rp 18.500.000", rupiah(18_500_000L))
        assertEquals("Rp 0", rupiah(0L))
        assertEquals("-Rp 1.500.000", rupiah(-1_500_000L))
    }

    @Test
    fun rupiahCompact_formatsCompactUnits() {
        assertEquals("Rp 148,5 jt", rupiahCompact(148_500_000L))
        assertEquals("Rp 18 jt", rupiahCompact(18_000_000L))
        assertEquals("Rp 750 rb", rupiahCompact(750_000L))
        assertEquals("Rp 1,5 rb", rupiahCompact(1_500L))
        assertEquals("Rp 1,5 M", rupiahCompact(1_500_000_000L))
        assertEquals("Rp 2 M", rupiahCompact(2_000_000_000L))
        assertEquals("Rp 500", rupiahCompact(500L))
        assertEquals("-Rp 148,5 jt", rupiahCompact(-148_500_000L))
    }

    @Test
    fun parseDate_and_formatDate_handleValidAndInvalidInputs() {
        assertEquals(LocalDate.of(2024, 3, 15), parseDate("2024-03-15"))
        assertEquals(LocalDate.of(2024, 3, 15), parseDate(" 2024-03-15T10:20:30.000Z "))
        assertNull(parseDate(null))
        assertNull(parseDate(""))
        assertNull(parseDate("bukan-tanggal"))

        assertEquals("15 Mar 2024", formatDate("2024-03-15"))
        assertEquals("15 Mar 2024", formatDate(LocalDate.of(2024, 3, 15)))
        assertEquals("-", formatDate(null as String?))
        assertEquals("-", formatDate("invalid"))
    }

    @Test
    fun formatTimestamp_convertsToTargetZone() {
        val formatted = formatTimestamp(
            iso = "2026-12-09T09:30:00.000Z",
            zoneId = ZoneId.of("Asia/Jakarta"),
        )
        assertTrue(formatted.contains("16:30"))
        assertTrue(formatted.startsWith("9 "))
        assertTrue(formatted.contains("2026"))
        assertEquals("-", formatTimestamp(null))
        assertEquals("-", formatTimestamp("invalid"))
    }

    @Test
    fun umur_calculatesYearsMonthsDays() {
        val today = LocalDate.of(2026, 12, 9)
        assertEquals("2 th 3 bln", umur("2024-09-09", today))
        assertEquals("2 th", umur("2024-12-09", today))
        assertEquals("11 bln", umur("2026-01-09", today))
        assertEquals("12 hari", umur("2026-11-27", today))
        assertEquals("0 hari", umur("2026-12-09", today))
        assertEquals("-", umur("2027-01-01", today))
        assertEquals("-", umur(null, today))
    }
}
