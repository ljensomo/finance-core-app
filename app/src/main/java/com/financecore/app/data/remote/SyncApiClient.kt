package com.financecore.app.data.remote

import com.financecore.app.data.remote.dto.LoginRequestDto
import com.financecore.app.data.remote.dto.LoginResponseDto
import com.financecore.app.data.remote.dto.PingResponseDto
import com.financecore.app.data.remote.dto.PullResponseDto
import com.financecore.app.data.remote.dto.PushRequestDto
import com.financecore.app.data.remote.dto.PushResponseDto
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import okhttp3.HttpUrl.Companion.toHttpUrl
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.IOException
import java.util.concurrent.TimeUnit

class SyncApiException(val statusCode: Int, message: String) : IOException(message)

class SyncApiClient {
    val json: Json = Json {
        ignoreUnknownKeys = true
        explicitNulls = true
        encodeDefaults = true
    }

    private val client: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(5, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .build()

    private val jsonMediaType = "application/json; charset=utf-8".toMediaType()

    suspend fun ping(baseUrl: String): PingResponseDto = withContext(Dispatchers.IO) {
        val request = Request.Builder()
            .url("${baseUrl.trimEnd('/')}/api/sync/ping")
            .get()
            .header("Accept", "application/json")
            .build()

        execute(request)
    }

    suspend fun login(baseUrl: String, body: LoginRequestDto): LoginResponseDto = withContext(Dispatchers.IO) {
        val payload = json.encodeToString(body).toRequestBody(jsonMediaType)
        val request = Request.Builder()
            .url("${baseUrl.trimEnd('/')}/api/sync/auth/login")
            .post(payload)
            .header("Accept", "application/json")
            .build()

        execute(request)
    }

    suspend fun push(baseUrl: String, token: String, body: PushRequestDto): PushResponseDto = withContext(Dispatchers.IO) {
        val payload = json.encodeToString(body).toRequestBody(jsonMediaType)
        val request = Request.Builder()
            .url("${baseUrl.trimEnd('/')}/api/sync/push")
            .post(payload)
            .header("Accept", "application/json")
            .header("Authorization", "Bearer $token")
            .build()

        execute(request)
    }

    suspend fun pull(
        baseUrl: String,
        token: String,
        since: String?,
        cursor: String?,
        limit: Int = 500,
    ): PullResponseDto = withContext(Dispatchers.IO) {
        val urlBuilder = "${baseUrl.trimEnd('/')}/api/sync/pull".toHttpUrl().newBuilder()
            .addQueryParameter("limit", limit.toString())
        if (!since.isNullOrBlank()) {
            urlBuilder.addQueryParameter("since", since)
        }
        if (!cursor.isNullOrBlank()) {
            urlBuilder.addQueryParameter("cursor", cursor)
        }

        val request = Request.Builder()
            .url(urlBuilder.build())
            .get()
            .header("Accept", "application/json")
            .header("Authorization", "Bearer $token")
            .build()

        execute(request)
    }

    private inline fun <reified T> execute(request: Request): T {
        client.newCall(request).execute().use { response ->
            val raw = response.body?.string().orEmpty()
            if (!response.isSuccessful) {
                throw SyncApiException(
                    response.code,
                    "HTTP ${response.code}: ${raw.ifBlank { response.message }}"
                )
            }
            return json.decodeFromString(raw)
        }
    }
}
