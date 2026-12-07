package com.example.ternakku.data.repository

import com.example.ternakku.data.local.TokenManager
import com.example.ternakku.data.model.LoginData
import com.example.ternakku.data.model.LoginRequest
import com.example.ternakku.data.model.LoginResponse
import com.example.ternakku.data.model.RegisterRequest
import com.example.ternakku.data.remote.ApiResponse
import com.example.ternakku.data.remote.ApiService
import kotlinx.serialization.json.JsonElement
import retrofit2.Response

// Daftar fungsi autentikasi yang bisa dipanggil ViewModel
interface AuthRepository {
    suspend fun register(body: RegisterRequest): Response<ApiResponse<JsonElement>>
    suspend fun login(body: LoginRequest): Response<LoginResponse>
    suspend fun logout()
}

// Implementasi yang memanggil server lewat ApiService
class JaringanAuthRepository(
    private val apiService: ApiService,
    private val tokenManager: TokenManager
) : AuthRepository {

    override suspend fun register(body: RegisterRequest): Response<ApiResponse<JsonElement>> =
        apiService.register(body)

    override suspend fun login(body: LoginRequest): Response<LoginResponse> {
        val response = apiService.login(body)
        response.body()?.token?.let { tokenManager.simpanToken(it) }
        return response
    }

    // Menghapus token sehingga pengguna harus login lagi
    override suspend fun logout() {
        tokenManager.hapusToken()
    }
}