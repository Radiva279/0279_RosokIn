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
