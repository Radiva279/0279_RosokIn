package com.example.rosokin.data.repository

import com.example.rosokin.data.model.CollectionDto
import com.example.rosokin.data.model.CreateCollectionRequest
import com.example.rosokin.data.model.RecapResponse
import com.example.rosokin.data.model.ReceiptDto
import com.example.rosokin.data.remote.ApiService
import org.json.JSONObject

sealed class CollectionResult<out T> {
    data class Success<T>(val data: T, val message: String = "") : CollectionResult<T>()
    data class Error(val message: String) : CollectionResult<Nothing>()
}

class CollectionRepository(private val apiService: ApiService) {

    private fun parseErrorMessage(errorBody: String?, fallback: String): String {
        if (errorBody.isNullOrBlank()) return fallback
        return try {
            JSONObject(errorBody).optString("message", fallback).ifBlank { fallback }
        } catch (_: Exception) {
            fallback
        }
    }

    suspend fun createCollection(
        pickupId: String,
        categoryId: String,
        weightKg: Double,
        sackCount: Int,
        notes: String?
    ): CollectionResult<CollectionDto> {
        return try {
            val response = apiService.createCollection(
                CreateCollectionRequest(
                    pickupId = pickupId,
                    categoryId = categoryId,
                    weightKg = weightKg,
                    sackCount = sackCount,
                    notes = notes?.trim()?.takeIf { it.isNotEmpty() }
                )
            )
            val body = response.body()
            if (response.isSuccessful && body != null && body.success && body.data != null) {
                CollectionResult.Success(body.data, body.message)
            } else {
                val msg = body?.message ?: parseErrorMessage(
                    response.errorBody()?.string(),
                    "Gagal menyimpan catatan timbangan."
                )
                CollectionResult.Error(msg)
            }
        } catch (e: Exception) {
            CollectionResult.Error("Koneksi bermasalah: ${e.localizedMessage ?: "Coba lagi."}")
        }
    }
}