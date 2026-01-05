package com.example.todolist.ui.theme

import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColors = lightColorScheme(
    primary = Purple40,
    onPrimary = White,
    secondary = Purple80,
    onSecondary = White,
    background = Color(0xFFF7F6F9),
    surface = White,
    onSurface = Black
)

private val DarkColors = darkColorScheme(
    primary = Purple80,
    onPrimary = Black,
    secondary = Purple40,
    onSecondary = Black
)

@Composable
fun ToDoListTheme(
    useDarkTheme: Boolean = false,
    content: @Composable () -> Unit
) {
    val colors = if (useDarkTheme) DarkColors else LightColors
    MaterialTheme(
        colorScheme = colors,
        typography = Typography(),
        content = content
    )
}
