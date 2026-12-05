package com.example.pitstop.data.model

import com.google.gson.annotations.SerializedName

// ---------- Autentikasi & Pengguna ----------

data class LoginRequest(val email: String, val password: String)

data class RegisterRequest(val name: String, val email: String, val password: String)

data class RefreshRequest(
    @SerializedName("refreshToken") val refreshToken: String
)

data class UserDto(
    val id: String,
    val name: String,
    val email: String,
    val role: String,
    @SerializedName("is_active") val isActive: Boolean,
    @SerializedName("created_at") val createdAt: String? = null
) {
    val isAdmin: Boolean get() = role.equals("Admin", ignoreCase = true)
    val roleLabel: String get() = if (isAdmin) "Admin" else "Mekanik"
}

data class RegisterResponse(val message: String? = null, val user: UserDto)

data class AuthResponse(
    val accessToken: String,
    val refreshToken: String,
    val user: UserDto
)

data class UserRequest(
    val name: String,
    val email: String,
    val password: String,
    val role: String
)

data class UserUpdateRequest(
    val name: String,
    val email: String,
    val role: String,
    @SerializedName("is_active") val isActive: Boolean
)

data class UserPage(
    val items: List<UserDto> = emptyList(),
    val total: Int = 0,
    val page: Int = 1,
    val limit: Int = 20
)

data class SimpleMessage(val message: String? = null)

// ---------- Kategori ----------

data class CategoryDto(
    val id: String,
    val name: String,
    val description: String? = null,
    @SerializedName("part_count") val partCount: Int? = null
)

data class CategoryRequest(val name: String, val description: String? = null)

// ---------- Sparepart ----------

data class SparePartDto(
    val id: String,
    @SerializedName("category_id") val categoryId: String,
    @SerializedName("category_name") val categoryName: String? = null,
    val sku: String,
    val name: String,
    val brand: String,
    val price: Double,
    val stock: Int,
    @SerializedName("min_stock") val minStock: Int,
    @SerializedName("stock_status") val stockStatus: String = "Aman"
)

data class SparePartPage(
    val items: List<SparePartDto> = emptyList(),
    val total: Int = 0,
    val page: Int = 1,
    val limit: Int = 20
)

data class SparePartRequest(
    @SerializedName("category_id") val categoryId: String,
    val sku: String,
    val name: String,
    val brand: String,
    val price: Double,
    val stock: Int,
    @SerializedName("min_stock") val minStock: Int
)

// ---------- Pelanggan & Kendaraan ----------

data class CustomerDto(
    val id: String,
    val name: String,
    val phone: String,
    val address: String? = null,
    val notes: String? = null,
    @SerializedName("vehicle_count") val vehicleCount: Int? = null
)

data class CustomerRequest(
    val name: String,
    val phone: String,
    val address: String? = null,
    val notes: String? = null
)

data class CustomerPage(
    val items: List<CustomerDto> = emptyList(),
    val total: Int = 0,
    val page: Int = 1,
    val limit: Int = 20
)

data class VehicleDto(
    val id: String,
    @SerializedName("customer_id") val customerId: String,
    @SerializedName("customer_name") val customerName: String? = null,
    @SerializedName("customer_phone") val customerPhone: String? = null,
    @SerializedName("plate_number") val plateNumber: String,
    val brand: String,
    val model: String,
    val year: Int,
    @SerializedName("engine_type") val engineType: String,
    @SerializedName("custom_specs") val customSpecs: Map<String, String>? = null
)

data class VehicleRequest(
    @SerializedName("customer_id") val customerId: String,
    @SerializedName("plate_number") val plateNumber: String,
    val brand: String,
    val model: String,
    val year: Int,
    @SerializedName("engine_type") val engineType: String,
    @SerializedName("custom_specs") val customSpecs: Map<String, String>? = null
)

data class VehiclePage(
    val items: List<VehicleDto> = emptyList(),
    val total: Int = 0,
    val page: Int = 1,
    val limit: Int = 20
)

// ---------- Servis ----------

data class ServiceDto(
    val id: String,
    @SerializedName("vehicle_id") val vehicleId: String,
    @SerializedName("service_date") val serviceDate: String,
    @SerializedName("service_type") val serviceType: String,
    val description: String? = null,
    val odometer: Int,
    @SerializedName("labor_cost") val laborCost: Double,
    @SerializedName("total_cost") val totalCost: Double,
    @SerializedName("photo_path") val photoPath: String? = null,
    @SerializedName("plate_number") val plateNumber: String? = null,
    @SerializedName("vehicle_label") val vehicleLabel: String? = null,
    @SerializedName("customer_name") val customerName: String? = null,
    @SerializedName("recorded_by") val recordedBy: String? = null,
    @SerializedName("part_count") val partCount: Int? = null
)

data class ServicePage(
    val items: List<ServiceDto> = emptyList(),
    val total: Int = 0,
    val page: Int = 1,
    val limit: Int = 20
)

data class ServicePartLineDto(
    val id: String,
    @SerializedName("part_id") val partId: String,
    val sku: String? = null,
    val name: String? = null,
    val qty: Int,
    @SerializedName("unit_price") val unitPrice: Double,
    val subtotal: Double = 0.0
)

data class ServiceDetailDto(
    val id: String,
    @SerializedName("vehicle_id") val vehicleId: String,
    @SerializedName("service_date") val serviceDate: String,
    @SerializedName("service_type") val serviceType: String,
    val description: String? = null,
    val odometer: Int,
    @SerializedName("labor_cost") val laborCost: Double,
    @SerializedName("total_cost") val totalCost: Double,
    @SerializedName("photo_path") val photoPath: String? = null,
    @SerializedName("plate_number") val plateNumber: String? = null,
    @SerializedName("vehicle_label") val vehicleLabel: String? = null,
    @SerializedName("customer_name") val customerName: String? = null,
    @SerializedName("recorded_by") val recordedBy: String? = null,
    val parts: List<ServicePartLineDto> = emptyList()
)

data class ServicePartRequest(
    @SerializedName("part_id") val partId: String,
    val qty: Int
)

data class ServicePhotoRequest(
    @SerializedName("photo_path") val photoPath: String?
)

data class ServiceRequest(
    @SerializedName("vehicle_id") val vehicleId: String,
    @SerializedName("service_date") val serviceDate: String,
    @SerializedName("service_type") val serviceType: String,
    val description: String? = null,
    val odometer: Int,
    @SerializedName("labor_cost") val laborCost: Double,
    val parts: List<ServicePartRequest> = emptyList(),
    @SerializedName("photo_path") val photoPath: String? = null,
    @SerializedName("extra_details") val extraDetails: Map<String, String>? = null
)

// ---------- Beranda ----------

data class LowStockPart(
    val id: String,
    val sku: String,
    val name: String,
    val brand: String,
    val stock: Int,
    @SerializedName("min_stock") val minStock: Int,
    @SerializedName("category_name") val categoryName: String? = null
)

data class RecentService(
    val id: String,
    @SerializedName("service_date") val serviceDate: String,
    @SerializedName("service_type") val serviceType: String,
    @SerializedName("total_cost") val totalCost: Double,
    @SerializedName("plate_number") val plateNumber: String? = null,
    @SerializedName("vehicle_label") val vehicleLabel: String? = null,
    @SerializedName("customer_name") val customerName: String? = null
)

data class DashboardSummary(
    val customers: Int = 0,
    val vehicles: Int = 0,
    @SerializedName("spare_parts") val spareParts: Int = 0,
    val mechanics: Int = 0,
    @SerializedName("services_this_month") val servicesThisMonth: Int = 0,
    @SerializedName("revenue_this_month") val revenueThisMonth: Double = 0.0,
    @SerializedName("low_stock_count") val lowStockCount: Int = 0,
    @SerializedName("low_stock_parts") val lowStockParts: List<LowStockPart> = emptyList(),
    @SerializedName("recent_services") val recentServices: List<RecentService> = emptyList()
)
