package com.sparky.androidai

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val NotebookLightColors = lightColorScheme(
    primary = Color(0xFF157447),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFD5EEDD),
    onPrimaryContainer = Color(0xFF073042),
    secondary = Color(0xFF2747D4),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFDDE3FB),
    onSecondaryContainer = Color(0xFF073042),
    tertiary = Color(0xFFB3541E),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFF8E0D0),
    onTertiaryContainer = Color(0xFF073042),
    error = Color(0xFFB3541E),
    background = Color(0xFFFBF7EE),
    onBackground = Color(0xFF073042),
    surface = Color(0xFFFFFDF7),
    onSurface = Color(0xFF073042),
    surfaceVariant = Color(0xFFF1EBDC),
    onSurfaceVariant = Color(0xFF4A6470),
    outline = Color(0xFF8A9AA0),
    outlineVariant = Color(0xFFD9D2C0)
)

private val NotebookDarkColors = darkColorScheme(
    primary = Color(0xFF6FD3A0),
    onPrimary = Color(0xFF00391F),
    primaryContainer = Color(0xFF0F5232),
    onPrimaryContainer = Color(0xFFD5EEDD),
    secondary = Color(0xFF9DB1FF),
    onSecondary = Color(0xFF0A1F6B),
    secondaryContainer = Color(0xFF1F2F7A),
    onSecondaryContainer = Color(0xFFDDE3FB),
    tertiary = Color(0xFFFFB68A),
    onTertiary = Color(0xFF552100),
    tertiaryContainer = Color(0xFF6B3410),
    onTertiaryContainer = Color(0xFFF8E0D0),
    error = Color(0xFFFFB68A),
    background = Color(0xFF0C1A20),
    onBackground = Color(0xFFE8F0EC),
    surface = Color(0xFF13242C),
    onSurface = Color(0xFFE8F0EC),
    surfaceVariant = Color(0xFF1C313A),
    onSurfaceVariant = Color(0xFFA9BCC4),
    outline = Color(0xFF6D8590),
    outlineVariant = Color(0xFF2C434D)
)

@Composable
fun InterviewTheme(darkTheme: Boolean = isSystemInDarkTheme(), content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = if (darkTheme) NotebookDarkColors else NotebookLightColors,
        typography = MaterialTheme.typography,
        content = content
    )
}

@Composable
fun NotebookCard(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            content = content
        )
    }
}
