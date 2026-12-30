package com.example.rosokin.data.repository

import com.example.rosokin.data.model.ApiResult
import com.example.rosokin.data.model.PickupDto
import com.example.rosokin.data.model.PickupRequest
import com.example.rosokin.data.model.extractErrorMessage
import com.example.rosokin.data.remote.ApiService
import java.io.IOException

class PickupRepository(private val apiService: ApiService) {

    suspend fun getPickups(
        status: String? = null,
        rt: String? = null,
        search: String? = null
    ): ApiResult<List<PickupDto>> {
        return try {
            val response = apiService.getPickups(
                status = status?.takeIf { it.isNotBlank() && it != "Semua" },
                rt = rt?.trim()?.ifEmpty { null },
                search = search?.trim()?.ifEmpty { null }
            )
            val body = response.body()
            if (response.isSuccessful && body?.success == true) {
                ApiResult.Success(body.data.orEmpty(), body.message)
            } else {
                ApiResult.Error(response.extractErrorMessage("Gagal memuat daftar laporan."), response.code())
            }
        } catch (e: IOException) {
            ApiResult.Error("Koneksi terputus. Gagal memuat daftar penjemputan.")
        } catch (e: Exception) {
            ApiResult.Error(e.localizedMessage ?: "Terjadi kesalahan saat memuat laporan.")
        }
    }
}