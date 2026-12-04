@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)

package com.example.poketrainer.ui.screens.pokemon

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.example.poketrainer.di.AppContainer
import com.example.poketrainer.data.remote.dto.PokemonDto
import com.example.poketrainer.ui.UiState
import com.example.poketrainer.ui.screens.*

@Composable
fun PokemonListScreen(c: AppContainer, onPokemon: (Int) -> Unit, onAdd: () -> Unit) {
    val vm: PokemonListViewModel = viewModel(factory = listFactory(c))
    val state by vm.state.collectAsStateWithLifecycle()
    Scaffold(topBar = { TopAppBar(title = { Text("Mi equipo Pokémon") }) }, floatingActionButton = { FloatingActionButton(onClick = onAdd) { Text("+") } }) { pad ->
        Box(Modifier.fillMaxSize().padding(pad).padding(16.dp)) {
            when (val s = state) {
                UiState.Loading -> CircularProgressIndicator()
                is UiState.Error -> Column { Text(s.message); Button(onClick = vm::load) { Text("Reintentar") } }
                is UiState.Success -> if (s.data.isEmpty()) Text("Aún no tienes Pokémon. ¡Captura el primero!") else LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(s.data, key = { it.id }) { PokemonRow(it) { onPokemon(it.id) } }
                }
            }
        }
    }
}
@Composable
private fun PokemonRow(p: PokemonDto, onClick: () -> Unit) {
    ElevatedCard(Modifier.fillMaxWidth().clickable(onClick = onClick)) {
        Row(Modifier.padding(12.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            AsyncImage(model = p.spriteUrl, contentDescription = p.nombre, modifier = Modifier.size(76.dp))
            Column(Modifier.weight(1f)) {
                Text(p.nombre.replaceFirstChar { it.uppercase() }, style = MaterialTheme.typography.titleMedium)
                Text(p.tipo); Text("Nivel ${p.nivel}")
            }
        }
    }
}
@Composable
fun PokemonDetailScreen(c: AppContainer, id: Int, onBack: () -> Unit, onEdit: () -> Unit, onTrainer: (Int) -> Unit) {
    val vm: PokemonDetailViewModel = viewModel(factory = detailFactory(c, id))
    val state by vm.state.collectAsStateWithLifecycle()
    var confirm by remember { mutableStateOf(false) }
    Scaffold(topBar = { TopAppBar(title = { Text("Detalle Pokémon") }, navigationIcon = { TextButton(onClick = onBack) { Text("Atrás") } }) }) { pad ->
        Column(Modifier.fillMaxSize().padding(pad).padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            when (val s = state) {
                UiState.Loading -> CircularProgressIndicator()
                is UiState.Error -> Text(s.message, color = MaterialTheme.colorScheme.error)
                is UiState.Success -> {
                    AsyncImage(model = s.data.spriteUrl, contentDescription = s.data.nombre, modifier = Modifier.size(150.dp))
                    Text(s.data.nombre, style = MaterialTheme.typography.headlineMedium)
                    Text("Tipo: ${s.data.tipo}"); Text("Nivel: ${s.data.nivel}")
                    s.data.trainer?.let { TextButton(onClick = { onTrainer(it.id) }) { Text("Entrenador: ${it.name}") } }
                    Button(onClick = onEdit) { Text("Editar") }
                    OutlinedButton(onClick = { confirm = true }) { Text("Liberar Pokémon") }
                }
            }
        }
    }
    if (confirm) AlertDialog(onDismissRequest = { confirm = false }, title = { Text("¿Liberar Pokémon?") }, text = { Text("Esta acción no se puede deshacer.") }, confirmButton = { TextButton(onClick = { confirm = false; vm.release(onBack) }) { Text("Liberar") } }, dismissButton = { TextButton(onClick = { confirm = false }) { Text("Cancelar") } })
}
@Composable
fun PokemonFormScreen(c: AppContainer, id: Int?, onBack: () -> Unit, onSaved: (Int) -> Unit) {
    val vm: PokemonFormViewModel = viewModel(factory = formFactory(c, id))
    val loading by vm.loading.collectAsStateWithLifecycle()
    val message by vm.message.collectAsStateWithLifecycle()
    var name by remember { mutableStateOf("") }; var type by remember { mutableStateOf("fire") }; var level by remember { mutableFloatStateOf(1f) }
    Scaffold(topBar = { TopAppBar(title = { Text(if (id == null) "Capturar Pokémon" else "Editar Pokémon") }, navigationIcon = { TextButton(onClick = onBack) { Text("Cerrar") } }) }) { pad ->
        Column(Modifier.fillMaxSize().padding(pad).padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            OutlinedTextField(name, { name = it }, Modifier.fillMaxWidth(), label = { Text("Nombre") }, singleLine = true)
            OutlinedTextField(type, { type = it }, Modifier.fillMaxWidth(), label = { Text("Tipo (fire, water, grass...)") }, singleLine = true)
            Text("Nivel: ${level.toInt()}")
            Slider(value = level, onValueChange = { level = it }, valueRange = 1f..100f, steps = 98)
            Text("La API completa el sprite y los datos del Pokémon.")
            if (message != null) Text(message!!, color = MaterialTheme.colorScheme.error)
            Button(onClick = { vm.save(name, type, level.toInt(), onSaved) }, Modifier.fillMaxWidth(), enabled = !loading) {
                if (loading) CircularProgressIndicator(Modifier.size(20.dp)) else Text(if (id == null) "Capturar" else "Guardar cambios")
            }
        }
    }
}
