package com.kanggun.manbogi.ui

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.sp
import com.kanggun.manbogi.ThemeMode
import com.kanggun.manbogi.UserSettings

// 국내 앱에서 흔한 구성: 연회색 바탕 + 흰 카드 + 진한 회색 글씨, 포인트는 초록 하나
private val Light = lightColorScheme(
    primary = Color(0xFF1B7F3B),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFE3F4E8),
    onPrimaryContainer = Color(0xFF0B3D1E),
    secondary = Color(0xFF1B7F3B),
    secondaryContainer = Color(0xFFE3F4E8),
    onSecondaryContainer = Color(0xFF0B3D1E),
    background = Color(0xFFF2F4F6),
    onBackground = Color(0xFF191F28),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF191F28),
    surfaceVariant = Color(0xFFF2F4F6),
    onSurfaceVariant = Color(0xFF5E6874),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFFFFFFF),
    surfaceContainer = Color(0xFFFFFFFF),
    surfaceContainerHigh = Color(0xFFFFFFFF),
    surfaceContainerHighest = Color(0xFFFFFFFF),
    outline = Color(0xFFB0B8C1),
    outlineVariant = Color(0xFFE5E8EB),
    error = Color(0xFFD22030),
    errorContainer = Color(0xFFFFF0F0),
    onErrorContainer = Color(0xFF8A1520),
)

private val Dark = darkColorScheme(
    primary = Color(0xFF4ADE80),
    onPrimary = Color(0xFF05301A),
    primaryContainer = Color(0xFF1F3A2A),
    onPrimaryContainer = Color(0xFFCFF5DC),
    secondary = Color(0xFF4ADE80),
    secondaryContainer = Color(0xFF1F3A2A),
    onSecondaryContainer = Color(0xFFCFF5DC),
    background = Color(0xFF101013),
    onBackground = Color(0xFFF2F3F5),
    surface = Color(0xFF1C1C21),
    onSurface = Color(0xFFF2F3F5),
    surfaceVariant = Color(0xFF2A2A31),
    onSurfaceVariant = Color(0xFFA3A9B3),
    surfaceContainerLowest = Color(0xFF1C1C21),
    surfaceContainerLow = Color(0xFF1C1C21),
    surfaceContainer = Color(0xFF1C1C21),
    surfaceContainerHigh = Color(0xFF1C1C21),
    surfaceContainerHighest = Color(0xFF3B3B44),
    outline = Color(0xFF5A5F68),
    outlineVariant = Color(0xFF2E2E35),
    error = Color(0xFFFF8A80),
    errorContainer = Color(0xFF3A1D1D),
    onErrorContainer = Color(0xFFFFB4AB),
)

private val AppType = Typography(
    headlineLarge = TextStyle(fontSize = 26.sp, fontWeight = FontWeight.Bold, lineHeight = 34.sp),
    headlineMedium = TextStyle(fontSize = 24.sp, fontWeight = FontWeight.Bold, lineHeight = 32.sp),
    titleLarge = TextStyle(fontSize = 20.sp, fontWeight = FontWeight.Bold, lineHeight = 28.sp),
    titleMedium = TextStyle(fontSize = 18.sp, fontWeight = FontWeight.Bold, lineHeight = 26.sp),
    bodyLarge = TextStyle(fontSize = 18.sp, fontWeight = FontWeight.Medium, lineHeight = 26.sp),
    bodyMedium = TextStyle(fontSize = 16.sp, lineHeight = 24.sp),
    labelLarge = TextStyle(fontSize = 17.sp, fontWeight = FontWeight.SemiBold, lineHeight = 22.sp),
    labelMedium = TextStyle(fontSize = 14.sp, fontWeight = FontWeight.SemiBold, lineHeight = 18.sp),
)

fun isDark(settings: UserSettings, system: Boolean): Boolean = when (settings.themeMode) {
    ThemeMode.SYSTEM -> system
    ThemeMode.LIGHT -> false
    ThemeMode.DARK -> true
}

@Composable
fun ManbogiTheme(settings: UserSettings, content: @Composable () -> Unit) {
    val dark = isDark(settings, isSystemInDarkTheme())
    val base = LocalDensity.current
    // 앱 안의 '글자 크기' 설정을 휴대폰 글자 크기 위에 곱해서 적용 (너무 커지지 않게 상한)
    val fontScale = (base.fontScale * settings.textSize.scale).coerceAtMost(2.0f)
    CompositionLocalProvider(LocalDensity provides Density(base.density, fontScale)) {
        MaterialTheme(
            colorScheme = if (dark) Dark else Light,
            typography = AppType,
            content = content,
        )
    }
}
