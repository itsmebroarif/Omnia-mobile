package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    accent: AppAccent = AppAccent.BLUE,
    useDynamicColor: Boolean = false,
    content: @Composable () -> Unit,
) {
    val context = LocalContext.current
    
    val colorScheme = when {
        useDynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> {
            darkColorScheme(
                primary = accent.secondary,
                onPrimary = Color.White,
                primaryContainer = accent.primary,
                onPrimaryContainer = Color.White,
                secondary = accent.secondary,
                secondaryContainer = accent.primary.copy(alpha = 0.3f),
                onSecondaryContainer = Color.White,
                background = Color(0xFF0F172A),
                surface = Color(0xFF1E293B),
                onBackground = Color(0xFFF8FAFC),
                onSurface = Color(0xFFF8FAFC),
                surfaceVariant = Color(0xFF334155),
                onSurfaceVariant = Color(0xFFCBD5E1)
            )
        }
        else -> {
            lightColorScheme(
                primary = accent.primary,
                onPrimary = Color.White,
                primaryContainer = accent.primaryContainer,
                onPrimaryContainer = accent.onPrimaryContainer,
                secondary = accent.secondary,
                secondaryContainer = accent.secondaryContainer,
                background = Color(0xFFF8FAFC),
                surface = Color.White,
                onBackground = Color(0xFF0F172A),
                onSurface = Color(0xFF0F172A),
                surfaceVariant = Color(0xFFF1F5F9),
                onSurfaceVariant = Color(0xFF475569)
            )
        }
    }

    MaterialTheme(colorScheme = colorScheme, typography = Typography, content = content)
}

