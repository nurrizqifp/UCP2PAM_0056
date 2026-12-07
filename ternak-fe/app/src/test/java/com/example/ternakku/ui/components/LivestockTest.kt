package com.example.ternakku.ui.components

import com.example.ternakku.R
import org.junit.Assert.assertEquals
import org.junit.Test

class LivestockTest {

    @Test
    fun jenisIcon_mapsKnownTypesAndFallsBackToSapi() {
        assertEquals(R.drawable.ic_ternak_sapi, jenisIcon("Sapi Limosin"))
        assertEquals(R.drawable.ic_ternak_kambing, jenisIcon("Kambing Etawa"))
        assertEquals(R.drawable.ic_ternak_domba, jenisIcon("Domba Garut"))
        assertEquals(R.drawable.ic_ternak_kerbau, jenisIcon("Kerbau Lumpur"))
        assertEquals(R.drawable.ic_ternak_ayam, jenisIcon("Ayam Kampung"))
        assertEquals(R.drawable.ic_ternak_bebek, jenisIcon("Bebek Peking"))
        assertEquals(R.drawable.ic_ternak_bebek, jenisIcon("Itik Bali"))
        assertEquals(R.drawable.ic_ternak_sapi, jenisIcon(""))
        assertEquals(R.drawable.ic_ternak_sapi, jenisIcon("Kelinci"))
    }
}
