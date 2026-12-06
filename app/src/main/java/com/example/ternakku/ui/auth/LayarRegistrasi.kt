package com.example.ternakku.ui.auth
import android.util.Patterns
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ternakku.R

// Layar registrasi: setelah berhasil daftar, kembali ke layar login
@Composable
fun LayarRegistrasi(
    onRegistrasiBerhasil: () -> Unit,
    onKembaliKeLogin: () -> Unit,
    authViewModel: AuthViewModel = viewModel()
) {
    val state = authViewModel.uiState

    // Teks pesan validasi diambil di sini, bukan di dalam onClick
    val pesanWajibIsi = stringResource(R.string.required_field)
    val pesanEmailSalah = stringResource(R.string.email_invalid)
    val pesanPasswordPendek = stringResource(R.string.password_short)

    // Nilai input disimpan agar tidak hilang saat layar diputar
    var username by rememberSaveable { mutableStateOf("") }
    var email by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }

    // Pesan error dari validasi form sebelum data dikirim ke server
    var pesanLokal by remember { mutableStateOf<String?>(null) }

    // Kembali ke login begitu registrasi berhasil
    LaunchedEffect(state.isRegistered) {
        if (state.isRegistered) onRegistrasiBerhasil()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(dimensionResource(R.dimen.spacing_large)),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = stringResource(R.string.register_title),
            style = MaterialTheme.typography.headlineMedium
        )

        Spacer(modifier = Modifier.height(dimensionResource(R.dimen.spacing_large)))

        // Kolom username
        OutlinedTextField(
            value = username,
            onValueChange = {
                username = it
                pesanLokal = null
            },
            label = { Text(stringResource(R.string.username)) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(dimensionResource(R.dimen.spacing_medium)))

        // Kolom email
        OutlinedTextField(
            value = email,
            onValueChange = {
                email = it
                pesanLokal = null
            },
            label = { Text(stringResource(R.string.email)) },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(dimensionResource(R.dimen.spacing_medium)))

        // Kolom password, karakternya disamarkan
        OutlinedTextField(
            value = password,
            onValueChange = {
                password = it
                pesanLokal = null
            },
            label = { Text(stringResource(R.string.password)) },
            singleLine = true,
            visualTransformation = PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            modifier = Modifier.fillMaxWidth()
        )

        // Menampilkan error dari validasi form atau dari server
        val pesanTampil = pesanLokal ?: state.pesanError
        if (pesanTampil != null) {
            Spacer(modifier = Modifier.height(dimensionResource(R.dimen.spacing_small)))
            Text(
                text = pesanTampil,
                color = MaterialTheme.colorScheme.error
            )
        }

        Spacer(modifier = Modifier.height(dimensionResource(R.dimen.spacing_large)))

        // Saat loading, tombol diganti indikator putar
        if (state.isLoading) {
            CircularProgressIndicator()
        } else {
            Button(
                onClick = {
                    when {
                        username.isBlank() || email.isBlank() || password.isBlank() ->
                            pesanLokal = pesanWajibIsi
                        !Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches() ->
                            pesanLokal = pesanEmailSalah
                        password.length < 6 ->
                            pesanLokal = pesanPasswordPendek
                        else -> authViewModel.register(username.trim(), email.trim(), password)
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(stringResource(R.string.btn_register))
            }
        }

        Spacer(modifier = Modifier.height(dimensionResource(R.dimen.spacing_small)))

        // Kembali ke layar login jika sudah punya akun
        TextButton(onClick = onKembaliKeLogin) {
            Text(stringResource(R.string.btn_login))
        }
    }
}