package com.financecore.app.data.sync

import android.content.Context
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.util.UUID

private val Context.syncDataStore by preferencesDataStore(name = "finance_sync_prefs")

data class SyncPrefsState(
    val serverBaseUrl: String = "http://192.168.1.100:8000",
    val authToken: String? = null,
    val deviceId: String = "",
    val userName: String? = null,
    val userEmail: String? = null,
    val lastPulledAt: String? = null,
    val lastSyncAt: String? = null,
    val lastSyncSummary: String? = null,
)

class SyncPreferences(private val context: Context) {

    private object Keys {
        val SERVER_URL = stringPreferencesKey("server_base_url")
        val AUTH_TOKEN = stringPreferencesKey("auth_token")
        val DEVICE_ID = stringPreferencesKey("device_id")
        val USER_NAME = stringPreferencesKey("user_name")
        val USER_EMAIL = stringPreferencesKey("user_email")
        val LAST_PULLED_AT = stringPreferencesKey("last_pulled_at")
        val LAST_SYNC_AT = stringPreferencesKey("last_sync_at")
        val LAST_SYNC_SUMMARY = stringPreferencesKey("last_sync_summary")
    }

    val state: Flow<SyncPrefsState> = context.syncDataStore.data.map { prefs ->
        prefs.toState()
    }

    suspend fun getOrCreateDeviceId(): String {
        val current = context.syncDataStore.data.first()[Keys.DEVICE_ID]
        if (!current.isNullOrBlank()) return current

        val generated = "android-${UUID.randomUUID()}"
        context.syncDataStore.edit { it[Keys.DEVICE_ID] = generated }
        return generated
    }

    suspend fun currentState(): SyncPrefsState {
        getOrCreateDeviceId()
        return context.syncDataStore.data.first().toState()
    }

    suspend fun setServerBaseUrl(url: String) {
        val normalized = url.trim().trimEnd('/')
        context.syncDataStore.edit { it[Keys.SERVER_URL] = normalized }
    }

    suspend fun saveAuthSession(token: String, name: String, email: String) {
        context.syncDataStore.edit {
            it[Keys.AUTH_TOKEN] = token
            it[Keys.USER_NAME] = name
            it[Keys.USER_EMAIL] = email
        }
    }

    suspend fun clearAuthSession() {
        context.syncDataStore.edit {
            it.remove(Keys.AUTH_TOKEN)
            it.remove(Keys.USER_NAME)
            it.remove(Keys.USER_EMAIL)
        }
    }

    suspend fun updateSyncCheckpoint(lastPulledAt: String?, summary: String) {
        context.syncDataStore.edit {
            if (lastPulledAt != null) {
                it[Keys.LAST_PULLED_AT] = lastPulledAt
            }
            it[Keys.LAST_SYNC_AT] = SyncConstants.nowIsoUtc()
            it[Keys.LAST_SYNC_SUMMARY] = summary
        }
    }

    private fun Preferences.toState(): SyncPrefsState = SyncPrefsState(
        serverBaseUrl = this[Keys.SERVER_URL] ?: "http://192.168.1.100:8000",
        authToken = this[Keys.AUTH_TOKEN],
        deviceId = this[Keys.DEVICE_ID] ?: "",
        userName = this[Keys.USER_NAME],
        userEmail = this[Keys.USER_EMAIL],
        lastPulledAt = this[Keys.LAST_PULLED_AT],
        lastSyncAt = this[Keys.LAST_SYNC_AT],
        lastSyncSummary = this[Keys.LAST_SYNC_SUMMARY],
    )
}
