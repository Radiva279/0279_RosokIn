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

data class ReceiptDto(
    @SerializedName("collection_id") val collectionId: String,
    @SerializedName("pickup_id") val pickupId: String,
    @SerializedName("user_id") val userId: String,
    @SerializedName("warga_name") val wargaName: String,
    @SerializedName("warga_no_hp") val wargaNoHp: String? = null,
    @SerializedName("location_type") val locationType: String,
    @SerializedName("pickup_option") val pickupOption: String,
    @SerializedName("address") val address: String? = null,
    @SerializedName("rt") val rt: String? = null,
    @SerializedName("status") val status: String,
    @SerializedName("category_name") val categoryName: String,
    @SerializedName("category_unit") val categoryUnit: String,
    @SerializedName("weight_kg") val weightKg: Double,
    @SerializedName("sack_count") val sackCount: Int,
    @SerializedName("collection_notes") val collectionNotes: String? = null,
    @SerializedName("collected_at") val collectedAt: String,
    @SerializedName("admin_name") val adminName: String
)

data class ReceiptResponse(
    @SerializedName("success") val success: Boolean,
    @SerializedName("message") val message: String,
    @SerializedName("data") val data: ReceiptDto? = null
)

data class RecapSummaryDto(
    @SerializedName("total_collections") val totalCollections: Int = 0,
    @SerializedName("total_weight_kg") val totalWeightKg: Double = 0.0,
    @SerializedName("total_sacks") val totalSacks: Int = 0
)

data class RecapItemDto(
    @SerializedName("collection_id") val collectionId: String,
    @SerializedName("pickup_id") val pickupId: String,
    @SerializedName("collected_at") val collectedAt: String,
    @SerializedName("warga_name") val wargaName: String,
    @SerializedName("rt") val rt: String? = null,
    @SerializedName("location_type") val locationType: String,
    @SerializedName("address") val address: String? = null,
    @SerializedName("category_name") val categoryName: String,
    @SerializedName("weight_kg") val weightKg: Double,
    @SerializedName("sack_count") val sackCount: Int,
    @SerializedName("notes") val notes: String? = null,
    @SerializedName("admin_name") val adminName: String
)

data class RecapResponse(
    @SerializedName("success") val success: Boolean,
    @SerializedName("message") val message: String,
    @SerializedName("summary") val summary: RecapSummaryDto = RecapSummaryDto(),
    @SerializedName("data") val data: List<RecapItemDto> = emptyList()
)