package com.example.peternakanku.data.model

import com.google.gson.JsonElement
import com.google.gson.annotations.SerializedName

data class RegisterRequest(
    val username: String,
    val email: String,
    val password: String
)

data class LoginRequest(
    val email: String,
    val password: String
)

data class UserDto(
    val id: String? = null,
    val username: String? = null,
    val email: String? = null
)

data class HewanDto(
    val id: Int = 0,
    val nama: String = "",
    val jenis: String = "",
    @SerializedName("tanggal_lahir") val tanggalLahir: String? = null,
    val harga: Int = 0,
    val status: String = "tersedia"
)

data class HewanRequest(
    val nama: String,
    val jenis: String,
    @SerializedName("tanggal_lahir") val tanggalLahir: String,
    val harga: Int,
    val status: String = "tersedia"
)
