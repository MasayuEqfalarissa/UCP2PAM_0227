package com.example.ternakku.data.remote


import com.example.ternakku.data.model.Hewan
import com.example.ternakku.data.model.LoginRequest
import com.example.ternakku.data.model.LoginResponse
import com.example.ternakku.data.model.RegisterRequest
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonElement
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

// Pembungkus semua respons server: success, message, dan data
@Serializable
data class ApiResponse<T>(
    val success: Boolean = true,
    val message: String = "",
    val data: T? = null
)

// Daftar endpoint yang bisa dipanggil ke backend
interface ApiService {

    // Daftar akun baru
    @POST("auth/register")
    suspend fun register(@Body body: RegisterRequest): Response<ApiResponse<JsonElement>>

    // Login, hasilnya berisi token
    @POST("auth/login")
    suspend fun login(@Body body: LoginRequest): Response<LoginResponse>

    // Ambil semua data hewan
    @GET("hewan")
    suspend fun getHewan(): Response<ApiResponse<List<Hewan>>>

    // Ambil satu hewan berdasarkan id
    @GET("hewan/{id}")
    suspend fun getHewanById(@Path("id") id: Int): Response<ApiResponse<Hewan>>

    // Tambah hewan baru
    @POST("hewan")
    suspend fun tambahHewan(@Body body: Hewan): Response<ApiResponse<Hewan>>

    // Ubah data hewan yang sudah ada
    @PUT("hewan/{id}")
    suspend fun ubahHewan(@Path("id") id: Int, @Body body: Hewan): Response<ApiResponse<Hewan>>

    // Hapus data hewan
    @DELETE("hewan/{id}")
    suspend fun hapusHewan(@Path("id") id: Int): Response<ApiResponse<JsonElement>>
}