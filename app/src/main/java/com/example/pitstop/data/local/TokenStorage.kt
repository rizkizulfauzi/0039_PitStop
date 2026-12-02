package com.example.pitstop.data.local

import android.content.Context

class TokenStorage(context: Context) {
    private val prefs = context.getSharedPreferences("pitstop_auth", Context.MODE_PRIVATE)
    val accessToken: String? get() = prefs.getString("accessToken", null)
    val refreshToken: String? get() = prefs.getString("refreshToken", null)
    val name: String get() = prefs.getString("name", "") ?: ""
    val email: String get() = prefs.getString("email", "") ?: ""
    val role: String get() = prefs.getString("role", "") ?: ""

    fun save(accessToken: String, refreshToken: String, name: String = "", email: String = "", role: String = "") {
        prefs.edit().putString("accessToken", accessToken).putString("refreshToken", refreshToken)
            .putString("name", name).putString("email", email).putString("role", role).apply()
    }

    fun clear() = prefs.edit().clear().apply()
}
