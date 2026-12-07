package com.example.ternakku.ui.auth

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
import com.example.ternakku.data.repository.AuthRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import retrofit2.Response

class AuthValidationTest {

    @get:Rule
    val tempFolder = TemporaryFolder()

    @Test
    fun validateUsername_matchesBackendRules() {
        assertNotNull(validateUsername(""))
        assertNotNull(validateUsername("  "))
        assertNotNull(validateUsername("ab"))
        assertNotNull(validateUsername("pak budi"))
        assertNull(validateUsername("pakbudi"))
        assertNull(validateUsername("  pakbudi  "))
    }

    @Test
    fun validateEmail_matchesEmailFormat() {
        assertNotNull(validateEmail(""))
        assertNotNull(validateEmail("bukan-email"))
        assertNotNull(validateEmail("budi@kandang"))
        assertNull(validateEmail("budi@kandang.id"))
        assertNull(validateEmail(" budi.ternak+1@mail.co.id "))
    }

    @Test
    fun validatePassword_requiresMinEightChars() {
        assertNotNull(validatePassword(""))
        assertNotNull(validatePassword("1234567"))
        assertNull(validatePassword("12345678"))
    }

    @Test
    fun loginViewModel_invalidSubmitSetsFieldErrorsAndDoesNotLoad() = withAuthRepo("login_vm.preferences_pb") { repo ->
        val vm = LoginViewModel(repo)
        vm.onEmailChange("salah")
        vm.onPasswordChange("123")
        vm.submit()

        val state = vm.uiState.value
        assertNotNull(state.emailError)
        assertNotNull(state.passwordError)
        assertFalse(state.loading)
    }

    @Test
    fun registerViewModel_invalidSubmitSetsFieldErrorsAndDoesNotLoad() = withAuthRepo("reg_vm.preferences_pb") { repo ->
        val vm = RegisterViewModel(repo)
        vm.onUsernameChange("pa k")
        vm.onEmailChange("budi@")
        vm.onPasswordChange("1234")
        vm.submit()

        val state = vm.uiState.value
        assertNotNull(state.usernameError)
        assertNotNull(state.emailError)
        assertNotNull(state.passwordError)
        assertFalse(state.loading)
    }

    private fun withAuthRepo(fileName: String, block: suspend (AuthRepository) -> Unit) = runBlocking {
        val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
        try {
            val file = tempFolder.newFile(fileName)
            val dataStore = PreferenceDataStoreFactory.create(scope = scope) { file }
            val session = SessionManager(dataStore = dataStore, scope = scope)
            withTimeout(3_000) {
                session.state.first { it !is SessionState.Unknown }
            }
            block(AuthRepository(api = DummyApiService(), session = session))
        } finally {
            scope.coroutineContext[Job]?.cancelAndJoin()
        }
    }

    private class DummyApiService : ApiService {
        override suspend fun login(body: LoginRequest): Response<LoginResponse> =
            throw UnsupportedOperationException()

        override suspend fun register(body: RegisterRequest): Response<RegisterResponse> =
            throw UnsupportedOperationException()

        override suspend fun getAll(): Response<ApiResponse<List<Hewan>>> =
            throw UnsupportedOperationException()

        override suspend fun getById(id: Int): Response<ApiResponse<Hewan>> =
            throw UnsupportedOperationException()

        override suspend fun create(body: HewanRequest): Response<ApiResponse<Hewan>> =
            throw UnsupportedOperationException()

        override suspend fun update(id: Int, body: HewanRequest): Response<ApiResponse<Hewan>> =
            throw UnsupportedOperationException()

        override suspend fun delete(id: Int): Response<MessageResponse> =
            throw UnsupportedOperationException()
    }
}
