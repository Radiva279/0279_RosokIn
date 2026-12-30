package com.example.rosokin.data.remote

import com.example.rosokin.data.model.ApiResponse
import com.example.rosokin.data.model.CategoryDto
import com.example.rosokin.data.model.CategoryRequest
import com.example.rosokin.data.model.CollectionResponse
import com.example.rosokin.data.model.CreateCollectionRequest
import com.example.rosokin.data.model.LoginData
import com.example.rosokin.data.model.LoginRequest
import com.example.rosokin.data.model.PickupDto
import com.example.rosokin.data.model.PickupRequest
import com.example.rosokin.data.model.RecapResponse
import com.example.rosokin.data.model.ReceiptResponse
import com.example.rosokin.data.model.RefreshData
import com.example.rosokin.data.model.RefreshRequest
import com.example.rosokin.data.model.RegisterRequest
import com.example.rosokin.data.model.ScheduleDto
import com.example.rosokin.data.model.ScheduleRequest
import com.example.rosokin.data.model.UpdateProfileRequest
import com.example.rosokin.data.model.UserDto
import okhttp3.ResponseBody
import retrofit2.Call
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

interface ApiService {

    // === FITUR 1: AUTENTIKASI & PROFIL ===
    @POST("auth/register")
    suspend fun register(@Body request: RegisterRequest): Response<ApiResponse<UserDto>>

    @POST("auth/login")
    suspend fun login(@Body request: LoginRequest): Response<ApiResponse<LoginData>>

    @POST("auth/refresh")
    fun refreshTokenSync(@Body request: RefreshRequest): Call<ApiResponse<RefreshData>>

    @GET("auth/profile")
    suspend fun getProfile(): Response<ApiResponse<UserDto>>

    @PUT("auth/profile")
    suspend fun updateProfile(@Body request: UpdateProfileRequest): Response<ApiResponse<UserDto>>

    @POST("auth/logout")
    suspend fun logout(): Response<ApiResponse<Unit>>

    // === FITUR 2: KATEGORI BARANG ROSOK ===
    @GET("categories")
    suspend fun getCategories(
        @Query("search") search: String? = null
    ): Response<ApiResponse<List<CategoryDto>>>

    @POST("categories")
    suspend fun createCategory(@Body request: CategoryRequest): Response<ApiResponse<CategoryDto>>

    @PUT("categories/{id}")
    suspend fun updateCategory(
        @Path("id") id: String,
        @Body request: CategoryRequest
    ): Response<ApiResponse<CategoryDto>>

    @DELETE("categories/{id}")
    suspend fun deleteCategory(@Path("id") id: String): Response<ApiResponse<Unit>>

    // === FITUR 4: JADWAL KELILING RUTIN ===
    @GET("schedules")
    suspend fun getSchedules(
        @Query("rt") rt: String? = null
    ): Response<ApiResponse<List<ScheduleDto>>>

    @POST("schedules")
    suspend fun createSchedule(@Body request: ScheduleRequest): Response<ApiResponse<ScheduleDto>>

    @PUT("schedules/{id}")
    suspend fun updateSchedule(
        @Path("id") id: String,
        @Body request: ScheduleRequest
    ): Response<ApiResponse<ScheduleDto>>

    @DELETE("schedules/{id}")
    suspend fun deleteSchedule(@Path("id") id: String): Response<ApiResponse<Unit>>

    // === FITUR 3 & 5: PELAPORAN & ANTREAN PENJEMPUTAN ===
    @GET("pickups")
    suspend fun getPickups(
        @Query("status") status: String? = null,
        @Query("rt") rt: String? = null,
        @Query("search") search: String? = null
    ): Response<ApiResponse<List<PickupDto>>>

    @GET("pickups/{id}")
    suspend fun getPickupDetail(@Path("id") id: String): Response<ApiResponse<PickupDto>>

    @POST("pickups")
    suspend fun createPickup(@Body request: PickupRequest): Response<ApiResponse<PickupDto>>

    @PUT("pickups/{id}")
    suspend fun updatePickup(
        @Path("id") id: String,
        @Body request: PickupRequest
    ): Response<ApiResponse<PickupDto>>

    @PATCH("pickups/{id}/cancel")
    suspend fun cancelPickup(@Path("id") id: String): Response<ApiResponse<PickupDto>>

    @PATCH("pickups/{id}/process")
    suspend fun processPickup(@Path("id") id: String): Response<ApiResponse<PickupDto>>

    // --- COLLECTIONS (TAHAP 4) ---
    @POST("collections")
    suspend fun createCollection(
        @Body request: CreateCollectionRequest
    ): Response<CollectionResponse>

    @GET("collections/receipt/{pickupId}")
    suspend fun getReceiptByPickupId(
        @Path("pickupId") pickupId: String
    ): Response<ReceiptResponse>

    @GET("collections/recap")
    suspend fun getCollectionRecap(
        @Query("rt") rt: String? = null,
        @Query("category_id") categoryId: String? = null,
        @Query("start_date") startDate: String? = null,
        @Query("end_date") endDate: String? = null
    ): Response<RecapResponse>

    @GET("collections/recap")
    suspend fun exportCollectionRecapCsv(
        @Query("rt") rt: String? = null,
        @Query("category_id") categoryId: String? = null,
        @Query("start_date") startDate: String? = null,
        @Query("end_date") endDate: String? = null,
        @Query("format") format: String = "csv"
    ): Response<ResponseBody>
}