package com.example.poktrainer.ui.Components
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.unit.dp

fun pokemonTypeColor(type: String): Color = when (type.lowercase().trim()) {
    "fire" -> Color(0xFFF08030)
    "water" -> Color(0xFF6890F0)
    "grass" -> Color(0xFF78C850)
    "electric" -> Color(0xFFF8D030)
    "poison" -> Color(0xFFA040A0)
    "normal" -> Color(0xFFA8A878)
    "psychic" -> Color(0xFFF85888)
    "ice" -> Color(0xFF98D8D8)
    "fighting" -> Color(0xFFC03028)
    "ground" -> Color(0xFFE0C068)
    "flying" -> Color(0xFFA890F0)
    "bug" -> Color(0xFFA8B820)
    "rock" -> Color(0xFFB8A038)
    "ghost" -> Color(0xFF705898)
    "dragon" -> Color(0xFF7038F8)
    "dark" -> Color(0xFF705848)
    "steel" -> Color(0xFFB8B8D0)
    "fairy" -> Color(0xFFEE99AC)
    else -> Color(0xFF9E9E9E)
}

fun pokemonTypeLabel(type: String): String = when (type.lowercase().trim()) {
    "fire" -> "Fuego"
    "water" -> "Agua"
    "grass" -> "Planta"
    "electric" -> "Eléctrico"
    "poison" -> "Veneno"
    "normal" -> "Normal"
    "psychic" -> "Psíquico"
    "ice" -> "Hielo"
    "fighting" -> "Lucha"
    "ground" -> "Tierra"
    "flying" -> "Volador"
    "bug" -> "Bicho"
    "rock" -> "Roca"
    "ghost" -> "Fantasma"
    "dragon" -> "Dragón"
    "dark" -> "Siniestro"
    "steel" -> "Acero"
    "fairy" -> "Hada"
    else -> type
}

@Composable
fun TypeChip(type: String, modifier: Modifier = Modifier) {
    val bgColor = pokemonTypeColor(type)
    val textColor = if (bgColor.luminance() > 0.5f) Color(0xFF1C1B1F) else Color.White

    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(8.dp),
        color = bgColor,
    ) {
        Text(
            text = pokemonTypeLabel(type),
            style = MaterialTheme.typography.labelMedium,
            color = textColor,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
        )
    }
}
