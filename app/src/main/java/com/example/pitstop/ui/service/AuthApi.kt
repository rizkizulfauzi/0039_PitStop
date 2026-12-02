package com.example.pitstop.ui.service

import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

object AuthApi {
    private const val BASE_URL = "http://10.0.2.2:3000/api/v1/auth"

    fun login(email: String, password: String): Int = request("/login", "email" to email, "password" to password).first

    fun register(name: String, email: String, password: String): Int = request(
        "/register", "name" to name, "email" to email, "password" to password
    ).first

    private fun request(path: String, vararg fields: Pair<String, String>): Pair<Int, String> {
        val connection = (URL(BASE_URL + path).openConnection() as HttpURLConnection).apply {
            requestMethod = "POST"
            connectTimeout = 8_000
            readTimeout = 8_000
            doOutput = true
            setRequestProperty("Content-Type", "application/json")
        }
        return try {
            connection.outputStream.use { it.write(JSONObject(fields.toMap()).toString().toByteArray()) }
            val body = (if (connection.responseCode in 200..299) connection.inputStream else connection.errorStream)
                ?.bufferedReader()?.use { it.readText() }.orEmpty()
            connection.responseCode to body
        } finally { connection.disconnect() }
    }
}
