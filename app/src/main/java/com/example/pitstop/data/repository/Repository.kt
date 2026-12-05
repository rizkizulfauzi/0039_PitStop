package com.example.pitstop.data.repository

import com.example.pitstop.data.local.Session
import com.example.pitstop.data.local.TokenStorage
import com.example.pitstop.data.model.CategoryDto
import com.example.pitstop.data.model.CategoryRequest
import com.example.pitstop.data.model.CustomerDto
import com.example.pitstop.data.model.CustomerPage
import com.example.pitstop.data.model.CustomerRequest
import com.example.pitstop.data.model.DashboardSummary
import com.example.pitstop.data.model.LoginRequest
import com.example.pitstop.data.model.RefreshRequest
import com.example.pitstop.data.model.RegisterRequest
import com.example.pitstop.data.model.ServiceDetailDto
import com.example.pitstop.data.model.ServicePage
import com.example.pitstop.data.model.ServicePhotoRequest
import com.example.pitstop.data.model.ServiceRequest
import com.example.pitstop.data.model.SparePartDto
import com.example.pitstop.data.model.SparePartPage
import com.example.pitstop.data.model.SparePartRequest
import com.example.pitstop.data.model.UserDto
import com.example.pitstop.data.model.UserPage
import com.example.pitstop.data.model.UserRequest
import com.example.pitstop.data.model.UserUpdateRequest
import com.example.pitstop.data.model.VehicleDto
import com.example.pitstop.data.model.VehiclePage
import com.example.pitstop.data.model.VehicleRequest
import com.example.pitstop.data.remote.WebService
import kotlinx.coroutines.flow.Flow
import org.json.JSONObject
import retrofit2.HttpException
import java.io.IOException

class ApiException(val code: Int, override val message: String) : Exception(message)

/** Jembatan tunggal antara ViewModel dan REST API (MVVM + Repository). */
class PitStopRepository(
    private val api: WebService,
    private val tokens: TokenStorage
) {
    val session: Flow<Session?> = tokens.session

    suspend fun currentSession(): Session? = tokens.current()

    suspend fun login(email: String, password: String): Session = call {
        val response = api.login(LoginRequest(email.trim(), password))
        Session(
            accessToken = response.accessToken,
            refreshToken = response.refreshToken,
            name = response.user.name,
            email = response.user.email,
            role = response.user.role
        ).also { tokens.save(it) }
    }

    suspend fun register(name: String, email: String, password: String): String = call {
        api.register(RegisterRequest(name.trim(), email.trim(), password)).message
            ?: "Registrasi berhasil. Menunggu aktivasi Admin."
    }

    suspend fun logout() {
        val refresh = tokens.current()?.refreshToken
        runCatching {
            if (refresh != null) api.logout(RefreshRequest(refresh))
        }
        tokens.clear()
    }

    suspend fun me(): UserDto = call { api.me() }

    // ---- Pengguna ----
    suspend fun users(query: String? = null, page: Int = 1, limit: Int = 50): UserPage =
        call { api.users(query, null, page, limit) }

    suspend fun createUser(request: UserRequest): UserDto = call { api.createUser(request) }

    suspend fun updateUser(id: String, request: UserUpdateRequest): UserDto =
        call { api.updateUser(id, request) }

    suspend fun deleteUser(id: String) = call { api.deleteUser(id) }

    // ---- Kategori ----
    suspend fun categories(query: String? = null): List<CategoryDto> = call { api.categories(query) }

    suspend fun createCategory(request: CategoryRequest): CategoryDto =
        call { api.createCategory(request) }

    suspend fun updateCategory(id: String, request: CategoryRequest): CategoryDto =
        call { api.updateCategory(id, request) }

    suspend fun deleteCategory(id: String) = call { api.deleteCategory(id) }

    // ---- Sparepart ----
    suspend fun spareParts(
        query: String? = null,
        lowStock: Boolean? = null,
        categoryId: String? = null,
        page: Int = 1,
        limit: Int = 50
    ): SparePartPage = call { api.spareParts(query, lowStock, categoryId, page, limit) }

    suspend fun sparePart(id: String): SparePartDto = call { api.sparePart(id) }

    suspend fun createSparePart(request: SparePartRequest): SparePartDto =
        call { api.createSparePart(request) }

    suspend fun updateSparePart(id: String, request: SparePartRequest): SparePartDto =
        call { api.updateSparePart(id, request) }

    suspend fun deleteSparePart(id: String) = call { api.deleteSparePart(id) }

    // ---- Pelanggan ----
    suspend fun customers(query: String? = null, page: Int = 1, limit: Int = 20): CustomerPage =
        call { api.customers(query, page, limit) }

    suspend fun customer(id: String): CustomerDto = call { api.customer(id) }

    suspend fun createCustomer(request: CustomerRequest): CustomerDto =
        call { api.createCustomer(request) }

    suspend fun updateCustomer(id: String, request: CustomerRequest): CustomerDto =
        call { api.updateCustomer(id, request) }

    suspend fun deleteCustomer(id: String) = call { api.deleteCustomer(id) }

    // ---- Kendaraan ----
    suspend fun vehicles(
        query: String? = null,
        customerId: String? = null,
        page: Int = 1,
        limit: Int = 50
    ): VehiclePage = call { api.vehicles(query, customerId, page, limit) }

    suspend fun vehicle(id: String): VehicleDto = call { api.vehicle(id) }

    suspend fun createVehicle(request: VehicleRequest): VehicleDto = call { api.createVehicle(request) }

    suspend fun updateVehicle(id: String, request: VehicleRequest): VehicleDto =
        call { api.updateVehicle(id, request) }

    suspend fun deleteVehicle(id: String) = call { api.deleteVehicle(id) }

    // ---- Servis ----
    suspend fun services(
        query: String? = null,
        vehicleId: String? = null,
        from: String? = null,
        to: String? = null,
        page: Int = 1,
        limit: Int = 20
    ): ServicePage = call { api.services(query, vehicleId, from, to, page, limit) }

    suspend fun service(id: String): ServiceDetailDto = call { api.service(id) }

    suspend fun createService(request: ServiceRequest): ServiceDetailDto =
        call { api.createService(request) }

    suspend fun deleteService(id: String) = call { api.deleteService(id) }

    suspend fun updateServicePhoto(id: String, photoPath: String?): ServiceDetailDto =
        call { api.updateServicePhoto(id, ServicePhotoRequest(photoPath)) }

    // ---- Beranda & ekspor ----
    suspend fun dashboard(): DashboardSummary = call { api.dashboardSummary() }

    suspend fun exportSparePartsCsv(): ByteArray = call { api.exportSpareParts().bytes() }

    suspend fun exportServicesCsv(from: String?, to: String?): ByteArray =
        call { api.exportServices(from, to).bytes() }

    private suspend fun <T> call(block: suspend () -> T): T {
        try {
            return block()
        } catch (error: HttpException) {
            throw ApiException(error.code(), error.readMessage())
        } catch (error: IOException) {
            throw ApiException(0, "Tidak dapat terhubung ke server. Periksa koneksi dan alamat API.")
        }
    }

    private fun HttpException.readMessage(): String {
        val body = runCatching { response()?.errorBody()?.string() }.getOrNull()
        if (body.isNullOrBlank()) return "Permintaan gagal (HTTP ${code()})"
        return runCatching {
            val json = JSONObject(body)
            val base = json.optString("message").ifBlank { "Permintaan gagal (HTTP ${code()})" }
            val shortages = json.optJSONObject("details")?.optJSONArray("shortages")
            if (shortages == null || shortages.length() == 0) {
                base
            } else {
                val detail = (0 until shortages.length()).joinToString(", ") { index ->
                    val item = shortages.getJSONObject(index)
                    "${item.optString("sku")} (tersedia ${item.optInt("available")})"
                }
                "$base: $detail"
            }
        }.getOrDefault("Permintaan gagal (HTTP ${code()})")
    }
}
