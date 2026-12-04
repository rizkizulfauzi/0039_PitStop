package com.example.pitstop.ui.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.pitstop.data.local.Session
import com.example.pitstop.data.repository.PitStopRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface SessionState {
    data object Loading : SessionState
    data object LoggedOut : SessionState
    data class LoggedIn(val session: Session) : SessionState
}

class AuthViewModel(private val repository: PitStopRepository) : ViewModel() {

    val sessionState: StateFlow<SessionState> = repository.session
        .map { session -> if (session == null) SessionState.LoggedOut else SessionState.LoggedIn(session) }
        .stateIn(viewModelScope, SharingStarted.Eagerly, SessionState.Loading)

    var loading by mutableStateOf(false)
        private set
    var error by mutableStateOf<String?>(null)
        private set
    var notice by mutableStateOf<String?>(null)
        private set

    fun login(email: String, password: String, onSuccess: () -> Unit) {
        if (email.isBlank() || password.isBlank()) {
            error = "Email dan kata sandi wajib diisi"
            return
        }
        if (password.length < 8) {
            error = "Kata sandi minimal 8 karakter"
            return
        }
        viewModelScope.launch {
            loading = true
            error = null
            try {
                repository.login(email, password)
                onSuccess()
            } catch (e: Exception) {
                error = e.message ?: "Login gagal"
            } finally {
                loading = false
            }
        }
    }

    fun register(name: String, email: String, password: String, confirm: String, onSuccess: () -> Unit) {
        if (name.isBlank() || email.isBlank() || password.isBlank()) {
            error = "Semua kolom wajib diisi"
            return
        }
        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches()) {
            error = "Format email tidak valid"
            return
        }
        if (password.length < 8) {
            error = "Kata sandi minimal 8 karakter"
            return
        }
        if (password != confirm) {
            error = "Konfirmasi kata sandi tidak sama"
            return
        }
        viewModelScope.launch {
            loading = true
            error = null
            try {
                notice = repository.register(name, email, password)
                onSuccess()
            } catch (e: Exception) {
                error = e.message ?: "Registrasi gagal"
            } finally {
                loading = false
            }
        }
    }

    fun logout(onDone: () -> Unit) {
        viewModelScope.launch {
            repository.logout()
            onDone()
        }
    }

    fun clearMessages() {
        error = null
        notice = null
    }
}
