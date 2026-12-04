package com.example.poktrainer.ui.screens.splash.Pokemon
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.poktrainer.ui.Component.LoadingView
import com.example.poktrainer.ui.Components.LevelBadge
import com.example.poktrainer.ui.Components.PokemonSprite
import com.example.poktrainer.ui.Components.pokemonTypeLabel
private val TYPE_PRESETS = listOf(
    "fire", "water", "grass", "electric", "normal", "psychic",
    "poison", "flying", "bug", "rock", "ground", "ghost", "dragon", "fairy"
)

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun PokemonFormScreen(
    pokemonId: Int?,
    onBack: () -> Unit,
    onSaved: (Int) -> Unit,
    viewModel: PokemonFormViewModel = viewModel(
        key = "pokemon_form_${pokemonId ?: "new"}",
        factory = PokemonFormViewModel.factory(pokemonId),
    ),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(state.savedPokemonId) {
        state.savedPokemonId?.let { onSaved(it) }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (state.isEdit) "Editar ${state.nombre}" else "Capturar Pokémon") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null)
                    }
                },
            )
        }
    ) { padding ->
        if (state.isLoadingInitial) {
            LoadingView(Modifier.padding(padding))
            return@Scaffold
        }

        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .imePadding()
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(16.dp),
                ) {
                    PokemonSprite(
                        spriteUrl = state.spriteUrl,
                        contentDescription = state.nombre,
                        size = 88.dp,
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = if (state.isEdit)
                            "Cambiar el nombre actualizará el sprite desde PokéAPI"
                        else
                            "Si coincide con PokéAPI, asignaremos el sprite oficial",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            OutlinedTextField(
                value = state.nombre,
                onValueChange = viewModel::onNombreChange,
                label = { Text("Nombre") },
                placeholder = { Text("Pikachu") },
                isError = state.fieldErrors.containsKey("nombre"),
                supportingText = state.fieldErrors["nombre"]?.let { { Text(it) } },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )

            OutlinedTextField(
                value = state.tipo,
                onValueChange = viewModel::onTipoChange,
                label = { Text("Tipo(s)") },
                placeholder = { Text("electric o grass,poison") },
                isError = state.fieldErrors.containsKey("tipo"),
                supportingText = state.fieldErrors["tipo"]?.let { { Text(it) } },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )

            val selectedTypes = state.tipo.split(",").map { it.trim().lowercase() }.toSet()
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                TYPE_PRESETS.forEach { preset ->
                    FilterChip(
                        selected = preset in selectedTypes,
                        onClick = { viewModel.toggleTypePreset(preset) },
                        label = { Text(pokemonTypeLabel(preset)) },
                    )
                }
            }

            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("Nivel", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    LevelBadge(text = "Nv. ${state.nivel}")
                }
                Slider(
                    value = state.nivel.toFloat(),
                    onValueChange = { viewModel.onNivelChange(it.toInt()) },
                    valueRange = 1f..100f,
                )
            }

            if (state.errorMessage != null) {
                Text(
                    text = state.errorMessage!!,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall,
                )
            }

            Button(
                onClick = viewModel::save,
                enabled = !state.isSaving,
                shape = CircleShape,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
            ) {
                if (state.isSaving) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        strokeWidth = 2.dp,
                        color = MaterialTheme.colorScheme.onPrimary,
                    )
                } else {
                    Text(if (state.isEdit) "Guardar cambios" else "Capturar")
                }
            }
        }
    }
}
