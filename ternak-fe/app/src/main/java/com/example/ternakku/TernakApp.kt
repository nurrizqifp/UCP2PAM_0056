package com.example.ternakku

import android.app.Application
import com.example.ternakku.data.local.SessionManager
import com.example.ternakku.data.remote.ApiService
import com.example.ternakku.data.remote.NetworkModule
import com.example.ternakku.data.repository.AuthRepository
import com.example.ternakku.data.repository.HewanRepository

class TernakApp : Application() {

    lateinit var sessionManager: SessionManager
        private set

    lateinit var apiService: ApiService
        private set

    lateinit var hewanRepository: HewanRepository
        private set

    lateinit var authRepository: AuthRepository
        private set

    override fun onCreate() {
        super.onCreate()
        sessionManager = SessionManager(this)
        apiService = NetworkModule.provideApiService(sessionManager)
        hewanRepository = HewanRepository(apiService)
        authRepository = AuthRepository(
            api = apiService,
            session = sessionManager,
            onLogout = { hewanRepository.clearCache() },
        )
    }
}
