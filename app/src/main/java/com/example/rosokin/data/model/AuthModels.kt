package com.example.rosokin.data.model

import com.google.gson.annotations.SerializedName

data class UserDto(
    @SerializedName("id") val id: String,
    @SerializedName("full_name") val fullName: String,
    @SerializedName("no_hp") val noHp: String,
    @SerializedName("role") val role: String,
    @SerializedName("address") val address: String,
    @SerializedName("rt") val rt: String,
    @SerializedName("created_at") val createdAt: String? = null,
    @SerializedName("updated_at") val updatedAt: String? = null
)

data class RegisterRequest(
    @SerializedName("full_name") val fullName: String,
    @SerializedName("no_hp") val noHp: String,
    @SerializedName("password") val password: String,
    @SerializedName("address") val address: String,
    @SerializedName("rt") val rt: String
)

data class LoginRequest(
    @SerializedName("no_hp") val noHp: String,
    @SerializedName("password") val password: String
)

data class LoginData(
    @SerializedName("user") val user: UserDto,
    @SerializedName("accessToken") val accessToken: String,
    @SerializedName("refreshToken") val refreshToken: String
)

data class RefreshRequest(
    @SerializedName("refreshToken") val refreshToken: String
)

data class RefreshData(
    @SerializedName("accessToken") val accessToken: String
)

data class UpdateProfileRequest(
    @SerializedName("full_name") val fullName: String,
    @SerializedName("no_hp") val noHp: String,
    @SerializedName("address") val address: String,
    @SerializedName("rt") val rt: String
)