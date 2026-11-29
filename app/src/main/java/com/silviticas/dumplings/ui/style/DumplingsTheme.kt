package com.silviticas.dumplings.ui.style

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

/**
 * 应用主题。
 *
 * 以前走 Accompanist 的 Mdc3Theme：从 XML 主题里读 ColorScheme / Typography / Shapes 再喂给 Compose。
 * 那个库已停止维护（Accompanist themeadapter 已归档），编译时一直在报 deprecation，所以改成显式声明：
 * 配色直接对齐 values/themes.xml 与 values-night/themes.xml 里原来的取值，切换前后观感一致。
 *
 * 深色仍按系统设置切换，与原 Mdc3Theme 读夜间资源的行为一致。
 */
private val LightScheme = lightColorScheme(
    primary = Color(0xFF344955),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFF9AA33),
    onPrimaryContainer = Color(0xFF000000),
    secondary = Color(0xFFF9AA33),
    onSecondary = Color(0xFF000000),
    secondaryContainer = Color(0xFFFBD790),
    onSecondaryContainer = Color(0xFF232F34),
    tertiary = Color(0xFF6C63FF),
    onTertiary = Color(0xFFFFFFFF),
    background = Color(0xFFEEF0F2),
    onBackground = Color(0xFF000000),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF000000),
    surfaceVariant = Color(0xFFF1F1F3),
    onSurfaceVariant = Color(0xFF777777),
    error = Color(0xFFFF4C5D),
    onError = Color(0xFF000000),
    outline = Color(0xFF8CA2AE),
    outlineVariant = Color(0xFFD2DBE0)
)

private val DarkScheme = darkColorScheme(
    primary = Color(0xFFADBBC4),
    onPrimary = Color(0xFF000000),
    primaryContainer = Color(0xFFFBD790),
    onPrimaryContainer = Color(0xFF000000),
    secondary = Color(0xFFFBD790),
    onSecondary = Color(0xFF000000),
    secondaryContainer = Color(0xFFF9AA33),
    onSecondaryContainer = Color(0xFF000000),
    tertiary = Color(0xFF8CA2AE),
    onTertiary = Color(0xFF000000),
    background = Color(0xFF000000),
    onBackground = Color(0xFFF0F0F0),
    surface = Color(0xFF121212),
    onSurface = Color(0xFFFFFFFF),
    surfaceVariant = Color(0xFF1E1E1E),
    onSurfaceVariant = Color(0xFFB0B0B0),
    error = Color(0xFFCF7779),
    onError = Color(0xFF000000),
    outline = Color(0xFF8CA2AE),
    outlineVariant = Color(0xFF2C2C2C)
)

@Composable
fun DumplingsTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = if (isSystemInDarkTheme()) DarkScheme else LightScheme,
        content = content
    )
}
