package com.example.ternakku.data.model
import kotlinx.serialization.Serializable

// Data yang dikirim saat daftar akun baru
@Serializable
data class RegisterRequest(
    val username: String,
    val email: String,
    val password: String
)


// Data yang dikirim saat login
@Serializable
data class LoginRequest(
    val email: String,
    val password: String
)

// Token JWT yang diterima dari server setelah login berhasil
@Serializable
data class LoginData(
    val token: String
)

@Serializable
data class LoginResponse(
    val message: String = "",
    val token: String? = null
)