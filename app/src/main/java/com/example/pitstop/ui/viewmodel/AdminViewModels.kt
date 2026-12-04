package com.example.pitstop.ui.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.pitstop.data.model.UserDto
import com.example.pitstop.data.model.UserRequest
import com.example.pitstop.data.model.UserUpdateRequest
import com.example.pitstop.data.repository.PitStopRepository
import kotlinx.coroutines.launch

class UserViewModel(private val repository: PitStopRepository) : ViewModel() {
    var items by mutableStateOf<List<UserDto>>(emptyList())
        private set
    var loading by mutableStateOf(false)
        private set
    var saving by mutableStateOf(false)
        private set
    var error by mutableStateOf<String?>(null)
        private set
    var notice by mutableStateOf<String?>(null)
        private set
    var query by mutableStateOf("")

    fun load() {
        viewModelScope.launch {
            loading = true
            error = null
            try {
                items = repository.users(query.ifBlank { null })
            } catch (e: Exception) {
                error = e.message
            } finally {
                loading = false
            }
        }
    }

    fun create(name: String, email: String, password: String, role: String, onSaved: () -> Unit) {
        if (name.isBlank() || email.isBlank() || password.length < 8) {
            error = "Nama, email, dan kata sandi minimal 8 karakter wajib diisi"
            return
        }
        viewModelScope.launch {
            saving = true
            error = null
            try {
                repository.createUser(UserRequest(name.trim(), email.trim(), password, role))
                notice = "Akun baru berhasil dibuat"
                onSaved()
                load()
            } catch (e: Exception) {
                error = e.message
            } finally {
                saving = false
            }
        }
    }

    fun setActive(user: UserDto, active: Boolean) {
        viewModelScope.launch {
            error = null
            try {
                repository.updateUser(
                    user.id,
                    UserUpdateRequest(user.name, user.email, user.role, active)
                )
                notice = if (active) "Akun ${user.name} diaktifkan" else "Akun ${user.name} dinonaktifkan"
                load()
            } catch (e: Exception) {
                error = e.message
            }
        }
    }

    fun setRole(user: UserDto, role: String) {
        viewModelScope.launch {
            error = null
            try {
                repository.updateUser(
                    user.id,
                    UserUpdateRequest(user.name, user.email, role, user.isActive)
                )
                notice = "Peran ${user.name} diubah menjadi $role"
                load()
            } catch (e: Exception) {
                error = e.message
            }
        }
    }

    fun delete(id: String) {
        viewModelScope.launch {
            error = null
            try {
                repository.deleteUser(id)
                notice = "Akun dihapus"
                load()
            } catch (e: Exception) {
                error = e.message
            }
        }
    }

    fun clearMessages() {
        error = null
        notice = null
    }
}

class ExportViewModel(
    private val repository: PitStopRepository,
    private val csvExport: com.example.pitstop.utils.CsvExport
) : ViewModel() {
    var loading by mutableStateOf(false)
        private set
    var error by mutableStateOf<String?>(null)
        private set
    var lastFile by mutableStateOf<String?>(null)
        private set

    fun exportSpareParts(onReady: (android.net.Uri) -> Unit) {
        viewModelScope.launch {
            loading = true
            error = null
            try {
                val bytes = repository.exportSparePartsCsv()
                val uri = csvExport.save("pitstop-sparepart.csv", bytes)
                lastFile = "pitstop-sparepart.csv"
                onReady(uri)
            } catch (e: Exception) {
                error = e.message
            } finally {
                loading = false
            }
        }
    }

    fun exportServices(from: String?, to: String?, onReady: (android.net.Uri) -> Unit) {
        viewModelScope.launch {
            loading = true
            error = null
            try {
                val bytes = repository.exportServicesCsv(from, to)
                val uri = csvExport.save("pitstop-servis.csv", bytes)
                lastFile = "pitstop-servis.csv"
                onReady(uri)
            } catch (e: Exception) {
                error = e.message
            } finally {
                loading = false
            }
        }
    }

    fun share(uri: android.net.Uri, name: String) = csvExport.share(uri, name)
}
