package com.example.ternakku.ui.hewan.detail

import com.example.ternakku.data.remote.Hewan
import org.junit.Assert.assertEquals
import org.junit.Test

class DetailViewModelTest {

    @Test
    fun buildToggleStatusRequest_preservesFieldsAndFlipsStatus() {
        val tersedia = Hewan(
            id = 5,
            nama = "Sapi Limosin",
            jenis = "Sapi",
            tanggalLahir = "2024-03-15",
            harga = 18_500_000L,
            status = "tersedia",
        )
        val toTerjual = buildToggleStatusRequest(tersedia)
        assertEquals("Sapi Limosin", toTerjual.nama)
        assertEquals("Sapi", toTerjual.jenis)
        assertEquals("2024-03-15", toTerjual.tanggalLahir)
        assertEquals(18_500_000L, toTerjual.harga)
        assertEquals("terjual", toTerjual.status)

        val terjual = tersedia.copy(status = "terjual")
        val toTersedia = buildToggleStatusRequest(terjual)
        assertEquals("tersedia", toTersedia.status)
        assertEquals(18_500_000L, toTersedia.harga)
    }
}
