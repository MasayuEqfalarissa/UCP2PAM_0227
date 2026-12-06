package com.example.ternakku.ui.navigation

// Daftar rute layar aplikasi, setiap objek mewakili satu layar
sealed class Layar(val rute: String) {

    // Layar login
    data object Login : Layar("login")

    // Layar registrasi akun baru
    data object Registrasi : Layar("registrasi")

    // Layar daftar semua hewan
    data object DaftarHewan : Layar("daftar_hewan")

    // Form untuk menambah hewan baru, tanpa id
    data object FormHewanBaru : Layar("form_hewan_baru")

    // Form untuk mengedit hewan
    data object FormHewanEdit : Layar("form_hewan_edit/{hewanId}") {

        // Membuat rute lengkap dengan id hewan yang dipilih, misalnya form_hewan_edit/3
        fun buatRute(hewanId: Int): String = "form_hewan_edit/$hewanId"
    }
}