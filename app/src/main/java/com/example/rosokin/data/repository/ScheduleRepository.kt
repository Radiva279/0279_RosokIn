package com.example.rosokin.data.repository

import com.example.rosokin.data.model.ApiResult
import com.example.rosokin.data.model.ScheduleDto
import com.example.rosokin.data.model.ScheduleRequest
import com.example.rosokin.data.model.extractErrorMessage
import com.example.rosokin.data.remote.ApiService
import java.io.IOException

class ScheduleRepository(private val apiService: ApiService) {

    suspend fun getSchedules(rt: String? = null): ApiResult<List<ScheduleDto>> {
        return try {
            val response = apiService.getSchedules(rt?.trim()?.ifEmpty { null })
            val body = response.body()
            if (response.isSuccessful && body?.success == true) {
                ApiResult.Success(body.data.orEmpty(), body.message)
            } else {
                ApiResult.Error(response.extractErrorMessage("Gagal memuat jadwal keliling."), response.code())
            }
        } catch (e: IOException) {
            ApiResult.Error("Koneksi terputus. Gagal memuat jadwal keliling.")
        } catch (e: Exception) {
            ApiResult.Error(e.localizedMessage ?: "Terjadi kesalahan saat memuat jadwal.")
        }
    }

    suspend fun createSchedule(request: ScheduleRequest): ApiResult<ScheduleDto> {
        return try {
            val response = apiService.createSchedule(request)
            val body = response.body()
            if (response.isSuccessful && body?.success == true && body.data != null) {
                ApiResult.Success(body.data, body.message ?: "Jadwal keliling berhasil dibuat.")
            } else {
                ApiResult.Error(response.extractErrorMessage("Gagal membuat jadwal keliling."), response.code())
            }
        } catch (e: IOException) {
            ApiResult.Error("Tidak dapat terhubung ke server.")
        } catch (e: Exception) {
            ApiResult.Error(e.localizedMessage ?: "Gagal membuat jadwal keliling.")
        }
    }

    suspend fun updateSchedule(id: String, request: ScheduleRequest): ApiResult<ScheduleDto> {
        return try {
            val response = apiService.updateSchedule(id, request)
            val body = response.body()
            if (response.isSuccessful && body?.success == true && body.data != null) {
                ApiResult.Success(body.data, body.message ?: "Jadwal keliling berhasil diperbarui.")
            } else {
                ApiResult.Error(response.extractErrorMessage("Gagal memperbarui jadwal."), response.code())
            }
        } catch (e: IOException) {
            ApiResult.Error("Tidak dapat terhubung ke server.")
        } catch (e: Exception) {
            ApiResult.Error(e.localizedMessage ?: "Gagal memperbarui jadwal.")
        }
    }

    suspend fun deleteSchedule(id: String): ApiResult<Unit> {
        return try {
            val response = apiService.deleteSchedule(id)
            val body = response.body()
            if (response.isSuccessful && body?.success == true) {
                ApiResult.Success(Unit, body.message ?: "Jadwal keliling berhasil dihapus.")
            } else {
                ApiResult.Error(response.extractErrorMessage("Gagal menghapus jadwal."), response.code())
            }
        } catch (e: IOException) {
            ApiResult.Error("Tidak dapat terhubung ke server.")
        } catch (e: Exception) {
            ApiResult.Error(e.localizedMessage ?: "Gagal menghapus jadwal.")
        }
    }
}