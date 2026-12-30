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
}