package com.example.ternakku.ui.hewan


import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ternakku.R

// Layar form hewan: dipakai untuk tambah (hewanId = null) dan edit (hewanId berisi id)
@Composable
fun LayarFormHewan(
    hewanId: Int?,
    onSelesai: () -> Unit,
    hewanViewModel: HewanViewModel = viewModel()
) {
    val state = hewanViewModel.uiState
    val sedangEdit = hewanId != null

    // Nilai input disimpan agar tidak hilang saat layar diputar
    var nama by rememberSaveable { mutableStateOf("") }
    var jenis by rememberSaveable { mutableStateOf("") }
    var tanggalLahir by rememberSaveable { mutableStateOf("") }
    var harga by rememberSaveable { mutableStateOf("") }
    var status by rememberSaveable { mutableStateOf("tersedia") }

    // Penanda agar data lama hanya dimasukkan ke form sekali, supaya tidak menimpa editan pengguna
    var sudahDimuat by rememberSaveable { mutableStateOf(false) }

    // Mengambil data hewan lama jika sedang mode edit
    LaunchedEffect(hewanId) {
        if (hewanId != null) hewanViewModel.muatHewanById(hewanId)
    }

    // Mengisi form saat data hewan lama sudah sampai dari server
    LaunchedEffect(state.hewanTerpilih) {
        val hewan = state.hewanTerpilih
        if (hewan != null && !sudahDimuat) {
            nama = hewan.nama
            jenis = hewan.jenis
            // Hanya ambil 10 karakter pertama agar formatnya YYYY-MM-DD
            tanggalLahir = hewan.tanggalLahir.take(10)
            harga = hewan.harga.toString()
            status = hewan.status
            sudahDimuat = true
        }
    }

    // Kembali ke daftar setelah simpan atau hapus berhasil
    LaunchedEffect(state.isSelesai) {
        if (state.isSelesai) {
            hewanViewModel.resetSelesai()
            onSelesai()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(dimensionResource(R.dimen.spacing_large))
            .verticalScroll(rememberScrollState())
    ) {
        Text(
            text = stringResource(if (sedangEdit) R.string.edit_hewan else R.string.entry_hewan),
            style = MaterialTheme.typography.headlineMedium
        )

        Spacer(modifier = Modifier.height(dimensionResource(R.dimen.spacing_large)))

        // Saat loading, form disembunyikan dan diganti indikator putar
        if (state.isLoading) {
            CircularProgressIndicator(
                modifier = Modifier.align(Alignment.CenterHorizontally)
            )
        } else {
            // Kolom nama hewan
            OutlinedTextField(
                value = nama,
                onValueChange = { nama = it },
                label = { Text(stringResource(R.string.nama)) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(dimensionResource(R.dimen.spacing_medium)))

            // Kolom jenis hewan
            OutlinedTextField(
                value = jenis,
                onValueChange = { jenis = it },
                label = { Text(stringResource(R.string.jenis)) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(dimensionResource(R.dimen.spacing_medium)))

            // Kolom tanggal lahir, formatnya YYYY-MM-DD
            OutlinedTextField(
                value = tanggalLahir,
                onValueChange = { tanggalLahir = it },
                label = { Text(stringResource(R.string.tanggal_lahir)) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(dimensionResource(R.dimen.spacing_medium)))

            // Kolom harga, hanya menerima angka
            OutlinedTextField(
                value = harga,
                onValueChange = { harga = it },
                label = { Text(stringResource(R.string.harga)) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(dimensionResource(R.dimen.spacing_medium)))

            // Pilihan status: tersedia atau terjual
            Text(
                text = stringResource(R.string.status),
                style = MaterialTheme.typography.titleMedium
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                RadioButton(
                    selected = status == "tersedia",
                    onClick = { status = "tersedia" }
                )
                Text("tersedia")
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                RadioButton(
                    selected = status == "terjual",
                    onClick = { status = "terjual" }
                )
                Text("terjual")
            }

            // Pesan error dari validasi ViewModel atau dari server
            state.pesanError?.let { pesan ->
                Spacer(modifier = Modifier.height(dimensionResource(R.dimen.spacing_small)))
                Text(
                    text = pesan,
                    color = MaterialTheme.colorScheme.error
                )
            }

            Spacer(modifier = Modifier.height(dimensionResource(R.dimen.spacing_large)))

            // Simpan, untuk tambah maupun edit
            Button(
                onClick = {
                    hewanViewModel.simpanHewan(hewanId, nama, jenis, tanggalLahir, harga, status)
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(stringResource(R.string.btn_save))
            }

            // Tombol hapus hanya muncul saat mode edit
            if (sedangEdit) {
                TextButton(
                    onClick = { hewanId?.let { hewanViewModel.hapusHewan(it) } },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(stringResource(R.string.delete))
                }
            }

            // Kembali ke daftar tanpa menyimpan
            TextButton(
                onClick = onSelesai,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(stringResource(R.string.back))
            }
        }
    }
}