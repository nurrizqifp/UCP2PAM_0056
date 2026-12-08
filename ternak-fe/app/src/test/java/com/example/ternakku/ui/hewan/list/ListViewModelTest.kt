package com.example.ternakku.ui.hewan.list

import com.example.ternakku.data.remote.Hewan
import org.junit.Assert.assertEquals
import org.junit.Test

class ListViewModelTest {

    private val sampleItems = listOf(
        Hewan(1, "Sapi Limosin", "Sapi", "2024-01-10", 20_000_000L, "tersedia"),
        Hewan(2, "Kambing Etawa", "Kambing", "2024-05-15", 3_500_000L, "terjual"),
        Hewan(3, "Domba Garut", "Domba", "2025-02-01", 4_200_000L, "tersedia"),
    )

    @Test
    fun summarizeHewan_countsAllAndSumsOnlyTersediaValue() {
        val summary = summarizeHewan(sampleItems)

        assertEquals(3, summary.totalCount)
        assertEquals(2, summary.tersediaCount)
        assertEquals(24_200_000L, summary.nilaiStokTersedia)
    }

    @Test
    fun filterHewan_filtersByStatusAndQueryOnNamaOrJenis() {
        assertEquals(listOf(1, 2, 3), filterHewan(sampleItems, "", StatusFilter.SEMUA).map { it.id })
        assertEquals(listOf(1, 3), filterHewan(sampleItems, "", StatusFilter.TERSEDIA).map { it.id })
        assertEquals(listOf(2), filterHewan(sampleItems, "", StatusFilter.TERJUAL).map { it.id })

        assertEquals(listOf(1), filterHewan(sampleItems, "limosin", StatusFilter.SEMUA).map { it.id })
        assertEquals(listOf(2), filterHewan(sampleItems, "kambing", StatusFilter.SEMUA).map { it.id })
        assertEquals(emptyList<Int>(), filterHewan(sampleItems, "kambing", StatusFilter.TERSEDIA).map { it.id })
        assertEquals(listOf(3), filterHewan(sampleItems, " domba ", StatusFilter.TERSEDIA).map { it.id })
    }
}
