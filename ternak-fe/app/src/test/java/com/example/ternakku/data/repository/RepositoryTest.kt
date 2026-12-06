package com.example.ternakku.data.repository

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import com.example.ternakku.data.local.SessionManager
import com.example.ternakku.data.local.SessionState
import com.example.ternakku.data.remote.ApiResponse
import com.example.ternakku.data.remote.ApiService
import com.example.ternakku.data.remote.Hewan
import com.example.ternakku.data.remote.HewanRequest
import com.example.ternakku.data.remote.LoginRequest
import com.example.ternakku.data.remote.LoginResponse
import com.example.ternakku.data.remote.MessageResponse
import com.example.ternakku.data.remote.RegisterRequest
import com.example.ternakku.data.remote.RegisterResponse
import com.example.ternakku.data.remote.UserDto
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import retrofit2.Response
import java.io.IOException

class RepositoryTest {

    @get:Rule
    val tempFolder = TemporaryFolder()

    @Test
    fun safeCall_parsesExpressValidatorErrorsAndFallbackMessages() = runBlocking {
        val validatorJson = """
            {
              "success": false,
              "errors": [
                { "msg": "Username minimal 3 karakter", "path": "username" },
                { "msg": "Password minimal 8 karakter", "path": "password" }
              ]
            }
        """.trimIndent()
        val res400 = safeCall<MessageResponse> {
            Response.error(400, validatorJson.toResponseBody("application/json".toMediaType()))
        }
        assertTrue(res400.isFailure)
        assertEquals(
            "Username minimal 3 karakter, Password minimal 8 karakter",
            res400.exceptionOrNull()?.message,
        )

        val msgJson = """{ "message": "Password salah" }"""
        val res401 = safeCall<MessageResponse> {
            Response.error(401, msgJson.toResponseBody("application/json".toMediaType()))
        }
        assertEquals("Password salah", res401.exceptionOrNull()?.message)

        assertEquals("Data yang dikirim kurang tepat. Periksa kembali isianmu.", parseBackendError(400, null))
        assertEquals("Email atau kata sandi salah, atau sesi tidak valid.", parseBackendError(401, ""))
        assertEquals("Sesi sudah habis. Silakan masuk kembali.", parseBackendError(403, "{}"))
        assertEquals("Data tidak ditemukan di kandang.", parseBackendError(404, "not-json"))
        assertEquals("Server sedang bermasalah. Coba beberapa saat lagi.", parseBackendError(500, null))

        val ioResult = safeCall<MessageResponse> { throw IOException("timeout") }
        assertTrue(ioResult.isFailure)
        assertTrue(ioResult.exceptionOrNull()?.message?.startsWith("Tidak bisa terhubung ke server") == true)
    }

    @Test
    fun authRepository_loginRegisterAndLogoutWorkCorrectly() = withSession("auth_repo.preferences_pb") { session ->
        var onLogoutCalled = false
        val api = FakeApiService()
        val repo = AuthRepository(api = api, session = session, onLogout = { onLogoutCalled = true })

        val regResult = repo.register("pakbudi", "budi@kandang.id", "rahasia123")
        assertTrue(regResult.isSuccess)
        assertEquals("pakbudi", regResult.getOrNull()?.data?.username)

        val loginFail = repo.login("budi@kandang.id", "salah")
        assertTrue(loginFail.isFailure)
        assertEquals("Password salah", loginFail.exceptionOrNull()?.message)
        assertEquals(SessionState.LoggedOut, session.state.value)

        val loginOk = repo.login("budi@kandang.id", "rahasia123")
        assertTrue(loginOk.isSuccess)
        assertEquals("pakbudi", loginOk.getOrNull()?.username)
        assertEquals(SessionState.LoggedIn("token-valid", "pakbudi"), session.state.value)
        assertEquals("token-valid", session.currentToken())

        repo.logout()
        assertTrue(onLogoutCalled)
        assertEquals(SessionState.LoggedOut, session.state.value)
        assertNull(session.currentToken())
    }

    @Test
    fun hewanRepository_keepsCacheSynchronizedAcrossAllOperations() = runBlocking {
        val api = FakeApiService()
        val repo = HewanRepository(api)

        val refreshed = repo.refresh()
        assertTrue(refreshed.isSuccess)
        assertEquals(listOf(2, 1), repo.items.value.map { it.id })

        val created = repo.create(
            HewanRequest(
                nama = "Domba Garut",
                jenis = "Domba",
                tanggalLahir = "2025-02-01",
                harga = 4_200_000L,
                status = "tersedia",
            ),
        )
        assertTrue(created.isSuccess)
        assertEquals(listOf(3, 2, 1), repo.items.value.map { it.id })

        val updated = repo.update(
            id = 2,
            request = HewanRequest(
                nama = "Kambing Etawa Super",
                jenis = "Kambing",
                tanggalLahir = "2024-05-10",
                harga = 3_800_000L,
                status = "terjual",
            ),
        )
        assertTrue(updated.isSuccess)
        assertEquals("Kambing Etawa Super", repo.findCached(2)?.nama)
        assertTrue(repo.observeById(2).first()?.isTerjual == true)

        api.serverList[0] = api.serverList[0].copy(nama = "Sapi Limosin Segar")
        val fetched = repo.fetch(1)
        assertTrue(fetched.isSuccess)
        assertEquals("Sapi Limosin Segar", repo.findCached(1)?.nama)

        val deleted = repo.delete(3)
        assertTrue(deleted.isSuccess)
        assertEquals(listOf(2, 1), repo.items.value.map { it.id })
        assertNull(repo.findCached(3))

        repo.clearCache()
        assertTrue(repo.items.value.isEmpty())
    }

    private fun withSession(fileName: String, block: suspend (SessionManager) -> Unit) = runBlocking {
        val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
        try {
            val file = tempFolder.newFile(fileName)
            val dataStore = PreferenceDataStoreFactory.create(scope = scope) { file }
            val session = SessionManager(dataStore = dataStore, scope = scope)
            withTimeout(3_000) {
                session.state.first { it !is SessionState.Unknown }
            }
            block(session)
        } finally {
            scope.coroutineContext[Job]?.cancelAndJoin()
        }
    }

    private class FakeApiService : ApiService {
        var nextId = 3
        val serverList = mutableListOf(
            Hewan(1, "Sapi Limosin", "Sapi", "2024-03-15", 18_500_000L, "tersedia"),
            Hewan(2, "Kambing Etawa", "Kambing", "2024-05-10", 3_200_000L, "tersedia"),
        )

        override suspend fun login(body: LoginRequest): Response<LoginResponse> {
            return if (body.password == "rahasia123") {
                Response.success(
                    LoginResponse(
                        message = "Login Berhasil",
                        token = "token-valid",
                        user = UserDto(
                            id = "3d789106-5a42-4fcb-b2ff-0f3850a332a1",
                            username = "pakbudi",
                        ),
                    ),
                )
            } else {
                Response.error(
                    401,
                    """{"message":"Password salah"}""".toResponseBody("application/json".toMediaType()),
                )
            }
        }

        override suspend fun register(body: RegisterRequest): Response<RegisterResponse> {
            return Response.success(
                201,
                RegisterResponse(
                    message = "Registrasi Berhasil",
                    data = UserDto(
                        id = "3d789106-5a42-4fcb-b2ff-0f3850a332a1",
                        username = body.username,
                        email = body.email,
                    ),
                ),
            )
        }

        override suspend fun getAll(): Response<ApiResponse<List<Hewan>>> {
            return Response.success(
                ApiResponse(
                    success = true,
                    message = "Data berhasil diambil!",
                    data = serverList.sortedByDescending { it.id },
                ),
            )
        }

        override suspend fun getById(id: Int): Response<ApiResponse<Hewan>> {
            val found = serverList.firstOrNull { it.id == id }
                ?: return Response.error(
                    404,
                    """{"success":false,"message":"Hewan tidak ditemukan"}"""
                        .toResponseBody("application/json".toMediaType()),
                )
            return Response.success(ApiResponse(success = true, message = "OK", data = found))
        }

        override suspend fun create(body: HewanRequest): Response<ApiResponse<Hewan>> {
            val item = Hewan(
                id = nextId++,
                nama = body.nama,
                jenis = body.jenis,
                tanggalLahir = body.tanggalLahir,
                harga = body.harga,
                status = body.status,
            )
            serverList.add(item)
            return Response.success(201, ApiResponse(success = true, message = "Created", data = item))
        }

        override suspend fun update(id: Int, body: HewanRequest): Response<ApiResponse<Hewan>> {
            val idx = serverList.indexOfFirst { it.id == id }
            if (idx < 0) {
                return Response.error(404, "{}".toResponseBody("application/json".toMediaType()))
            }
            val updated = serverList[idx].copy(
                nama = body.nama,
                jenis = body.jenis,
                tanggalLahir = body.tanggalLahir,
                harga = body.harga,
                status = body.status,
            )
            serverList[idx] = updated
            return Response.success(ApiResponse(success = true, message = "Updated", data = updated))
        }

        override suspend fun delete(id: Int): Response<MessageResponse> {
            serverList.removeAll { it.id == id }
            return Response.success(MessageResponse(success = true, message = "Data hewan berhasil dihapus"))
        }
    }
}
