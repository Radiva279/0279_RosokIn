package com.example.rosokin.data.repository

import com.example.rosokin.data.model.ApiResult
import com.example.rosokin.data.model.CategoryDto
import com.example.rosokin.data.model.CategoryRequest
import com.example.rosokin.data.model.extractErrorMessage
import com.example.rosokin.data.remote.ApiService
import java.io.IOException

class CategoryRepository(private val apiService: ApiService) {

    suspend fun getCategories(search: String? = null): ApiResult<List<CategoryDto>> {
        return try {
            val response = apiService.getCategories(search?.trim()?.ifEmpty { null })
            val body = response.body()
            if (response.isSuccessful && body?.success == true) {
                ApiResult.Success(body.data.orEmpty(), body.message)
            } else {
                ApiResult.Error(response.extractErrorMessage("Gagal memuat kategori."), response.code())
            }
        } catch (e: IOException) {
            ApiResult.Error("Koneksi terputus. Gagal memuat daftar kategori.")
        } catch (e: Exception) {
            ApiResult.Error(e.localizedMessage ?: "Terjadi kesalahan saat memuat kategori.")
        }
    }

    suspend fun createCategory(request: CategoryRequest): ApiResult<CategoryDto> {
        return try {
            val response = apiService.createCategory(request)
            val body = response.body()
            if (response.isSuccessful && body?.success == true && body.data != null) {
                ApiResult.Success(body.data, body.message ?: "Kategori berhasil ditambahkan.")
            } else {
                ApiResult.Error(response.extractErrorMessage("Gagal menambahkan kategori."), response.code())
            }
        } catch (e: IOException) {
            ApiResult.Error("Tidak dapat terhubung ke server. Periksa koneksi Anda.")
        } catch (e: Exception) {
            ApiResult.Error(e.localizedMessage ?: "Gagal menambahkan kategori.")
        }
    }

    suspend fun updateCategory(id: String, request: CategoryRequest): ApiResult<CategoryDto> {
        return try {
            val response = apiService.updateCategory(id, request)
            val body = response.body()
            if (response.isSuccessful && body?.success == true && body.data != null) {
                ApiResult.Success(body.data, body.message ?: "Kategori berhasil diperbarui.")
            } else {
                ApiResult.Error(response.extractErrorMessage("Gagal memperbarui kategori."), response.code())
            }
        } catch (e: IOException) {
            ApiResult.Error("Tidak dapat terhubung ke server.")
        } catch (e: Exception) {
            ApiResult.Error(e.localizedMessage ?: "Gagal memperbarui kategori.")
        }
    }

    suspend fun deleteCategory(id: String): ApiResult<Unit> {
        return try {
            val response = apiService.deleteCategory(id)
            val body = response.body()
            if (response.isSuccessful && body?.success == true) {
                ApiResult.Success(Unit, body.message ?: "Kategori berhasil dihapus.")
            } else {
                ApiResult.Error(response.extractErrorMessage("Gagal menghapus kategori."), response.code())
            }
        } catch (e: IOException) {
            ApiResult.Error("Tidak dapat terhubung ke server.")
        } catch (e: Exception) {
            ApiResult.Error(e.localizedMessage ?: "Gagal menghapus kategori.")
        }
    }
}