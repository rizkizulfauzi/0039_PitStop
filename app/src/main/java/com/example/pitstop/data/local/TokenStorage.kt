package com.example.pitstop.data.local

import android.content.Context

class TokenStorage(context: Context) {
    private val prefs = context.getSharedPreferences("pitstop_auth", Context.MODE_PRIVATE)
    val accessToken: String? get() = prefs.getString("accessToken", null)
    val refreshToken: String? get() = prefs.getString("refreshToken", null)

    fun save(accessToken: String, refreshToken: String) {
        prefs.edit().putString("accessToken", accessToken).putString("refreshToken", refreshToken).apply()
    }

    fun clear() = prefs.edit().clear().apply()
}
