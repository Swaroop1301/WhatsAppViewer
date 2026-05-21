package com.swaroop.whatsappviewer.ui.theme

import android.app.Activity
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val WhatsAppDarkColorScheme = darkColorScheme(
    primary = OutgoingBubble,
    onPrimary = TextPrimary,
    secondary = IncomingBubble,
    onSecondary = TextPrimary,
    tertiary = TextSecondary,
    background = ChatScreenBg,
    onBackground = TextPrimary,
    surface = AppBarBg,
    onSurface = TextPrimary,
    surfaceVariant = SystemMsgBg,
    onSurfaceVariant = TextSecondary,
    outline = Divider,
)

@Composable
fun WhatsAppViewerTheme(content: @Composable () -> Unit) {
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = AppBarBg.toArgb()
            window.navigationBarColor = ChatScreenBg.toArgb()
            WindowCompat.getInsetsController(window, view).apply {
                isAppearanceLightStatusBars = false
                isAppearanceLightNavigationBars = false
            }
        }
    }

    MaterialTheme(
        colorScheme = WhatsAppDarkColorScheme,
        typography = WhatsAppTypography,
        content = content
    )
}
