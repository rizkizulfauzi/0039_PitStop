package com.example.pitstop.ui.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.pitstop.data.model.CustomerDto
import com.example.pitstop.data.model.CustomerRequest
import com.example.pitstop.data.model.VehicleDto
import com.example.pitstop.data.model.VehicleRequest
import com.example.pitstop.data.repository.PitStopRepository
import kotlinx.coroutines.launch

class CustomerViewModel(private val repository: PitStopRepository) : ViewModel() {
    var customers by mutableStateOf<List<CustomerDto>>(emptyList())
        private set
    var loading by mutableStateOf(false)
        private set
    var error by mutableStateOf<String?>(null)
        private set
    var saving by mutableStateOf(false)
        private set
    var query by mutableStateOf("")

    fun load() {
        viewModelScope.launch {
            loading = true
            error = null
            try {
                customers = repository.customers(query.ifBlank { null })
            } catch (e: Exception) {
                error = e.message
            } finally {
                loading = false
            }
        }
    }

    fun save(id: String?, request: CustomerRequest, onSaved: () -> Unit) {
        if (request.name.isBlank() || request.phone.isBlank()) {
            error = "Nama dan nomor telepon wajib diisi"
            return
        }
        viewModelScope.launch {
            saving = true
            error = null
            try {
                if (id == null) repository.createCustomer(request) else repository.updateCustomer(id, request)
                onSaved()
                load()
            } catch (e: Exception) {
                error = e.message
            } finally {
                saving = false
            }
        }
    }

    fun delete(id: String) {
        viewModelScope.launch {
            error = null
            try {
                repository.deleteCustomer(id)
                load()
            } catch (e: Exception) {
                error = e.message
            }
        }
    }

    suspend fun loadOne(id: String): CustomerDto? = runCatching { repository.customer(id) }.getOrNull()

    fun clearError() {
        error = null
    }
}

class VehicleViewModel(private val repository: PitStopRepository) : ViewModel() {
    var vehicles by mutableStateOf<List<VehicleDto>>(emptyList())
        private set
    var loading by mutableStateOf(false)
        private set
    var error by mutableStateOf<String?>(null)
        private set
    var saving by mutableStateOf(false)
        private set

    fun load(customerId: String? = null) {
        viewModelScope.launch {
            loading = true
            error = null
            try {
                vehicles = repository.vehicles(customerId = customerId)
            } catch (e: Exception) {
                error = e.message
            } finally {
                loading = false
            }
        }
    }

    fun save(id: String?, request: VehicleRequest, onSaved: () -> Unit) {
        if (request.plateNumber.isBlank() || request.brand.isBlank() || request.model.isBlank()) {
            error = "Nomor polisi, merek, dan model wajib diisi"
            return
        }
        if (request.year < 1980) {
            error = "Tahun kendaraan minimal 1980"
            return
        }
        viewModelScope.launch {
            saving = true
            error = null
            try {
                if (id == null) repository.createVehicle(request) else repository.updateVehicle(id, request)
                onSaved()
            } catch (e: Exception) {
                error = e.message
            } finally {
                saving = false
            }
        }
    }

    fun delete(id: String, customerId: String?) {
        viewModelScope.launch {
            error = null
            try {
                repository.deleteVehicle(id)
                load(customerId)
            } catch (e: Exception) {
                error = e.message
            }
        }
    }

    fun clearError() {
        error = null
    }
}
