package com.cta.pdrc.sendero.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val SenderoColorScheme = lightColorScheme(
    primary = SenderoPrimary,
    onPrimary = Color.White,
    primaryContainer = SenderoPrimarySoft,
    onPrimaryContainer = SenderoPrimary,
    secondary = SenderoBlobAmber,
    onSecondary = SenderoTextPrimary,
    background = SenderoBackground,
    onBackground = SenderoTextPrimary,
    surface = SenderoCardWhite,
    onSurface = SenderoTextPrimary,
    surfaceVariant = SenderoCardCream,
    onSurfaceVariant = SenderoTextSecondary,
    outline = SenderoBorder,
    error = SenderoError,
    onError = Color.White
)

@Composable
fun SenderoTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = SenderoColorScheme,
        typography = Typography,
        content = content
    )
}
