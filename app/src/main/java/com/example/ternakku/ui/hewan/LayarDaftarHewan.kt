package com.example.ternakku.ui.hewan


import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.Agriculture
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ternakku.R
import com.example.ternakku.data.model.Hewan
import com.example.ternakku.ui.auth.AuthViewModel

// Warna aksen sage untuk ikon dan label, warna utama tetap cokelat dari tema
private val HijauSage = Color(0xFF7D9A6A)
private val HijauSageTua = Color(0xFF4F6B3A)

// Layar katalog hewan: pencarian, filter status, daftar, tambah, edit, hapus, dan keluar
@OptIn(ExperimentalMaterial3Api::class)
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

    // Menentukan apakah dialog konfirmasi keluar ditampilkan
    var tampilkanKonfirmasiKeluar by remember { mutableStateOf(false) }

    // Kata yang diketik di bilah pencarian dan status filter yang dipilih
    var kataCari by rememberSaveable { mutableStateOf("") }
    var tampilkanFilter by rememberSaveable { mutableStateOf(false) }
    var filterStatus by rememberSaveable { mutableStateOf("semua") }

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

    // Daftar tampil dibuat dari pencarian dan filter, data asli dari ViewModel tidak diubah
    val daftarTampil = remember(state.daftarHewan, kataCari, filterStatus) {
        val kata = kataCari.trim()
        state.daftarHewan.filter { hewan ->
            val cocokStatus = filterStatus == "semua" || hewan.status == filterStatus
            val cocokKata = kata.isEmpty() ||
                    hewan.nama.contains(kata, ignoreCase = true) ||
                    hewan.jenis.contains(kata, ignoreCase = true)
            cocokStatus && cocokKata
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

    // Dialog konfirmasi keluar supaya tidak tertekan tanpa sengaja
    if (tampilkanKonfirmasiKeluar) {
        AlertDialog(
            onDismissRequest = { tampilkanKonfirmasiKeluar = false },
            title = { Text(stringResource(R.string.logout)) },
            text = { Text(stringResource(R.string.logout_confirm)) },
            confirmButton = {
                TextButton(onClick = {
                    tampilkanKonfirmasiKeluar = false
                    authViewModel.logout()
                    onLogout()
                }) {
                    Text(stringResource(R.string.ya_keluar))
                }
            },
            dismissButton = {
                TextButton(onClick = { tampilkanKonfirmasiKeluar = false }) {
                    Text(stringResource(R.string.batal))
                }
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = stringResource(R.string.hewan_title),
                        fontWeight = FontWeight.Bold
                    )
                },
                actions = {
                    IconButton(onClick = { tampilkanKonfirmasiKeluar = true }) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Logout,
                            contentDescription = stringResource(R.string.logout)
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary,
                    actionIconContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        },
        floatingActionButton = {
            // Tombol tambah berbentuk memanjang di pojok kanan bawah
            ExtendedFloatingActionButton(
                onClick = onTambahHewan,
                icon = { Icon(Icons.Filled.Add, contentDescription = null) },
                text = { Text(stringResource(R.string.entry_hewan)) },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                shape = RoundedCornerShape(16.dp)
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { isiPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(isiPadding)
                .padding(horizontal = 16.dp)
        ) {
            Spacer(modifier = Modifier.height(12.dp))

            // Baris pencarian: tombol filter di kiri, bilah pencarian kapsul di kanan
            Row(verticalAlignment = Alignment.CenterVertically) {
                FilledTonalIconButton(onClick = { tampilkanFilter = !tampilkanFilter }) {
                    Icon(
                        imageVector = Icons.Filled.FilterList,
                        contentDescription = null
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                OutlinedTextField(
                    value = kataCari,
                    onValueChange = { kataCari = it },
                    singleLine = true,
                    placeholder = { Text(stringResource(R.string.cari_hewan)) },
                    leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                    trailingIcon = {
                        if (kataCari.isNotEmpty()) {
                            IconButton(onClick = { kataCari = "" }) {
                                Icon(
                                    imageVector = Icons.Filled.Close,
                                    contentDescription = stringResource(R.string.hapus_pencarian)
                                )
                            }
                        }
                    },
                    shape = RoundedCornerShape(50),
                    modifier = Modifier.weight(1f)
                )
            }

            // Pilihan filter status, tampil hanya saat tombol filter ditekan
            if (tampilkanFilter) {
                Spacer(modifier = Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(
                        "semua" to R.string.filter_semua,
                        "tersedia" to R.string.filter_tersedia,
                        "terjual" to R.string.filter_terjual
                    ).forEach { (nilai, label) ->
                        FilterChip(
                            selected = filterStatus == nilai,
                            onClick = { filterStatus = nilai },
                            label = { Text(stringResource(label)) }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Judul bagian dengan jumlah hewan yang sedang tampil
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.bagian_ternak),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = stringResource(R.string.jumlah_hewan, daftarTampil.size),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Area daftar, mengisi ruang di antara judul bagian dan tombol tambah
            Box(modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
            ) {
                when {
                    state.isLoading -> {
                        Column(
                            modifier = Modifier.align(Alignment.Center),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = stringResource(R.string.loading),
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    state.pesanError != null -> {
                        Column(
                            modifier = Modifier.align(Alignment.Center),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = state.pesanError,
                                color = MaterialTheme.colorScheme.error,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Button(
                                onClick = { hewanViewModel.muatHewan() },
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Text(stringResource(R.string.retry))
                            }
                        }
                    }

                    // Tampilan saat data benar-benar kosong
                    state.daftarHewan.isEmpty() -> {
                        Column(
                            modifier = Modifier.align(Alignment.Center),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            HewanBergerak(ukuran = 72.dp)
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = stringResource(R.string.deskripsi_no_item),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = stringResource(R.string.kosong_subtitle),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center
                            )
                        }
                    }

                    // Pencarian atau filter tidak menemukan hasil
                    daftarTampil.isEmpty() -> {
                        Text(
                            text = stringResource(R.string.hasil_kosong),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.align(Alignment.Center)
                        )
                    }

                    else -> {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(bottom = 88.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            items(daftarTampil, key = { it.id ?: 0 }) { hewan ->
                                KartuHewan(
                                    hewan = hewan,
                                    onKlik = { hewan.id?.let { onEditHewan(it) } },
                                    onHapus = { hewanAkanDihapus = hewan }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

// Kartu satu hewan: ikon animasi di kiri, teks bertingkat di tengah, tombol hapus di kanan
@Composable
private fun KartuHewan(
    hewan: Hewan,
    onKlik: () -> Unit,
    onHapus: () -> Unit
) {
    Card(
        onClick = onKlik,
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Kotak hewan bergerak di sisi kiri
            Box(
                modifier = Modifier
                    .size(84.dp)
                    .background(HijauSage.copy(alpha = 0.18f), RoundedCornerShape(14.dp)),
                contentAlignment = Alignment.Center
            ) {
                HewanBergerak(ukuran = 48.dp)
            }

            Spacer(modifier = Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                // Nama dibuat tebal, jenis dan tanggal lahir abu-abu
                Text(
                    text = hewan.nama,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = hewan.jenis,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "${stringResource(R.string.tanggal_lahir)}: ${hewan.tanggalLahir}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "${stringResource(R.string.harga)}: ${hewan.harga}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    LabelStatus(status = hewan.status)
                }
            }

            IconButton(onClick = onHapus) {
                Icon(
                    imageVector = Icons.Filled.Delete,
                    contentDescription = stringResource(R.string.delete),
                    tint = MaterialTheme.colorScheme.error
                )
            }
        }
    }
}

// Ikon peternakan statis untuk kartu dan layar kosong
@Composable
private fun HewanBergerak(ukuran: androidx.compose.ui.unit.Dp) {
    Icon(
        imageVector = Icons.Filled.Agriculture,
        contentDescription = null,
        tint = HijauSageTua,
        modifier = Modifier.size(ukuran)
    )
}

// Label status berwarna: hijau sage untuk tersedia, krem cokelat untuk terjual
@Composable
private fun LabelStatus(status: String) {
    val tersedia = status == "tersedia"
    Box(
        modifier = Modifier
            .background(
                color = if (tersedia) HijauSage.copy(alpha = 0.2f) else MaterialTheme.colorScheme.primaryContainer,
                shape = RoundedCornerShape(50)
            )
            .padding(horizontal = 10.dp, vertical = 3.dp)
    ) {
        Text(
            text = status,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold,
            color = if (tersedia) HijauSageTua else MaterialTheme.colorScheme.onPrimaryContainer
        )
    }
}