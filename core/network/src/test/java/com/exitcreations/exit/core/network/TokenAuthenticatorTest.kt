package com.exitcreations.exit.core.network

import dagger.Lazy
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Protocol
import okhttp3.Request
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import java.util.concurrent.atomic.AtomicInteger

class TokenAuthenticatorTest {
    private lateinit var mockWebServer: MockWebServer
    private lateinit var authenticator: TokenAuthenticator
    private lateinit var bareClient: OkHttpClient
    private lateinit var provider: FakeTokenProvider

    @Before
    fun setup() {
        mockWebServer = MockWebServer()
        mockWebServer.start()

        provider = FakeTokenProvider("old_access", "old_refresh")
        bareClient = OkHttpClient.Builder().build()
        authenticator = TokenAuthenticator(
            tokenProvider = provider,
            bareOkHttpClient = { bareClient },
            json = Json { ignoreUnknownKeys = true }
        )
        
        AppConfig.apiBaseUrl = mockWebServer.url("/api/v1/").toString()
    }

    @After
    fun teardown() {
        mockWebServer.shutdown()
        AppConfig.apiBaseUrl = "http://localhost/"
    }

    @Test
    fun `refresh once on TOKEN_EXPIRED`() = runBlocking {
        mockWebServer.enqueue(MockResponse().setResponseCode(200).setBody("""{"access":"new_access"}"""))
        
        val request = Request.Builder().url(mockWebServer.url("/test")).header("Authorization", "Bearer old_access").build()
        val response = Response.Builder()
            .request(request)
            .protocol(Protocol.HTTP_1_1)
            .code(401)
            .message("Unauthorized")
            .body("""{"error":{"code":"TOKEN_EXPIRED"}}""".toResponseBody("application/json".toMediaType()))
            .build()
            
        val newRequest = authenticator.authenticate(null, response)
        
        assertNotNull(newRequest)
        assertEquals("Bearer new_access", newRequest?.header("Authorization"))
        assertEquals("1", newRequest?.header("X-Retried"))
        
        assertEquals("new_access", provider.getAccessToken())
    }

    @Test
    fun `expire on TOKEN_INVALID`() = runBlocking {
        val request = Request.Builder().url(mockWebServer.url("/test")).header("Authorization", "Bearer old_access").build()
        val response = Response.Builder()
            .request(request)
            .protocol(Protocol.HTTP_1_1)
            .code(401)
            .message("Unauthorized")
            .body("""{"error":{"code":"TOKEN_INVALID"}}""".toResponseBody("application/json".toMediaType()))
            .build()
            
        val newRequest = authenticator.authenticate(null, response)
        
        assertNull(newRequest)
        assertNull(provider.getAccessToken())
    }

    @Test
    fun `expire on refresh failure`() = runBlocking {
        mockWebServer.enqueue(MockResponse().setResponseCode(400).setBody("""{"error":{"code":"REFRESH_TOKEN_INVALID"}}"""))
        
        val request = Request.Builder().url(mockWebServer.url("/test")).header("Authorization", "Bearer old_access").build()
        val response = Response.Builder()
            .request(request)
            .protocol(Protocol.HTTP_1_1)
            .code(401)
            .message("Unauthorized")
            .body("""{"error":{"code":"TOKEN_EXPIRED"}}""".toResponseBody("application/json".toMediaType()))
            .build()
            
        val newRequest = authenticator.authenticate(null, response)
        
        assertNull(newRequest)
        assertNull(provider.getAccessToken())
    }

    class FakeTokenProvider(
        private var access: String? = null,
        private var refresh: String? = null
    ) : TokenProvider {
        override suspend fun getAccessToken() = access
        override suspend fun getRefreshToken() = refresh
        override suspend fun saveTokens(access: String, refresh: String) {
            this.access = access
            this.refresh = refresh
        }
        override suspend fun clearTokens() {
            this.access = null
            this.refresh = null
        }
    }
}
