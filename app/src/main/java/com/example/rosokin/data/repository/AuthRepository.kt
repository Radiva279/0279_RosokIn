package com.example.rosokin.data.repository

import com.example.rosokin.data.local.TokenManager
import com.example.rosokin.data.model.ApiResult
import com.example.rosokin.data.model.LoginData
import com.example.rosokin.data.model.LoginRequest
import com.example.rosokin.data.model.RegisterRequest
import com.example.rosokin.data.model.UpdateProfileRequest
import com.example.rosokin.data.model.UserDto
import com.example.rosokin.data.model.extractErrorMessage
import com.example.rosokin.data.remote.ApiService
import java.io.IOException

class AuthRepository(
    private val apiService: ApiService,
    private val tokenManager: TokenManager
) {

    fun isLoggedIn(): Boolean = tokenManager.isLoggedIn()
    fun getCachedUser(): UserDto? = tokenManager.getCachedUser()
    fun getUserRole(): String? = tokenManager.getUserRole()
    val sessionExpired = tokenManager.sessionExpired

    suspend fun register(request: RegisterRequest): ApiResult<UserDto> {
        return try {
            val response = apiService.register(request)
            val body = response.body()
            if (response.isSuccessful && body?.success == true && body.data != null) {
                ApiResult.Success(body.data, body.message ?: "Registrasi berhasil.")
            } else {
                ApiResult.Error(response.extractErrorMessage("Registrasi gagal."), response.code())
            }
        } catch (e: IOException) {
            ApiResult.Error("Tidak dapat terhubung ke server. Periksa koneksi internet Anda.")
        } catch (e: Exception) {
            ApiResult.Error(e.localizedMessage ?: "Terjadi kesalahan saat registrasi.")
        }
    }

    suspend fun login(noHp: String, password: String): ApiResult<LoginData> {
        return try {
            val response = apiService.login(LoginRequest(noHp.trim(), password))
            val body = response.body()
            if (response.isSuccessful && body?.success == true && body.data != null) {
                tokenManager.saveSession(
                    accessToken = body.data.accessToken,
                    refreshToken = body.data.refreshToken,
                    user = body.data.user
                )
                ApiResult.Success(body.data, body.message ?: "Login berhasil.")
            } else {
                ApiResult.Error(response.extractErrorMessage("Nomor HP atau kata sandi salah."), response.code())
            }
        } catch (e: IOException) {
            ApiResult.Error("Tidak dapat terhubung ke server. Pastikan backend berjalan.")
        } catch (e: Exception) {
            ApiResult.Error(e.localizedMessage ?: "Terjadi kesalahan saat login.")
        }
    }

}