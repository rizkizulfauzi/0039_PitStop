package com.example.pitstop.ui.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.pitstop.data.model.ServiceDetailDto
import com.example.pitstop.data.model.ServiceDto
import com.example.pitstop.data.model.ServiceRequest
import com.example.pitstop.data.model.SparePartDto
import com.example.pitstop.data.model.VehicleDto
import com.example.pitstop.data.repository.PitStopRepository
import kotlinx.coroutines.launch

class ServiceViewModel(private val repository: PitStopRepository) : ViewModel() {
    var items by mutableStateOf<List<ServiceDto>>(emptyList())
        private set
    var total by mutableStateOf(0)
        private set
    var page by mutableStateOf(1)
        private set
    var loading by mutableStateOf(false)
        private set
    var loadingMore by mutableStateOf(false)
        private set
    var detail by mutableStateOf<ServiceDetailDto?>(null)
        private set
    var detailLoading by mutableStateOf(false)
        private set
    var saving by mutableStateOf(false)
        private set
    var error by mutableStateOf<String?>(null)
        private set
    var notice by mutableStateOf<String?>(null)
        private set
    var query by mutableStateOf("")

    var vehicles by mutableStateOf<List<VehicleDto>>(emptyList())
        private set
    var spareParts by mutableStateOf<List<SparePartDto>>(emptyList())
        private set
    var optionsLoading by mutableStateOf(false)
        private set

    private val pageSize = 20

    fun load() {
        page = 1
        viewModelScope.launch {
            loading = true
            error = null
            try {
                val result = repository.services(query.ifBlank { null }, page = 1, limit = pageSize)
                items = result.items
                total = result.total
            } catch (e: Exception) {
                error = e.message
            } finally {
                loading = false
            }
        }
    }

    fun loadMore() {
        if (loading || loadingMore || items.size >= total) return
        viewModelScope.launch {
            loadingMore = true
            try {
                val next = page + 1
                val result = repository.services(query.ifBlank { null }, page = next, limit = pageSize)
                items = items + result.items
                page = next
                total = result.total
            } catch (e: Exception) {
                error = e.message
            } finally {
                loadingMore = false
            }
        }
    }

    fun loadFormOptions() {
        viewModelScope.launch {
            optionsLoading = true
            try {
                vehicles = repository.vehicles(limit = 200).items
                spareParts = repository.spareParts(limit = 200).items
            } catch (e: Exception) {
                error = e.message
            } finally {
                optionsLoading = false
            }
        }
    }

    fun loadDetail(id: String) {
        viewModelScope.launch {
            detailLoading = true
            error = null
            try {
                detail = repository.service(id)
            } catch (e: Exception) {
                error = e.message
            } finally {
                detailLoading = false
            }
        }
    }

    fun attachPhoto(serviceId: String, photoPath: String?, onDone: () -> Unit = {}) {
        viewModelScope.launch {
            saving = true
            error = null
            try {
                detail = repository.updateServicePhoto(serviceId, photoPath)
                notice = if (photoPath == null) "Foto bukti dilepas" else "Foto bukti tersimpan"
                onDone()
            } catch (e: Exception) {
                error = e.message
            } finally {
                saving = false
            }
        }
    }

    fun create(request: ServiceRequest, onSaved: (ServiceDetailDto) -> Unit) {
        if (request.vehicleId.isBlank()) {
            error = "Kendaraan wajib dipilih"
            return
        }
        if (request.serviceType.isBlank()) {
            error = "Jenis layanan wajib diisi"
            return
        }
        viewModelScope.launch {
            saving = true
            error = null
            try {
                val created = repository.createService(request)
                notice = "Servis tersimpan. Total ${created.totalCost}"
                onSaved(created)
                load()
            } catch (e: Exception) {
                error = e.message
            } finally {
                saving = false
            }
        }
    }

    fun delete(id: String, onDeleted: () -> Unit) {
        viewModelScope.launch {
            error = null
            try {
                repository.deleteService(id)
                notice = "Riwayat servis dihapus"
                onDeleted()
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

class DashboardViewModel(private val repository: PitStopRepository) : ViewModel() {
    var summary by mutableStateOf<com.example.pitstop.data.model.DashboardSummary?>(null)
        private set
    var loading by mutableStateOf(false)
        private set
    var error by mutableStateOf<String?>(null)
        private set

    fun load() {
        viewModelScope.launch {
            loading = true
            error = null
            try {
                summary = repository.dashboard()
            } catch (e: Exception) {
                error = e.message
            } finally {
                loading = false
            }
        }
    }
}
