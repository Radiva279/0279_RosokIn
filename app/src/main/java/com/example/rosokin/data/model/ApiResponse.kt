package com.example.rosokin.data.model

import com.google.gson.Gson
import com.google.gson.annotations.SerializedName
import retrofit2.Response

data class ApiResponse<T>(
    @SerializedName("success") val success: Boolean = false,
    @SerializedName("message") val message: String? = null,
    @SerializedName("data") val data: T? = null,
    @SerializedName("pagination") val pagination: PaginationMeta? = null
)

data class PaginationMeta(
    @SerializedName("page") val page: Int = 1,
    @SerializedName("limit") val limit: Int = 20,
    @SerializedName("total_items") val totalItems: Int = 0,
    @SerializedName("total_pages") val totalPages: Int = 0
)

data class ErrorBody(
    @SerializedName("success") val success: Boolean = false,
    @SerializedName("message") val message: String? = null
)

sealed class ApiResult<out T> {
    data class Success<T>(val data: T, val message: String? = null) : ApiResult<T>()
    data class Error(val message: String, val code: Int? = null) : ApiResult<Nothing>()
}

fun <T> Response<T>.extractErrorMessage(defaultMsg: String = "Terjadi kesalahan pada server."): String {
    return try {
        val raw = errorBody()?.string()
        if (!raw.isNullOrBlank()) {
            Gson().fromJson(raw, ErrorBody::class.java)?.message ?: defaultMsg
        } else {
            defaultMsg
        }
    } catch (e: Exception) {
        defaultMsg
    }
}