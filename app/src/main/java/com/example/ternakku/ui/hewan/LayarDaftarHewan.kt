package com.example.ternakku.ui.hewan


import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ternakku.R
import com.example.ternakku.data.model.Hewan
import com.example.ternakku.ui.auth.AuthViewModel

// Layar daftar hewan: menampilkan semua data, form tambah, edit, dan hapus
@Composable
fun LayarDaftarHewan(
    onTambahHewan: () -> Unit,
    onEditHewan: (Int) -> Unit,
    onLogout: () -> Unit,
    hewanViewModel: HewanViewModel = viewModel(),
    authViewModel: AuthViewModel = viewModel()
) {
    val state = hewanViewModel.uiState

    // Hewan yang sedang menunggu konfirmasi hapus
    var hewanAkanDihapus by remember { mutableStateOf<Hewan?>(null) }

    // Data diambil ulang setiap layar ini tampil lagi, misalnya setelah kembali dari form
    LifecycleResumeEffect(Unit) {
        hewanViewModel.muatHewan()
        onPauseOrDispose { }
    }

    // Setelah hapus berhasil, status direset lalu daftar dimuat ulang
    LaunchedEffect(state.isSelesai) {
        if (state.isSelesai) {
            hewanViewModel.resetSelesai()
            hewanViewModel.muatHewan()
        }
    }

    // Dialog konfirmasi sebelum data benar-benar dihapus
    hewanAkanDihapus?.let { hewan ->
        AlertDialog(
            onDismissRequest = { hewanAkanDihapus = null },
            text = { Text(stringResource(R.string.tanya)) },
            confirmButton = {
                TextButton(onClick = {
                    hewan.id?.let { hewanViewModel.hapusHewan(it) }
                    hewanAkanDihapus = null
                }) {
                    Text(stringResource(R.string.yes))
                }
            },
            dismissButton = {
                TextButton(onClick = { hewanAkanDihapus = null }) {
                    Text(stringResource(R.string.no))
                }
            }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(dimensionResource(R.dimen.spacing_medium))
    ) {
        // Judul halaman dan tombol logout
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = stringResource(R.string.hewan_title),
                style = MaterialTheme.typography.headlineMedium
            )
            TextButton(onClick = {
                authViewModel.logout()
                onLogout()
            }) {
                Text(stringResource(R.string.logout))
            }
        }

        Spacer(modifier = Modifier.height(dimensionResource(R.dimen.spacing_medium)))

        // Tombol untuk membuka form tambah hewan
        Button(
            onClick = onTambahHewan,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(stringResource(R.string.entry_hewan))
        }

        Spacer(modifier = Modifier.height(dimensionResource(R.dimen.spacing_medium)))

        // Menampilkan loading, error, daftar kosong, atau daftar hewan
        when {
            state.isLoading -> {
                CircularProgressIndicator(
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                )
            }

            state.pesanError != null -> {
                Text(
                    text = state.pesanError,
                    color = MaterialTheme.colorScheme.error
                )
                Button(onClick = { hewanViewModel.muatHewan() }) {
                    Text(stringResource(R.string.retry))
                }
            }

            state.daftarHewan.isEmpty() -> {
                Text(stringResource(R.string.deskripsi_no_item))
            }

            else -> {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_small))
                ) {
                    items(state.daftarHewan, key = { it.id ?: 0 }) { hewan ->
                        // Klik kartu untuk membuka form edit
                        Card(
                            onClick = { hewan.id?.let { onEditHewan(it) } },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(dimensionResource(R.dimen.spacing_medium))) {
                                Text(
                                    text = hewan.nama,
                                    style = MaterialTheme.typography.titleMedium
                                )
                                Text(text = hewan.jenis)
                                Text(text = "${stringResource(R.string.harga)}: ${hewan.harga}")
                                Text(text = "${stringResource(R.string.status)}: ${hewan.status}")

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.End
                                ) {
                                    TextButton(onClick = { hewanAkanDihapus = hewan }) {
                                        Text(stringResource(R.string.delete))
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}