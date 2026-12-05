package com.example.pitstop.data.remote

import com.example.pitstop.data.model.AuthResponse
import com.example.pitstop.data.model.CategoryDto
import com.example.pitstop.data.model.CategoryRequest
import com.example.pitstop.data.model.CustomerDto
import com.example.pitstop.data.model.CustomerPage
import com.example.pitstop.data.model.CustomerRequest
import com.example.pitstop.data.model.DashboardSummary
import com.example.pitstop.data.model.LoginRequest
import com.example.pitstop.data.model.RefreshRequest
import com.example.pitstop.data.model.RegisterRequest
import com.example.pitstop.data.model.RegisterResponse
import com.example.pitstop.data.model.ServiceDetailDto
import com.example.pitstop.data.model.ServicePage
import com.example.pitstop.data.model.ServicePhotoRequest
import com.example.pitstop.data.model.ServiceRequest
import com.example.pitstop.data.model.SimpleMessage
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
import okhttp3.ResponseBody
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query
import retrofit2.http.Streaming

/** Kontrak REST API PitStop (base path /api/v1). */
interface WebService {

    @POST("auth/login")
    suspend fun login(@Body body: LoginRequest): AuthResponse

    @POST("auth/register")
    suspend fun register(@Body body: RegisterRequest): RegisterResponse

    @POST("auth/refresh")
    suspend fun refresh(@Body body: RefreshRequest): AuthResponse

    @POST("auth/logout")
    suspend fun logout(@Body body: RefreshRequest): SimpleMessage

    @GET("auth/me")
    suspend fun me(): UserDto

    @GET("users")
    suspend fun users(
        @Query("q") query: String? = null,
        @Query("role") role: String? = null,
        @Query("page") page: Int = 1,
        @Query("limit") limit: Int = 50
    ): UserPage

    @POST("users")
    suspend fun createUser(@Body body: UserRequest): UserDto

    @PUT("users/{id}")
    suspend fun updateUser(@Path("id") id: String, @Body body: UserUpdateRequest): UserDto

    @DELETE("users/{id}")
    suspend fun deleteUser(@Path("id") id: String): SimpleMessage

    @GET("categories")
    suspend fun categories(@Query("q") query: String? = null): List<CategoryDto>

    @POST("categories")
    suspend fun createCategory(@Body body: CategoryRequest): CategoryDto

    @PUT("categories/{id}")
    suspend fun updateCategory(@Path("id") id: String, @Body body: CategoryRequest): CategoryDto

    @DELETE("categories/{id}")
    suspend fun deleteCategory(@Path("id") id: String): SimpleMessage

    @GET("spare-parts")
    suspend fun spareParts(
        @Query("q") query: String? = null,
        @Query("low_stock") lowStock: Boolean? = null,
        @Query("category_id") categoryId: String? = null,
        @Query("page") page: Int = 1,
        @Query("limit") limit: Int = 50
    ): SparePartPage

    @GET("spare-parts/{id}")
    suspend fun sparePart(@Path("id") id: String): SparePartDto

    @POST("spare-parts")
    suspend fun createSparePart(@Body body: SparePartRequest): SparePartDto

    @PUT("spare-parts/{id}")
    suspend fun updateSparePart(@Path("id") id: String, @Body body: SparePartRequest): SparePartDto

    @DELETE("spare-parts/{id}")
    suspend fun deleteSparePart(@Path("id") id: String): SimpleMessage

    @GET("customers")
    suspend fun customers(
        @Query("q") query: String? = null,
        @Query("page") page: Int = 1,
        @Query("limit") limit: Int = 20
    ): CustomerPage

    @GET("customers/{id}")
    suspend fun customer(@Path("id") id: String): CustomerDto

    @POST("customers")
    suspend fun createCustomer(@Body body: CustomerRequest): CustomerDto

    @PUT("customers/{id}")
    suspend fun updateCustomer(@Path("id") id: String, @Body body: CustomerRequest): CustomerDto

    @DELETE("customers/{id}")
    suspend fun deleteCustomer(@Path("id") id: String): SimpleMessage

    @GET("vehicles")
    suspend fun vehicles(
        @Query("q") query: String? = null,
        @Query("customer_id") customerId: String? = null,
        @Query("page") page: Int = 1,
        @Query("limit") limit: Int = 50
    ): VehiclePage

    @GET("vehicles/{id}")
    suspend fun vehicle(@Path("id") id: String): VehicleDto

    @POST("vehicles")
    suspend fun createVehicle(@Body body: VehicleRequest): VehicleDto

    @PUT("vehicles/{id}")
    suspend fun updateVehicle(@Path("id") id: String, @Body body: VehicleRequest): VehicleDto

    @DELETE("vehicles/{id}")
    suspend fun deleteVehicle(@Path("id") id: String): SimpleMessage

    @GET("services")
    suspend fun services(
        @Query("q") query: String? = null,
        @Query("vehicle_id") vehicleId: String? = null,
        @Query("from") from: String? = null,
        @Query("to") to: String? = null,
        @Query("page") page: Int = 1,
        @Query("limit") limit: Int = 20
    ): ServicePage

    @GET("services/{id}")
    suspend fun service(@Path("id") id: String): ServiceDetailDto

    @POST("services")
    suspend fun createService(@Body body: ServiceRequest): ServiceDetailDto

    @DELETE("services/{id}")
    suspend fun deleteService(@Path("id") id: String): SimpleMessage

    @PUT("services/{id}/photo")
    suspend fun updateServicePhoto(@Path("id") id: String, @Body body: ServicePhotoRequest): ServiceDetailDto

    @GET("dashboard/summary")
    suspend fun dashboardSummary(): DashboardSummary

    @Streaming
    @GET("exports/spare-parts.csv")
    suspend fun exportSpareParts(): ResponseBody

    @Streaming
    @GET("exports/services.csv")
    suspend fun exportServices(
        @Query("from") from: String? = null,
        @Query("to") to: String? = null
    ): ResponseBody
}
