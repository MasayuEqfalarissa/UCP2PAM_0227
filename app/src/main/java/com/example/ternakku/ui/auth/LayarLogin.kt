package com.example.ternakku.ui.auth

import android.util.Patterns
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ternakku.R

// Aksen hijau sage untuk ikon, warna utama tetap cokelat dari tema
private val HijauSage = Color(0xFF7D9A6A)

// Layar login: menerima aksi pindah halaman dari NavigasiUtama
@Composable
fun LayarLogin(
    onLoginBerhasil: () -> Unit,
    onKeRegistrasi: () -> Unit,
    authViewModel: AuthViewModel = viewModel()
) {
    val state = authViewModel.uiState

    // Teks pesan validasi diambil di sini, bukan di dalam onClick
    val pesanWajibIsi = stringResource(R.string.required_field)
    val pesanEmailSalah = stringResource(R.string.email_invalid)

    // Nilai input disimpan agar tidak hilang saat layar diputar
    var email by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    var sembunyikanPassword by rememberSaveable { mutableStateOf(true) }

    // Pesan error dari validasi form sebelum data dikirim ke server
    var pesanLokal by remember { mutableStateOf<String?>(null) }

    // Pindah ke layar utama begitu login berhasil
    LaunchedEffect(state.isLoggedIn) {
        if (state.isLoggedIn) onLoginBerhasil()
    }

    val pesanTampil = pesanLokal ?: state.pesanError

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Header: ikon hewan dan nama aplikasi
        Box(
            modifier = Modifier
                .size(88.dp)
                .background(HijauSage.copy(alpha = 0.2f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = painterResource(R.drawable.ic_peternakan),
                contentDescription = null,
                modifier = Modifier
                    .size(150.dp)
                    .clip(RoundedCornerShape(28.dp))
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = stringResource(R.string.app_name),
            style = MaterialTheme.typography.headlineLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )

        Text(
            text = stringResource(R.string.login_subtitle),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(28.dp))

        // Card berisi form login dengan sudut melengkung
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Kolom email dengan ikon amplop di depan
                OutlinedTextField(
                    value = email,
                    onValueChange = {
                        email = it
                        pesanLokal = null
                    },
                    label = { Text(stringResource(R.string.email)) },
                    singleLine = true,
                    leadingIcon = { Icon(Icons.Filled.Email, contentDescription = null) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                // Kolom password dengan ikon gembok dan tombol mata
                OutlinedTextField(
                    value = password,
                    onValueChange = {
                        password = it
                        pesanLokal = null
                    },
                    label = { Text(stringResource(R.string.password)) },
                    singleLine = true,
                    leadingIcon = { Icon(Icons.Filled.Lock, contentDescription = null) },
                    trailingIcon = {
                        IconButton(onClick = { sembunyikanPassword = !sembunyikanPassword }) {
                            Icon(
                                imageVector = if (sembunyikanPassword) Icons.Filled.Visibility else Icons.Filled.VisibilityOff,
                                contentDescription = stringResource(
                                    if (sembunyikanPassword) R.string.tampilkan_password else R.string.sembunyikan_password
                                )
                            )
                        }
                    },
                    visualTransformation = if (sembunyikanPassword) {
                        PasswordVisualTransformation()
                    } else {
                        VisualTransformation.None
                    },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                // Pesan error dari validasi form atau dari server
                if (pesanTampil != null) {
                    Text(
                        text = pesanTampil,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))

                // Tombol lebar penuh, saat loading menampilkan indikator di dalamnya
                Button(
                    onClick = {
                        if (!state.isLoading) {
                            when {
                                email.isBlank() || password.isBlank() ->
                                    pesanLokal = pesanWajibIsi
                                !Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches() ->
                                    pesanLokal = pesanEmailSalah
                                else -> authViewModel.login(email.trim(), password)
                            }
                        }
                    },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                ) {
                    if (state.isLoading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(22.dp),
                            color = MaterialTheme.colorScheme.onPrimary,
                            strokeWidth = 2.dp
                        )
                    } else {
                        Text(
                            text = stringResource(R.string.btn_login),
                            style = MaterialTheme.typography.titleMedium
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Ajakan untuk membuka layar registrasi
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = stringResource(R.string.belum_akun),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            TextButton(onClick = onKeRegistrasi) {
                Text(
                    text = stringResource(R.string.btn_register),
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}