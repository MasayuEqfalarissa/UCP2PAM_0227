package com.example.ternakku.ui.hewan


import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.ternakku.R
import com.example.ternakku.data.model.Hewan
import com.example.ternakku.data.remote.TernakKUApp
import kotlinx.coroutines.launch
import java.io.IOException
import java.text.ParseException
import java.text.SimpleDateFormat
import java.util.Locale

// Keadaan layar daftar dan form hewan
data class HewanUiState(
    val isLoading: Boolean = false,
    val daftarHewan: List<Hewan> = emptyList(),
    val hewanTerpilih: Hewan? = null,
    val isSelesai: Boolean = false,
    val pesanError: String? = null
)

class HewanViewModel(application: Application) : AndroidViewModel(application) {

    // Repository diambil dari container yang dibuat di TernakKUApp
    private val hewanRepository = (application as TernakKUApp).container.hewanRepository

    var uiState by mutableStateOf(HewanUiState())
        private set

    // Mengambil teks dari strings.xml
    private fun ambilString(id: Int): String = getApplication<Application>().getString(id)

    // Memilih pesan error sesuai status code dari server
    private fun pesanGagal(kode: Int): String =
        if (kode == 401) ambilString(R.string.error_unauthorized) else ambilString(R.string.error_generic)

    // Mengambil semua data hewan untuk layar daftar
    fun muatHewan() {
        viewModelScope.launch {
            uiState = uiState.copy(isLoading = true, pesanError = null)
            try {
                val response = hewanRepository.getHewan()
                uiState = if (response.isSuccessful) {
                    uiState.copy(isLoading = false, daftarHewan = response.body()?.data ?: emptyList())
                } else {
                    uiState.copy(isLoading = false, pesanError = pesanGagal(response.code()))
                }
            } catch (e: IOException) {
                uiState = uiState.copy(isLoading = false, pesanError = ambilString(R.string.error_network))
            }
        }
    }

    // Mengambil satu hewan untuk layar edit
    fun muatHewanById(id: Int) {
        viewModelScope.launch {
            uiState = uiState.copy(isLoading = true, pesanError = null)
            try {
                val response = hewanRepository.getHewanById(id)
                uiState = if (response.isSuccessful) {
                    uiState.copy(isLoading = false, hewanTerpilih = response.body()?.data)
                } else {
                    uiState.copy(isLoading = false, pesanError = pesanGagal(response.code()))
                }
            } catch (e: IOException) {
                uiState = uiState.copy(isLoading = false, pesanError = ambilString(R.string.error_network))
            }
        }
    }

    // Dipakai untuk tambah (id = null) dan edit (id berisi angka)
    fun simpanHewan(
        id: Int?,
        nama: String,
        jenis: String,
        tanggalLahir: String,
        harga: String,
        status: String
    ) {
        // Validasi input sebelum dikirim ke server
        if (nama.isBlank() || jenis.isBlank() || tanggalLahir.isBlank() || harga.isBlank()) {
            uiState = uiState.copy(pesanError = ambilString(R.string.required_field))
            return
        }
        val hargaAngka = harga.toIntOrNull()
        if (hargaAngka == null) {
            uiState = uiState.copy(pesanError = ambilString(R.string.harga_invalid))
            return
        }
        if (!tanggalValid(tanggalLahir)) {
            uiState = uiState.copy(pesanError = ambilString(R.string.tanggal_invalid))
            return
        }

        val hewan = Hewan(
            nama = nama.trim(),
            jenis = jenis.trim(),
            tanggalLahir = tanggalLahir,
            harga = hargaAngka,
            status = status
        )

        viewModelScope.launch {
            uiState = uiState.copy(isLoading = true, pesanError = null)
            try {
                val response = if (id == null) {
                    hewanRepository.tambahHewan(hewan)
                } else {
                    hewanRepository.ubahHewan(id, hewan)
                }
                uiState = if (response.isSuccessful) {
                    uiState.copy(isLoading = false, isSelesai = true)
                } else {
                    uiState.copy(isLoading = false, pesanError = pesanGagal(response.code()))
                }
            } catch (e: IOException) {
                uiState = uiState.copy(isLoading = false, pesanError = ambilString(R.string.error_network))
            }
        }
    }

    // Menghapus satu hewan dari server
    fun hapusHewan(id: Int) {
        viewModelScope.launch {
            uiState = uiState.copy(isLoading = true, pesanError = null)
            try {
                val response = hewanRepository.hapusHewan(id)
                uiState = if (response.isSuccessful) {
                    uiState.copy(isLoading = false, isSelesai = true)
                } else {
                    uiState.copy(isLoading = false, pesanError = pesanGagal(response.code()))
                }
            } catch (e: IOException) {
                uiState = uiState.copy(isLoading = false, pesanError = ambilString(R.string.error_network))
            }
        }
    }

    // Dipanggil UI setelah navigasi kembali, agar status selesai tidak terbawa
    fun resetSelesai() {
        uiState = uiState.copy(isSelesai = false)
    }
}

// Mengecek format YYYY-MM-DD dan memastikan tanggalnya ada di kalender
fun tanggalValid(teks: String): Boolean {
    if (!Regex("\\d{4}-\\d{2}-\\d{2}").matches(teks)) return false
    return try {
        val format = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        format.isLenient = false
        format.parse(teks)
        true
    } catch (e: ParseException) {
        false
    }
}