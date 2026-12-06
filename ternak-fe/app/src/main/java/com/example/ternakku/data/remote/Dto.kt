package com.example.ternakku.data.remote

import com.google.gson.annotations.SerializedName

data class LoginRequest(
    val email: String,
    val password: String,
)

data class RegisterRequest(
    val username: String,
    val email: String,
    val password: String,
)

data class UserDto(
    val id: String,
    val username: String,
    val email: String? = null,
)

data class LoginResponse(
    val message: String? = null,
    val token: String,
    val user: UserDto,
)

data class RegisterResponse(
    val message: String? = null,
    val data: UserDto? = null,
)

data class Hewan(
    val id: Int,
    val nama: String,
    val jenis: String,
    @SerializedName("tanggal_lahir")
    val tanggalLahir: String? = null,
    val harga: Long,
    val status: String = "tersedia",
    val createdAt: String? = null,
    val updatedAt: String? = null,
) {
    val isTerjual: Boolean
        get() = status.equals("terjual", ignoreCase = true)
}

data class HewanRequest(
    val nama: String,
    val jenis: String,
    @SerializedName("tanggal_lahir")
    val tanggalLahir: String?,
    val harga: Long,
    val status: String = "tersedia",
)

data class ApiResponse<T>(
    val success: Boolean = false,
    val message: String? = null,
    val data: T? = null,
)

data class MessageResponse(
    val success: Boolean? = null,
    val message: String? = null,
)
