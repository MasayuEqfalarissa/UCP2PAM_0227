package com.example.ternakku.data.repository


import com.example.ternakku.data.model.Hewan
import com.example.ternakku.data.remote.ApiResponse
import com.example.ternakku.data.remote.ApiService
import kotlinx.serialization.json.JsonElement
import retrofit2.Response

// Daftar fungsi CRUD hewan yang bisa dipanggil ViewModel
interface HewanRepository {
    suspend fun getHewan(): Response<ApiResponse<List<Hewan>>>
    suspend fun getHewanById(id: Int): Response<ApiResponse<Hewan>>
    suspend fun tambahHewan(hewan: Hewan): Response<ApiResponse<Hewan>>
    suspend fun ubahHewan(id: Int, hewan: Hewan): Response<ApiResponse<Hewan>>
    suspend fun hapusHewan(id: Int): Response<ApiResponse<JsonElement>>
}

// Implementasi yang memanggil server lewat ApiService
class JaringanHewanRepository(
    private val apiService: ApiService
) : HewanRepository {

    override suspend fun getHewan(): Response<ApiResponse<List<Hewan>>> =
        apiService.getHewan()

    override suspend fun getHewanById(id: Int): Response<ApiResponse<Hewan>> =
        apiService.getHewanById(id)

    override suspend fun tambahHewan(hewan: Hewan): Response<ApiResponse<Hewan>> =
        apiService.tambahHewan(hewan)

    override suspend fun ubahHewan(id: Int, hewan: Hewan): Response<ApiResponse<Hewan>> =
        apiService.ubahHewan(id, hewan)

    override suspend fun hapusHewan(id: Int): Response<ApiResponse<JsonElement>> =
        apiService.hapusHewan(id)
}