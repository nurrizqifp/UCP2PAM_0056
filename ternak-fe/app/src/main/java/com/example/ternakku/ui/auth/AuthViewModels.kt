package com.example.ternakku.ui.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ternakku.data.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

private val EmailRegex = Regex("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")

internal fun validateUsername(raw: String): String? {
    val trimmed = raw.trim()
    return when {
        trimmed.isEmpty() -> "Username wajib diisi."
        trimmed.length < 3 -> "Username minimal 3 karakter."
        trimmed.any { it.isWhitespace() } -> "Username tidak boleh mengandung spasi."
        else -> null
    }
}

internal fun validateEmail(raw: String): String? {
    val trimmed = raw.trim()
    return when {
        trimmed.isEmpty() -> "Email wajib diisi."
        !EmailRegex.matches(trimmed) -> "Format email tidak valid."
        else -> null
    }
}

internal fun validatePassword(raw: String): String? {
    return when {
        raw.isEmpty() -> "Kata sandi wajib diisi."
        raw.length < 8 -> "Kata sandi minimal 8 karakter."
        else -> null
    }
}

data class LoginUiState(
    val email: String = "",
    val password: String = "",
    val emailError: String? = null,
    val passwordError: String? = null,
    val serverError: String? = null,
    val loading: Boolean = false,
    val success: Boolean = false,
)

class LoginViewModel(
    private val authRepository: AuthRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    fun onEmailChange(value: String) {
        _uiState.update {
            it.copy(email = value, emailError = null, serverError = null)
        }
    }

    fun onPasswordChange(value: String) {
        _uiState.update {
            it.copy(password = value, passwordError = null, serverError = null)
        }
    }

    fun clearServerError() {
        _uiState.update { it.copy(serverError = null) }
    }

    fun submit() {
        val current = _uiState.value
        if (current.loading) return

        val emailError = validateEmail(current.email)
        val passwordError = validatePassword(current.password)

        if (emailError != null || passwordError != null) {
            _uiState.update {
                it.copy(
                    emailError = emailError,
                    passwordError = passwordError,
                    serverError = null,
                )
            }
            return
        }

        _uiState.update { it.copy(loading = true, serverError = null) }
        viewModelScope.launch {
            authRepository.login(current.email, current.password)
                .onSuccess {
                    _uiState.update { it.copy(loading = false, success = true) }
                }
                .onFailure { error ->
                    _uiState.update {
                        it.copy(
                            loading = false,
                            serverError = error.message ?: "Gagal masuk ke katalog.",
                        )
                    }
                }
        }
    }
}

data class RegisterUiState(
    val username: String = "",
    val email: String = "",
    val password: String = "",
    val usernameError: String? = null,
    val emailError: String? = null,
    val passwordError: String? = null,
    val serverError: String? = null,
    val loading: Boolean = false,
    val registered: Boolean = false,
)

class RegisterViewModel(
    private val authRepository: AuthRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(RegisterUiState())
    val uiState: StateFlow<RegisterUiState> = _uiState.asStateFlow()

    fun onUsernameChange(value: String) {
        _uiState.update {
            it.copy(username = value, usernameError = null, serverError = null)
        }
    }

    fun onEmailChange(value: String) {
        _uiState.update {
            it.copy(email = value, emailError = null, serverError = null)
        }
    }

    fun onPasswordChange(value: String) {
        _uiState.update {
            it.copy(password = value, passwordError = null, serverError = null)
        }
    }

    fun consumeRegistered() {
        _uiState.update { it.copy(registered = false) }
    }

    fun submit() {
        val current = _uiState.value
        if (current.loading) return

        val usernameError = validateUsername(current.username)
        val emailError = validateEmail(current.email)
        val passwordError = validatePassword(current.password)

        if (usernameError != null || emailError != null || passwordError != null) {
            _uiState.update {
                it.copy(
                    usernameError = usernameError,
                    emailError = emailError,
                    passwordError = passwordError,
                    serverError = null,
                )
            }
            return
        }

        _uiState.update { it.copy(loading = true, serverError = null) }
        viewModelScope.launch {
            authRepository.register(current.username, current.email, current.password)
                .onSuccess {
                    _uiState.update { it.copy(loading = false, registered = true) }
                }
                .onFailure { error ->
                    _uiState.update {
                        it.copy(
                            loading = false,
                            serverError = error.message ?: "Gagal mendaftarkan akun.",
                        )
                    }
                }
        }
    }
}
