package com.example.ternakku.ui.auth

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.ternakku.R
import com.example.ternakku.data.model.LoginRequest
import com.example.ternakku.data.model.RegisterRequest
import com.example.ternakku.data.remote.TernakKUApp
import kotlinx.coroutines.launch
import java.io.IOException

// Keadaan layar login dan register yang dibaca oleh UI
data class AuthUiState(
    val isLoading: Boolean = false,
    val isLoggedIn: Boolean = false,
    val isRegistered: Boolean = false,
    val pesanError: String? = null
)

class AuthViewModel(application: Application) : AndroidViewModel(application) {

    // Repository diambil dari container yang dibuat di TernakKUApp
    private val authRepository = (application as TernakKUApp).container.authRepository

    // State yang diamati UI, setiap perubahan akan memperbarui layar
    var uiState by mutableStateOf(AuthUiState())
        private set

    // Mengambil teks dari strings.xml
    private fun ambilString(id: Int): String = getApplication<Application>().getString(id)

    fun register(username: String, email: String, password: String) {
        viewModelScope.launch {
            uiState = uiState.copy(isLoading = true, pesanError = null)
            try {
                val response = authRepository.register(RegisterRequest(username, email, password))
                uiState = if (response.isSuccessful) {
                    uiState.copy(isLoading = false, isRegistered = true)
                } else {
                    uiState.copy(isLoading = false, pesanError = ambilString(R.string.error_generic))
                }
            } catch (e: IOException) {
                // Server tidak bisa dihubungi, misalnya backend belum berjalan
                uiState = uiState.copy(isLoading = false, pesanError = ambilString(R.string.error_network))
            }
        }
    }

    fun login(email: String, password: String) {
        viewModelScope.launch {
            uiState = uiState.copy(isLoading = true, pesanError = null)
            try {
                val response = authRepository.login(LoginRequest(email, password))
                uiState = if (response.isSuccessful) {
                    uiState.copy(isLoading = false, isLoggedIn = true)
                } else {
                    // 401 berarti email atau password salah
                    val pesan = if (response.code() == 401) {
                        ambilString(R.string.login_failed)
                    } else {
                        ambilString(R.string.error_generic)
                    }
                    uiState.copy(isLoading = false, pesanError = pesan)
                }
            } catch (e: IOException) {
                uiState = uiState.copy(isLoading = false, pesanError = ambilString(R.string.error_network))
            }
        }
    }

    // Menghapus token dan mengembalikan state ke awal
    fun logout() {
        viewModelScope.launch {
            authRepository.logout()
            uiState = AuthUiState()
        }
    }
}