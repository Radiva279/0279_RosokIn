package com.example.rosokin.data.model

import com.google.gson.annotations.SerializedName

data class CreateCollectionRequest(
    @SerializedName("pickup_id") val pickupId: String,
    @SerializedName("category_id") val categoryId: String,
    @SerializedName("weight_kg") val weightKg: Double,
    @SerializedName("sack_count") val sackCount: Int,
    @SerializedName("notes") val notes: String? = null
)

data class CollectionResponse(
    @SerializedName("success") val success: Boolean,
    @SerializedName("message") val message: String,
    @SerializedName("data") val data: CollectionDto? = null
)

