package com.example.poketrainer.ui.theme

import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.foundation.isSystemInDarkTheme

private val Light = lightColorScheme(primary = PokeRed, onPrimary = androidx.compose.ui.graphics.Color.White,
    secondary = PokeDarkRed, background = PokeCream, surface = androidx.compose.ui.graphics.Color.White)
private val Dark = darkColorScheme(primary = PokeRed, secondary = PokeDarkRed)

@Composable
fun PokeTrainerTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = if (isSystemInDarkTheme()) Dark else Light, typography = Typography(), content = content)
}
