package com.example.ternakku.data.remote

import com.example.ternakku.data.local.SessionManager
import kotlinx.coroutines.runBlocking
import okhttp3.Interceptor
import okhttp3.Response

class AuthInterceptor(
    private val session: SessionManager,
) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val original = chain.request()
        val token = session.currentToken()

        val request = if (!token.isNullOrBlank()) {
            original.newBuilder()
                .header("Authorization", "Bearer $token")
                .build()
        } else {
            original
        }

        val response = chain.proceed(request)

        if (response.code == 401 || response.code == 403) {
            val isAuthEndpoint = original.url.encodedPath.contains("/auth/")
            if (!isAuthEndpoint) {
                runCatching {
                    runBlocking { session.clear() }
                }
            }
        }

        return response
    }
}
