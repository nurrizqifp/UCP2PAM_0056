package com.example.ternakku.data.remote

import com.google.gson.Gson
import com.google.gson.JsonParser
import com.google.gson.reflect.TypeToken
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class DtoTest {

    private val gson = Gson()

    @Test
    fun loginResponse_deserializesUserWithoutEmail() {
        val json = """
            {
              "message": "Login Berhasil",
              "token": "jwt.token.abc",
              "user": { "id": "3d789106-5a42-4fcb-b2ff-0f3850a332a1", "username": "pakbudi" }
            }
        """.trimIndent()

        val res = gson.fromJson(json, LoginResponse::class.java)

        assertEquals("Login Berhasil", res.message)
        assertEquals("jwt.token.abc", res.token)
        assertEquals("3d789106-5a42-4fcb-b2ff-0f3850a332a1", res.user.id)
        assertEquals("pakbudi", res.user.username)
        assertNull(res.user.email)
    }

    @Test
    fun registerResponse_deserializesUserWithEmail() {
        val json = """
            {
              "message": "Registrasi Berhasil",
              "data": {
                "id": "3d789106-5a42-4fcb-b2ff-0f3850a332a1",
                "username": "siti",
                "email": "siti@kandang.id",
                "createdAt": "2026-12-09T09:00:00.000Z"
              }
            }
        """.trimIndent()

        val res = gson.fromJson(json, RegisterResponse::class.java)

        assertEquals("Registrasi Berhasil", res.message)
        assertEquals("3d789106-5a42-4fcb-b2ff-0f3850a332a1", res.data?.id)
        assertEquals("siti", res.data?.username)
        assertEquals("siti@kandang.id", res.data?.email)
    }

    @Test
    fun hewanListResponse_mapsTanggalLahirAndIsTerjual() {
        val json = """
            {
              "success": true,
              "message": "Data berhasil diambil!",
              "data": [
                {
                  "id": 12,
                  "nama": "Sapi Limosin",
                  "jenis": "Sapi",
                  "tanggal_lahir": "2024-03-15",
                  "harga": 18500000,
                  "status": "terjual",
                  "createdAt": "2026-12-01T10:00:00.000Z",
                  "updatedAt": "2026-12-09T09:00:00.000Z"
                },
                {
                  "id": 11,
                  "nama": "Kambing Etawa",
                  "jenis": "Kambing",
                  "tanggal_lahir": null,
                  "harga": 3200000,
                  "status": "tersedia",
                  "createdAt": "2026-12-01T08:00:00.000Z",
                  "updatedAt": "2026-12-01T08:00:00.000Z"
                }
              ]
            }
        """.trimIndent()

        val type = object : TypeToken<ApiResponse<List<Hewan>>>() {}.type
        val res: ApiResponse<List<Hewan>> = gson.fromJson(json, type)

        assertTrue(res.success)
        assertEquals(2, res.data?.size)

        val first = res.data!![0]
        assertEquals(12, first.id)
        assertEquals("2024-03-15", first.tanggalLahir)
        assertEquals(18_500_000L, first.harga)
        assertTrue(first.isTerjual)

        val second = res.data[1]
        assertNull(second.tanggalLahir)
        assertFalse(second.isTerjual)
    }

    @Test
    fun hewanRequest_serializesTanggalLahirAsSnakeCase() {
        val req = HewanRequest(
            nama = "Domba Garut",
            jenis = "Domba",
            tanggalLahir = "2025-01-10",
            harga = 4_500_000L,
            status = "tersedia",
        )

        val jsonObj = JsonParser.parseString(gson.toJson(req)).asJsonObject

        assertEquals("Domba Garut", jsonObj.get("nama").asString)
        assertEquals("Domba", jsonObj.get("jenis").asString)
        assertEquals("2025-01-10", jsonObj.get("tanggal_lahir").asString)
        assertEquals(4_500_000L, jsonObj.get("harga").asLong)
        assertEquals("tersedia", jsonObj.get("status").asString)
        assertFalse(jsonObj.has("tanggalLahir"))
    }

    @Test
    fun messageResponse_deserializesDeletePayload() {
        val json = """{ "success": true, "message": "Data hewan berhasil dihapus" }"""
        val res = gson.fromJson(json, MessageResponse::class.java)

        assertEquals(true, res.success)
        assertEquals("Data hewan berhasil dihapus", res.message)
    }
}
