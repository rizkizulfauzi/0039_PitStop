package com.example.pitstop.data.local

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.runBlocking

data class Session(
    val accessToken: String,
    val refreshToken: String,
    val name: String,
    val email: String,
    val role: String
) {
    val isAdmin: Boolean get() = role.equals("Admin", ignoreCase = true)
}

private val Context.sessionDataStore by preferencesDataStore(name = "pitstop_session")

/** Penyimpanan sesi JWT memakai Jetpack DataStore (SRS 4.3). */
class TokenStorage(private val context: Context) {
    private val accessKey = stringPreferencesKey("access_token")
    private val refreshKey = stringPreferencesKey("refresh_token")
    private val nameKey = stringPreferencesKey("name")
    private val emailKey = stringPreferencesKey("email")
    private val roleKey = stringPreferencesKey("role")

    @Volatile
    private var cached: Session? = null

    val session: Flow<Session?> = context.sessionDataStore.data.map { prefs ->
        val access = prefs[accessKey]
        val refresh = prefs[refreshKey]
        if (access.isNullOrBlank() || refresh.isNullOrBlank()) {
            null
        } else {
            Session(
                accessToken = access,
                refreshToken = refresh,
                name = prefs[nameKey].orEmpty(),
                email = prefs[emailKey].orEmpty(),
                role = prefs[roleKey].orEmpty()
            )
        }
    }

    suspend fun current(): Session? = session.first()

    suspend fun save(session: Session) {
        cached = session
        context.sessionDataStore.edit { prefs ->
            prefs[accessKey] = session.accessToken
            prefs[refreshKey] = session.refreshToken
            prefs[nameKey] = session.name
            prefs[emailKey] = session.email
            prefs[roleKey] = session.role
        }
    }

    suspend fun saveTokens(accessToken: String, refreshToken: String) {
        val existing = current()
        save(
            Session(
                accessToken = accessToken,
                refreshToken = refreshToken,
                name = existing?.name.orEmpty(),
                email = existing?.email.orEmpty(),
                role = existing?.role.orEmpty()
            )
        )
    }

    suspend fun clear() {
        cached = null
        context.sessionDataStore.edit { it.clear() }
    }

    /** Dipakai interceptor OkHttp yang berjalan sinkron. */
    fun cachedAccess(): String? =
        cached?.accessToken ?: runBlocking { current()?.also { cached = it } }?.accessToken

    fun cachedRefresh(): String? =
        cached?.refreshToken ?: runBlocking { current()?.also { cached = it } }?.refreshToken

    fun clearBlocking() {
        cached = null
        runBlocking { context.sessionDataStore.edit { it.clear() } }
    }
}
