package com.example.pitstop.ui.viewmodel

import android.app.Application
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.AndroidViewModel
import com.example.pitstop.data.local.TokenStorage
import com.example.pitstop.data.remote.Customer
import com.example.pitstop.data.remote.CustomerApi
import kotlin.concurrent.thread

class CustomerViewModel(app: Application) : AndroidViewModel(app) {
    private val api = CustomerApi(TokenStorage(app))
    val customers = mutableStateListOf<Customer>()
    var loading by mutableStateOf(false)
    var error by mutableStateOf<String?>(null)

    fun load() { loading = true; thread { runCatching { api.list() }.onSuccess { list -> customers.clear(); customers.addAll(list) }.onFailure { error = it.message }; loading = false } }
    fun create(name: String, phone: String, email: String, address: String, done: () -> Unit) { thread { runCatching { api.create(name, phone, email, address) }.onSuccess { customers.add(0, it); done() }.onFailure { error = it.message } } }
    fun delete(id: Int) { thread { runCatching { api.delete(id) }.onSuccess { customers.removeAll { it.id == id } }.onFailure { error = it.message } } }
}
