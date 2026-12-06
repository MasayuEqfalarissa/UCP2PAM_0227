package com.example.ternakku.ui.navigation


import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.ternakku.data.remote.TernakKUApp
import com.example.ternakku.ui.auth.LayarLogin
import com.example.ternakku.ui.auth.LayarRegistrasi
import com.example.ternakku.ui.hewan.LayarDaftarHewan
import com.example.ternakku.ui.hewan.LayarFormHewan

// Mengatur perpindahan antar layar dan menentukan layar pertama yang tampil
@Composable
fun NavigasiUtama() {
    val navController = rememberNavController()
    val tokenManager = (LocalContext.current.applicationContext as TernakKUApp).container.tokenManager

    // Jika token login sudah tersimpan, langsung buka daftar hewan. Jika belum, buka layar login
    val startDestination by produceState<String?>(initialValue = null) {
        value = if (tokenManager.ambilToken() != null) Layar.DaftarHewan.rute else Layar.Login.rute
    }

    // Navigasi baru dibuat setelah layar awal diketahui
    startDestination?.let { awal ->
        NavHost(navController = navController, startDestination = awal) {

            // Layar login
            composable(Layar.Login.rute) {
                LayarLogin(
                    onLoginBerhasil = {
                        // Login dihapus dari back stack agar tombol kembali tidak kembali ke login
                        navController.navigate(Layar.DaftarHewan.rute) {
                            popUpTo(Layar.Login.rute) { inclusive = true }
                        }
                    },
                    onKeRegistrasi = { navController.navigate(Layar.Registrasi.rute) }
                )
            }

            // Layar registrasi
            composable(Layar.Registrasi.rute) {
                LayarRegistrasi(
                    onRegistrasiBerhasil = { navController.popBackStack() },
                    onKembaliKeLogin = { navController.popBackStack() }
                )
            }

            // Layar daftar hewan
            composable(Layar.DaftarHewan.rute) {
                LayarDaftarHewan(
                    onTambahHewan = { navController.navigate(Layar.FormHewanBaru.rute) },
                    onEditHewan = { id -> navController.navigate(Layar.FormHewanEdit.buatRute(id)) },
                    onLogout = {
                        // Semua layar dihapus dari back stack setelah logout
                        navController.navigate(Layar.Login.rute) {
                            popUpTo(navController.graph.id) { inclusive = true }
                        }
                    }
                )
            }

            // Form tambah hewan, hewanId = null
            composable(Layar.FormHewanBaru.rute) {
                LayarFormHewan(
                    hewanId = null,
                    onSelesai = { navController.popBackStack() }
                )
            }

            // Form edit hewan
            composable(
                route = Layar.FormHewanEdit.rute,
                arguments = listOf(navArgument("hewanId") { type = NavType.IntType })
            ) { entry ->
                LayarFormHewan(
                    hewanId = entry.arguments?.getInt("hewanId"),
                    onSelesai = { navController.popBackStack() }
                )
            }
        }
    }
}