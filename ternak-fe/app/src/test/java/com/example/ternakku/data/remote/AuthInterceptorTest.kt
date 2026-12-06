package com.example.ternakku.data.remote

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import com.example.ternakku.data.local.SessionManager
import com.example.ternakku.data.local.SessionState
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import okhttp3.OkHttpClient
import okhttp3.Protocol
import okhttp3.Request
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class AuthInterceptorTest {

    @get:Rule
    val tempFolder = TemporaryFolder()

    @Test
    fun loggedIn_attachesBearerHeader() = withSession("attach.preferences_pb") { session ->
        session.save(token = "jwt-abc", username = "pakbudi")
        val captured = executeThroughInterceptor(
            session = session,
            url = "http://10.0.2.2:3000/api/v1/hewan",
            responseCode = 200,
        )

        assertEquals("Bearer jwt-abc", captured.header("Authorization"))
    }

    @Test
    fun loggedOut_doesNotAttachAuthorizationHeader() = withSession("no_token.preferences_pb") { session ->
        val captured = executeThroughInterceptor(
            session = session,
            url = "http://10.0.2.2:3000/api/v1/hewan",
            responseCode = 401,
        )

        assertNull(captured.header("Authorization"))
    }

    @Test
    fun nonAuth401And403_clearsSession() = withSession("clear_401_403.preferences_pb") { session ->
        session.save(token = "jwt-1", username = "pakbudi")
        executeThroughInterceptor(
            session = session,
            url = "http://10.0.2.2:3000/api/v1/hewan",
            responseCode = 401,
        )
        assertEquals(SessionState.LoggedOut, session.state.value)
        assertNull(session.currentToken())

        session.save(token = "jwt-2", username = "pakbudi")
        executeThroughInterceptor(
            session = session,
            url = "http://10.0.2.2:3000/api/v1/hewan/1",
            responseCode = 403,
        )
        assertEquals(SessionState.LoggedOut, session.state.value)
        assertNull(session.currentToken())
    }

    @Test
    fun authEndpoint401_doesNotClearSession() = withSession("keep_auth.preferences_pb") { session ->
        session.save(token = "jwt-active", username = "pakbudi")
        executeThroughInterceptor(
            session = session,
            url = "http://10.0.2.2:3000/api/v1/auth/login",
            responseCode = 401,
        )

        assertEquals(SessionState.LoggedIn("jwt-active", "pakbudi"), session.state.value)
        assertEquals("jwt-active", session.currentToken())
    }

    @Test
    fun networkModule_configuresTimeoutsAndApiService() = withSession("network.preferences_pb") { session ->
        val client = NetworkModule.provideOkHttpClient(session)
        assertEquals(15_000, client.connectTimeoutMillis)
        assertEquals(15_000, client.readTimeoutMillis)
        assertEquals(15_000, client.writeTimeoutMillis)

        val api = NetworkModule.provideApiService(session)
        assertNotNull(api)
    }

    private fun executeThroughInterceptor(
        session: SessionManager,
        url: String,
        responseCode: Int,
    ): Request {
        var capturedRequest: Request? = null
        val client = OkHttpClient.Builder()
            .addInterceptor(AuthInterceptor(session))
            .addInterceptor { chain ->
                capturedRequest = chain.request()
                Response.Builder()
                    .request(chain.request())
                    .protocol(Protocol.HTTP_1_1)
                    .code(responseCode)
                    .message("HTTP $responseCode")
                    .body("{}".toResponseBody(null))
                    .build()
            }
            .build()

        client.newCall(Request.Builder().url(url).build()).execute().close()
        return requireNotNull(capturedRequest)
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
}
