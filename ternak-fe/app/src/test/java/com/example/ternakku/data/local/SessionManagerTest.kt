package com.example.ternakku.data.local

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class SessionManagerTest {

    @get:Rule
    val tempFolder = TemporaryFolder()

    @Test
    fun initialEmptyStore_emitsLoggedOutAndNullToken() = runBlocking {
        val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
        try {
            val file = tempFolder.newFile("session_empty.preferences_pb")
            val dataStore = PreferenceDataStoreFactory.create(scope = scope) { file }
            val manager = SessionManager(dataStore = dataStore, scope = scope)

            val resolved = withTimeout(3_000) {
                manager.state.first { it !is SessionState.Unknown }
            }

            assertEquals(SessionState.LoggedOut, resolved)
            assertNull(manager.currentToken())
        } finally {
            scope.coroutineContext[Job]?.cancelAndJoin()
        }
    }

    @Test
    fun saveAndClear_updatesStateAndCurrentToken() = runBlocking {
        val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
        try {
            val file = tempFolder.newFile("session_save_clear.preferences_pb")
            val dataStore = PreferenceDataStoreFactory.create(scope = scope) { file }
            val manager = SessionManager(dataStore = dataStore, scope = scope)

            withTimeout(3_000) {
                manager.state.first { it !is SessionState.Unknown }
            }

            manager.save(token = "jwt-123", username = "pakbudi")
            assertEquals(SessionState.LoggedIn("jwt-123", "pakbudi"), manager.state.value)
            assertEquals("jwt-123", manager.currentToken())

            manager.clear()
            assertEquals(SessionState.LoggedOut, manager.state.value)
            assertNull(manager.currentToken())
        } finally {
            scope.coroutineContext[Job]?.cancelAndJoin()
        }
    }

    @Test
    fun newInstanceReadingPersistedFile_restoresLoggedInState() = runBlocking {
        val file = tempFolder.newFile("session_persist.preferences_pb")
        val scope1 = CoroutineScope(SupervisorJob() + Dispatchers.IO)
        try {
            val dataStore1 = PreferenceDataStoreFactory.create(scope = scope1) { file }
            val manager1 = SessionManager(dataStore = dataStore1, scope = scope1)
            withTimeout(3_000) {
                manager1.state.first { it !is SessionState.Unknown }
            }
            manager1.save(token = "jwt-persisted", username = "siti")
        } finally {
            scope1.coroutineContext[Job]?.cancelAndJoin()
        }

        val scope2 = CoroutineScope(SupervisorJob() + Dispatchers.IO)
        try {
            val dataStore2 = PreferenceDataStoreFactory.create(scope = scope2) { file }
            val manager2 = SessionManager(dataStore = dataStore2, scope = scope2)

            val restored = withTimeout(3_000) {
                manager2.state.first { it !is SessionState.Unknown }
            }

            assertEquals(SessionState.LoggedIn("jwt-persisted", "siti"), restored)
            assertEquals("jwt-persisted", manager2.currentToken())
        } finally {
            scope2.coroutineContext[Job]?.cancelAndJoin()
        }
    }
}
