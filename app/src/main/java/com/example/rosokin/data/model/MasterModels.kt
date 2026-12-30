package com.example.rosokin.data.model

import com.google.gson.annotations.SerializedName

// === KATEGORI BARANG ROSOK ===
data class CategoryDto(
    @SerializedName("id") val id: String,
    @SerializedName("name") val name: String,
    @SerializedName("description") val description: String? = null,
    @SerializedName("unit") val unit: String = "kg",
    @SerializedName("created_at") val createdAt: String? = null,
    @SerializedName("updated_at") val updatedAt: String? = null
)

data class CategoryRequest(
    @SerializedName("name") val name: String,
    @SerializedName("description") val description: String? = null,
    @SerializedName("unit") val unit: String = "kg"
)

// === JADWAL KELILING RUTIN ===
data class ScheduleDto(
    @SerializedName("id") val id: String,
    @SerializedName("admin_id") val adminId: String,
    @SerializedName("admin_name") val adminName: String? = null,
    @SerializedName("rt") val rt: String,
    @SerializedName("collection_date") val collectionDate: String,
    @SerializedName("start_time") val startTime: String,
    @SerializedName("end_time") val endTime: String,
    @SerializedName("notes") val notes: String? = null,
    @SerializedName("created_at") val createdAt: String? = null,
    @SerializedName("updated_at") val updatedAt: String? = null
)

data class ScheduleRequest(
    @SerializedName("rt") val rt: String,
    @SerializedName("collection_date") val collectionDate: String,
    @SerializedName("start_time") val startTime: String,
    @SerializedName("end_time") val endTime: String,
    @SerializedName("notes") val notes: String? = null
)