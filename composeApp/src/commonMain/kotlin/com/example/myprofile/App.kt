package com.example.myprofile

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.myprofile.components.BottomNavBar
import com.example.myprofile.data.SettingsRepository
import com.example.myprofile.navigation.AppNavigation
import com.example.myprofile.navigation.Screen
import com.example.myprofile.platform.NetworkMonitor
import com.example.myprofile.theme.AppColors
import org.koin.compose.KoinContext
import org.koin.compose.koinInject

private val bottomNavRoutes = setOf(
    Screen.Notes.route,
    Screen.Favorites.route,
    Screen.AIChat.route,
    Screen.Profile.route,
    Screen.Settings.route
)

// ── Dark color scheme ─────────────────────────────────────────────────────
private val RefDarkColors = darkColorScheme(
    primary            = AppColors.AccentYellow,
    onPrimary          = Color(0xFF1A1200),
    secondary          = AppColors.AccentGreen,
    onSecondary        = Color(0xFF001A08),
    tertiary           = AppColors.AccentPurple,
    onTertiary         = Color(0xFF0D0020),
    background         = AppColors.BackgroundDark,
    onBackground       = Color(0xFFF0F0FF),
    surface            = AppColors.SurfaceDark,
    onSurface          = Color(0xFFD0D0E8),
    surfaceVariant     = AppColors.SurfaceCardDark,
    onSurfaceVariant   = Color(0xFFB0B0CC),
    outline            = Color(0xFF3A3A52),
    error              = Color(0xFFFF6B8A)
)

// ── Light color scheme ────────────────────────────────────────────────────
private val RefLightColors = lightColorScheme(
    primary            = Color(0xFF5C4EEB),
    onPrimary          = Color.White,
    secondary          = Color(0xFF2DBD7E),
    onSecondary        = Color.White,
    tertiary           = Color(0xFF9B7EFF),
    onTertiary         = Color.White,
    background         = AppColors.BackgroundLight,
    onBackground       = AppColors.TextPrimaryLight,
    surface            = AppColors.SurfaceLight,
    onSurface          = AppColors.TextPrimaryLight,
    surfaceVariant     = Color(0xFFF0F0FA),
    onSurfaceVariant   = AppColors.TextSecondaryLight,
    outline            = Color(0xFFDDDDEE),
    error              = Color(0xFFE53935)
)

@Composable
fun App() {
    KoinContext {
        AppContent()
    }
}

@Composable
private fun AppContent() {
    val settingsRepo: SettingsRepository = koinInject()
    val networkMonitor: NetworkMonitor   = koinInject()

    val currentTheme by settingsRepo.themeFlow.collectAsState()
    val systemIsDark  = isSystemInDarkTheme()

    val useDarkTheme = when (currentTheme) {
        SettingsRepository.THEME_DARK  -> true
        SettingsRepository.THEME_LIGHT -> false
        else                           -> systemIsDark
    }

    val isConnected by networkMonitor
        .observeConnectivity()
        .collectAsState(initial = true)

    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    MaterialTheme(
        colorScheme = if (useDarkTheme) RefDarkColors else RefLightColors
    ) {
        Scaffold(
            bottomBar = {
                if (currentRoute in bottomNavRoutes) {
                    BottomNavBar(navController = navController)
                }
            }
        ) { padding ->
            Column(modifier = Modifier.padding(padding)) {
                NetworkStatusIndicator(isConnected = isConnected)
                AppNavigation(navController = navController)
            }
        }
    }
}

@Composable
fun NetworkStatusIndicator(isConnected: Boolean) {
    AnimatedVisibility(visible = !isConnected) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color    = MaterialTheme.colorScheme.error
        ) {
            Row(
                modifier          = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector        = Icons.Default.CloudOff,
                    contentDescription = "Offline",
                    tint               = MaterialTheme.colorScheme.onError,
                    modifier           = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text  = "Tidak ada koneksi internet",
                    color = MaterialTheme.colorScheme.onError,
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }
}
