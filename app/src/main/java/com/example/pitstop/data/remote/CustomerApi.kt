package com.example.pitstop.data.remote

import com.example.pitstop.data.local.TokenStorage
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

data class Customer(val id: Int, val name: String, val phone: String, val email: String?, val address: String?)

class CustomerApi(private val tokens: TokenStorage) {
    private val base = "http://127.0.0.1:3000/api/v1/customers"
    fun list(): List<Customer> = request("GET").let { JSONArray(it.body).toList() }
    fun create(name: String, phone: String, email: String, address: String): Customer = request("POST", JSONObject(mapOf("name" to name, "phone" to phone, "email" to email, "address" to address))).let { customerFrom(JSONObject(it.body)) }
    fun update(id: Int, name: String, phone: String, email: String, address: String): Customer = request("PUT/$id", JSONObject(mapOf("name" to name, "phone" to phone, "email" to email, "address" to address))).let { customerFrom(JSONObject(it.body)) }
    fun delete(id: Int) { request("DELETE/$id") }
    private fun request(method: String, body: JSONObject? = null): Result { val c=(URL(base+if(method.contains('/'))"/${method.substringAfter('/')}" else "").openConnection() as HttpURLConnection).apply { requestMethod=method.substringBefore('/'); connectTimeout=8000; readTimeout=8000; setRequestProperty("Authorization", "Bearer ${tokens.accessToken}"); if(body!=null){doOutput=true;setRequestProperty("Content-Type","application/json");outputStream.use{it.write(body.toString().toByteArray())}} }; return try { val text=(if(c.responseCode in 200..299)c.inputStream else c.errorStream)?.bufferedReader()?.use{it.readText()}.orEmpty(); if(c.responseCode !in 200..299) error("HTTP ${c.responseCode}"); Result(text) } finally { c.disconnect() } }
    private data class Result(val body:String)
}
private fun JSONArray.toList() = (0 until length()).map { customerFrom(getJSONObject(it)) }
private fun customerFrom(j: JSONObject) = Customer(j.optInt("id"),j.optString("name"),j.optString("phone"),j.optString("email").takeIf{it.isNotBlank()},j.optString("address").takeIf{it.isNotBlank()})
