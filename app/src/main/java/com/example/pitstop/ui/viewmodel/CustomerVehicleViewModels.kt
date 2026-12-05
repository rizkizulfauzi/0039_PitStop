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
    var total by mutableStateOf(0)
        private set
    var page by mutableStateOf(1)
        private set
    var loading by mutableStateOf(false)
        private set
    var loadingMore by mutableStateOf(false)
        private set
    var error by mutableStateOf<String?>(null)
        private set
    var saving by mutableStateOf(false)
        private set
    var query by mutableStateOf("")

    private val pageSize = 20

    fun load() {
        page = 1
        viewModelScope.launch {
            loading = true
            error = null
            try {
                val result = repository.customers(query.ifBlank { null }, 1, pageSize)
                customers = result.items
                total = result.total
            } catch (e: Exception) {
                error = e.message
            } finally {
                loading = false
            }
        }
    }

    fun loadMore() {
        if (loading || loadingMore || customers.size >= total) return
        viewModelScope.launch {
            loadingMore = true
            try {
                val next = page + 1
                val result = repository.customers(query.ifBlank { null }, next, pageSize)
                customers = customers + result.items
                page = next
                total = result.total
            } catch (e: Exception) {
                error = e.message
            } finally {
                loadingMore = false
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
    var total by mutableStateOf(0)
        private set
    var page by mutableStateOf(1)
        private set
    var loading by mutableStateOf(false)
        private set
    var loadingMore by mutableStateOf(false)
        private set
    var error by mutableStateOf<String?>(null)
        private set
    var saving by mutableStateOf(false)
        private set
    var detail by mutableStateOf<VehicleDto?>(null)
        private set

    private val pageSize = 20
    private var lastCustomerId: String? = null

    fun load(customerId: String? = null) {
        lastCustomerId = customerId
        page = 1
        viewModelScope.launch {
            loading = true
            error = null
            try {
                val result = repository.vehicles(customerId = customerId, page = 1, limit = pageSize)
                vehicles = result.items
                total = result.total
            } catch (e: Exception) {
                error = e.message
            } finally {
                loading = false
            }
        }
    }

    fun loadMore() {
        if (loading || loadingMore || vehicles.size >= total) return
        viewModelScope.launch {
            loadingMore = true
            try {
                val next = page + 1
                val result = repository.vehicles(customerId = lastCustomerId, page = next, limit = pageSize)
                vehicles = vehicles + result.items
                page = next
                total = result.total
            } catch (e: Exception) {
                error = e.message
            } finally {
                loadingMore = false
            }
        }
    }

    fun loadDetail(id: String) {
        viewModelScope.launch {
            error = null
            try {
                detail = repository.vehicle(id)
            } catch (e: Exception) {
                error = e.message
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
