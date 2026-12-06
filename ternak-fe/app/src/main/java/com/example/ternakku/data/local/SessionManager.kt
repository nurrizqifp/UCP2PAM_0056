package com.example.ternakku.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch
import java.io.IOException

private val Context.sessionDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "ternakku_session",
)

sealed interface SessionState {
    // Menandai sesi sedang dibaca dari DataStore supaya layar login tidak berkedip saat app dibuka.
    data object Unknown : SessionState

    data object LoggedOut : SessionState

    data class LoggedIn(
        val token: String,
        val username: String,
    ) : SessionState
}

class SessionManager internal constructor(
    private val dataStore: DataStore<Preferences>,
    scope: CoroutineScope,
) {
    constructor(context: Context) : this(
        dataStore = context.applicationContext.sessionDataStore,
        scope = CoroutineScope(SupervisorJob() + Dispatchers.IO),
    )

    private val tokenKey = stringPreferencesKey("auth_token")
    private val usernameKey = stringPreferencesKey("auth_username")

    private val _state = MutableStateFlow<SessionState>(SessionState.Unknown)
    val state: StateFlow<SessionState> = _state.asStateFlow()

    @Volatile
    private var cachedToken: String? = null

    init {
        scope.launch {
            dataStore.data
                .catch { error ->
                    if (error is IOException) {
                        emit(emptyPreferences())
                    } else {
                        throw error
                    }
                }
                .collect { prefs ->
                    val token = prefs[tokenKey]
                    val username = prefs[usernameKey].orEmpty()
                    if (token.isNullOrBlank()) {
                        cachedToken = null
                        _state.value = SessionState.LoggedOut
                    } else {
                        cachedToken = token
                        _state.value = SessionState.LoggedIn(token = token, username = username)
                    }
                }
        }
    }

    fun currentToken(): String? = cachedToken

    suspend fun save(token: String, username: String) {
        dataStore.edit { prefs ->
            prefs[tokenKey] = token
            prefs[usernameKey] = username
        }
        cachedToken = token
        _state.value = SessionState.LoggedIn(token = token, username = username)
    }

    suspend fun clear() {
        dataStore.edit { prefs ->
            prefs.remove(tokenKey)
            prefs.remove(usernameKey)
        }
        cachedToken = null
        _state.value = SessionState.LoggedOut
    }
}
