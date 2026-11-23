package com.xxd.compose.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionContext
import androidx.compose.runtime.CompositionLocalContext
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

/**
 * 1. 自定义扩展颜色数据类（用于存放不属于 Material 3 标准 ColorScheme 的额外业务颜色）
 */
@Immutable
data class CustomColors(
    val warningColor: Color = Color(0xFFFF9800), // 警告橙色
    val successColor: Color = Color(0xFF4CAF50), // 成功绿色
    val brandAccent: Color = Color(0xFFE91E63)   // 品牌特色粉色
)

/**
 * 2. 创建一个全局的 CompositionLocal 实例, 可以没有初始值
 */
val LocalCustomColors = staticCompositionLocalOf { CustomColors() }

/**
 * 3. 提供类似 MaterialTheme.colorScheme 的便捷访问入口
 */
object CustomTheme {
    val colors: CustomColors
        @Composable
        get() = LocalCustomColors.current
}

private val DarkColorScheme = darkColorScheme(
    primary = Purple80,
    secondary = PurpleGrey80,
    tertiary = Pink80
)

private val LightColorScheme = lightColorScheme(
    primary = Purple40,
    secondary = PurpleGrey40,
    tertiary = Pink40

    /* Other default colors to override
    background = Color(0xFFFFFBFE),
    surface = Color(0xFFFFFBFE),
    onPrimary = Color.White,
    onSecondary = Color.White,
    onTertiary = Color.White,
    onBackground = Color(0xFF1C1B1F),
    onSurface = Color(0xFF1C1B1F),
    */
)

@Composable
fun MatrixAndroidTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // Dynamic color is available on Android 12+
    dynamicColor: Boolean = false,
    customColors: CustomColors = CustomColors(),
    content: @Composable () -> Unit
) {
    // 这里的功能是根据手机壁纸背景颜色，动态调整系统UI配色，一般不需要
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            // 浅色模式下取系统动态调色板
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    // 使用 CompositionLocalProvider 将自定义颜色传递下去
    CompositionLocalProvider(LocalCustomColors provides customColors) {
        // 剔除了繁琐且即将废弃的 Activity Window/statusBarColor SideEffect 逻辑
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            content = content
        )
    }
}
/**
 * 在传统 View 体系中，处理全屏沉浸式通常依赖 fitsSystemWindows、SYSTEM_UI_FLAG_* 以及复杂的 OnApplyWindowInsetsListener。
 * 而在现代 Compose 体系中，Edge-to-Edge（边缘到边缘）已经成为标准，
 * 核心理念是：UI 默认铺满整个物理屏幕（包括状态栏、导航栏、刘海屏区域），由 Compose 组件通过声明式的 WindowInsets 按需避让或主动填充系统栏。
 */
@Deprecated("早期的写法")
@Composable
fun MatrixAndroidThemeDeprecated(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // Dynamic color is available on Android 12+
    dynamicColor: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }

        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = colorScheme.primary.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = darkTheme
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}















