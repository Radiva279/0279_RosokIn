package com.example.rosokin.data.model

import com.google.gson.annotations.SerializedName

data class PickupDto(
    @SerializedName("id") val id: String,
    @SerializedName("user_id") val userId: String? = null,
    @SerializedName(value = "warga_name", alternate = ["full_name", "user_name"])
    val wargaName: String? = null,
    @SerializedName(value = "warga_phone", alternate = ["no_hp", "phone"])
    val wargaPhone: String? = null,
    @SerializedName(value = "warga_address", alternate = ["address"])
    val wargaAddress: String? = null,
    @SerializedName(value = "rt", alternate = ["warga_rt"])
    val rt: String? = null,
    @SerializedName("category_id") val categoryId: String,
    @SerializedName(value = "category_name", alternate = ["category"])
    val categoryName: String? = null,
    @SerializedName(value = "category_unit", alternate = ["unit"])
    val categoryUnit: String? = null,
    @SerializedName("location_type") val locationType: String = "Rumah",
    @SerializedName("pickup_option") val pickupOption: String = "Ikut Jadwal Rutin",
    @SerializedName("latitude") val latitude: Double? = null,
    @SerializedName("longitude") val longitude: Double? = null,
    @SerializedName("notes") val notes: String? = null,
    @SerializedName("status") val status: String = "Menunggu",
    @SerializedName("created_at") val createdAt: String? = null,
    @SerializedName("updated_at") val updatedAt: String? = null
)

data class PickupRequest(
    @SerializedName("category_id") val categoryId: String,
    @SerializedName("location_type") val locationType: String,
    @SerializedName("pickup_option") val pickupOption: String,
    @SerializedName("latitude") val latitude: Double,
    @SerializedName("longitude") val longitude: Double,
    @SerializedName("notes") val notes: String? = null
)

data class CollectionDto(
    @SerializedName("id") val id: String,
    @SerializedName("pickup_id") val pickupId: String,
    @SerializedName("admin_id") val adminId: String? = null,
    @SerializedName("admin_name") val adminName: String? = null,
    @SerializedName("weight_kg") val weightKg: Double = 0.0,
    @SerializedName("sack_count") val sackCount: Int = 1,
    @SerializedName("notes") val notes: String? = null,
    @SerializedName("collected_at") val collectedAt: String? = null
)