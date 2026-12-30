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

    suspend fun createPickup(request: PickupRequest): ApiResult<PickupDto> {
        return try {
            val response = apiService.createPickup(request)
            val body = response.body()
            if (response.isSuccessful && body?.success == true && body.data != null) {
                ApiResult.Success(body.data, body.message ?: "Laporan penjemputan berhasil dikirim.")
            } else {
                ApiResult.Error(response.extractErrorMessage("Gagal mengirim laporan penjemputan."), response.code())
            }
        } catch (e: IOException) {
            ApiResult.Error("Tidak dapat terhubung ke server. Periksa koneksi Anda.")
        } catch (e: Exception) {
            ApiResult.Error(e.localizedMessage ?: "Gagal mengirim laporan.")
        }
    }

    suspend fun updatePickup(id: String, request: PickupRequest): ApiResult<PickupDto> {
        return try {
            val response = apiService.updatePickup(id, request)
            val body = response.body()
            if (response.isSuccessful && body?.success == true && body.data != null) {
                ApiResult.Success(body.data, body.message ?: "Laporan penjemputan berhasil diperbarui.")
            } else {
                ApiResult.Error(response.extractErrorMessage("Gagal memperbarui laporan."), response.code())
            }
        } catch (e: IOException) {
            ApiResult.Error("Tidak dapat terhubung ke server.")
        } catch (e: Exception) {
            ApiResult.Error(e.localizedMessage ?: "Gagal memperbarui laporan.")
        }
    }

    suspend fun cancelPickup(id: String): ApiResult<PickupDto> {
        return try {
            val response = apiService.cancelPickup(id)
            val body = response.body()
            if (response.isSuccessful && body?.success == true && body.data != null) {
                ApiResult.Success(body.data, body.message ?: "Laporan berhasil dibatalkan.")
            } else {
                ApiResult.Error(response.extractErrorMessage("Gagal membatalkan laporan."), response.code())
            }
        } catch (e: IOException) {
            ApiResult.Error("Tidak dapat terhubung ke server.")
        } catch (e: Exception) {
            ApiResult.Error(e.localizedMessage ?: "Gagal membatalkan laporan.")
        }
    }

    suspend fun processPickup(id: String): ApiResult<PickupDto> {
        return try {
            val response = apiService.processPickup(id)
            val body = response.body()
            if (response.isSuccessful && body?.success == true && body.data != null) {
                ApiResult.Success(body.data, body.message ?: "Penjemputan sedang diproses.")
            } else {
                ApiResult.Error(response.extractErrorMessage("Gagal memproses penjemputan."), response.code())
            }
        } catch (e: IOException) {
            ApiResult.Error("Tidak dapat terhubung ke server.")
        } catch (e: Exception) {
            ApiResult.Error(e.localizedMessage ?: "Gagal memproses penjemputan.")
        }
    }
}