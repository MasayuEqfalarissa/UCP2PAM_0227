package com.example.ternakku.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color


// Skema warna untuk mode terang
private val SkemaTerang = lightColorScheme(
    primary = CokelatUtama,
    onPrimary = Color.White,
    primaryContainer = KremLembut,
    onPrimaryContainer = CokelatTua,
    secondary = CokelatMuda,
    onSecondary = CokelatGelap,
    background = KremTerang,
    onBackground = CokelatGelap,
    surface = PutihHangat,
    onSurface = CokelatGelap,
    surfaceVariant = AbuKrem,
    onSurfaceVariant = CokelatTua,
    error = MerahError
)

// Skema warna untuk mode gelap
private val SkemaGelap = darkColorScheme(
    primary = CokelatMuda,
    onPrimary = CokelatGelap,
    primaryContainer = CokelatTua,
    onPrimaryContainer = KremLembut,
    secondary = CokelatUtama,
    background = CokelatGelap,
    onBackground = KremLembut,
    surface = Color(0xFF3E2D25),
    onSurface = KremLembut,
    surfaceVariant = Color(0xFF4E3B31),
    onSurfaceVariant = KremLembut
)

// Tema utama aplikasi, dipakai di MainActivity
@Composable
fun TernakKUTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) SkemaGelap else SkemaTerang,
        typography = Typography,
        content = content
    )
}