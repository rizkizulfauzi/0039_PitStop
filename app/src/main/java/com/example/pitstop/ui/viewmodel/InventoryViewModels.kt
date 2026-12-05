package com.example.pitstop.ui.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.pitstop.data.model.CategoryDto
import com.example.pitstop.data.model.CategoryRequest
import com.example.pitstop.data.model.SparePartDto
import com.example.pitstop.data.model.SparePartRequest
import com.example.pitstop.data.repository.PitStopRepository
import kotlinx.coroutines.launch

class SparePartViewModel(private val repository: PitStopRepository) : ViewModel() {
    var items by mutableStateOf<List<SparePartDto>>(emptyList())
        private set
    var total by mutableStateOf(0)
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
    var lowStockOnly by mutableStateOf(false)
    var categoryId by mutableStateOf<String?>(null)
    var categories by mutableStateOf<List<CategoryDto>>(emptyList())
        private set
    var page by mutableStateOf(1)
        private set
    var loadingMore by mutableStateOf(false)
        private set

    private val pageSize = 50

    fun load() {
        page = 1
        viewModelScope.launch {
            loading = true
            error = null
            try {
                val result = repository.spareParts(
                    query = query.ifBlank { null },
                    lowStock = if (lowStockOnly) true else null,
                    categoryId = categoryId,
                    page = 1,
                    limit = pageSize
                )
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
                val result = repository.spareParts(
                    query = query.ifBlank { null },
                    lowStock = if (lowStockOnly) true else null,
                    categoryId = categoryId,
                    page = next,
                    limit = pageSize
                )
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

    fun loadCategories() {
        viewModelScope.launch {
            runCatching { repository.categories() }.onSuccess { categories = it }
        }
    }

    suspend fun loadOne(id: String): SparePartDto? = runCatching { repository.sparePart(id) }.getOrNull()

    fun save(id: String?, request: SparePartRequest, onSaved: () -> Unit) {
        viewModelScope.launch {
            saving = true
            error = null
            try {
                if (id == null) repository.createSparePart(request) else repository.updateSparePart(id, request)
                notice = if (id == null) "Sparepart berhasil ditambahkan" else "Sparepart diperbarui"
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
                repository.deleteSparePart(id)
                notice = "Sparepart dihapus"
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

class CategoryViewModel(private val repository: PitStopRepository) : ViewModel() {
    var items by mutableStateOf<List<CategoryDto>>(emptyList())
        private set
    var loading by mutableStateOf(false)
        private set
    var saving by mutableStateOf(false)
        private set
    var error by mutableStateOf<String?>(null)
        private set
    var query by mutableStateOf("")

    fun load() {
        viewModelScope.launch {
            loading = true
            error = null
            try {
                items = repository.categories(query.ifBlank { null })
            } catch (e: Exception) {
                error = e.message
            } finally {
                loading = false
            }
        }
    }

    fun save(id: String?, name: String, description: String?, onSaved: () -> Unit) {
        if (name.isBlank()) {
            error = "Nama kategori wajib diisi"
            return
        }
        viewModelScope.launch {
            saving = true
            error = null
            try {
                val request = CategoryRequest(name.trim(), description?.trim()?.ifBlank { null })
                if (id == null) repository.createCategory(request) else repository.updateCategory(id, request)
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
                repository.deleteCategory(id)
                load()
            } catch (e: Exception) {
                error = e.message
            }
        }
    }

    fun clearError() {
        error = null
    }
}
