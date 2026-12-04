package com.example.poktrainer.ui.Components
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.poktrainer.data.remote.PokemonDto

@Composable
fun PokemonCard(
    pokemon: PokemonDto,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val firstType = pokemon.tipos.firstOrNull().orEmpty()
    val tintColor = pokemonTypeColor(firstType).copy(alpha = 0.20f)

    ElevatedCard(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.elevatedCardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        ),
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = tintColor,
                modifier = Modifier.size(72.dp),
            ) {
                PokemonSprite(
                    spriteUrl = pokemon.spriteUrl,
                    contentDescription = pokemon.nombre,
                    size = 72.dp,
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = pokemon.nombre,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                    LevelBadge(text = "Nv. ${pokemon.nivel}")
                }

                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    pokemon.tipos.forEach { tipo ->
                        TypeChip(type = tipo)
                    }
                }

                LinearProgressIndicator(
                    progress = { (pokemon.nivel / 100f).coerceIn(0f, 1f) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(4.dp)
                        .clip(RoundedCornerShape(2.dp)),
                )
            }
        }
    }
}
