package com.example.ternakku.data.repository

import com.example.ternakku.data.local.SessionManager
import com.example.ternakku.data.remote.ApiService
import com.example.ternakku.data.remote.LoginRequest
import com.example.ternakku.data.remote.RegisterRequest
import com.example.ternakku.data.remote.RegisterResponse
import com.example.ternakku.data.remote.UserDto

class AuthRepository(
    private val api: ApiService,
    private val session: SessionManager,
    private val onLogout: () -> Unit = {},
) {
    suspend fun login(email: String, password: String): Result<UserDto> {
        val res = safeCall { api.login(LoginRequest(email.trim(), password)) }
            .getOrElse { return Result.failure(it) }
        session.save(token = res.token, username = res.user.username)
        return Result.success(res.user)
    }

    suspend fun register(username: String, email: String, password: String): Result<RegisterResponse> {
        return safeCall {
            api.register(
                RegisterRequest(
                    username = username.trim(),
                    email = email.trim(),
                    password = password,
                ),
            )
        }
    }

    suspend fun logout() {
        session.clear()
        onLogout()
    }
}
