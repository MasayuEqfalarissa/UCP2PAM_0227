package com.example.ternakku.data.local


import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

// Penyimpanan kecil di HP, nama "ternakku_prefs" adalah nama file penyimpanannya
private val Context.dataStore by preferencesDataStore(name = "ternakku_prefs")

class TokenManager(private val context: Context) {

    // Kunci untuk menyimpan token di dalam DataStore
    private val tokenKey = stringPreferencesKey("jwt_token")

    // Token yang selalu terbaru, bisa dipantau oleh UI
    val token: Flow<String?> = context.dataStore.data.map { prefs -> prefs[tokenKey] }

    // Membaca token satu kali, dipakai saat mengirim request
    suspend fun ambilToken(): String? =
        context.dataStore.data.map { prefs -> prefs[tokenKey] }.first()

    // Menyimpan token setelah login berhasil
    suspend fun simpanToken(token: String) {
        context.dataStore.edit { prefs -> prefs[tokenKey] = token }
    }

    // Menghapus token saat logout atau sesi habis
    suspend fun hapusToken() {
        context.dataStore.edit { prefs -> prefs.remove(tokenKey) }
    }
}