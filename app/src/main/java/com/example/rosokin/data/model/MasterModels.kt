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
