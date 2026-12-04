@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)

package com.example.poketrainer.ui.screens.trainers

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
import com.example.poketrainer.ui.screens.*
import com.example.poketrainer.di.AppContainer
import com.example.poketrainer.ui.UiState
import com.example.poketrainer.ui.screens.TrainersViewModel
import com.example.poketrainer.ui.screens.trainersFactory

@Composable
fun TrainersScreen(c: AppContainer, onTrainer: (Int) -> Unit) {
    val vm: TrainersViewModel = viewModel(factory = trainersFactory(c))
    val state by vm.state.collectAsStateWithLifecycle()
    Scaffold(topBar = { TopAppBar(title = { Text("Entrenadores") }) }) { pad ->
        when (val s = state) {
            UiState.Loading -> CircularProgressIndicator(Modifier.padding(pad))
            is UiState.Error -> Column(Modifier.padding(pad).padding(16.dp)) { Text(s.message); Button(onClick = vm::load) { Text("Reintentar") } }
            is UiState.Success -> LazyColumn(Modifier.padding(pad).padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(s.data, key = { it.id }) { trainer ->
                    ElevatedCard(Modifier.fillMaxWidth().clickable { onTrainer(trainer.id) }) {
                        Column(Modifier.padding(16.dp)) {
                            Text(trainer.name, style = MaterialTheme.typography.titleMedium)
                            Text("${trainer.region} · ${trainer.pokemonCount ?: trainer.pokemon?.size ?: 0} Pokémon")
                        }
                    }
                }
            }
        }
    }
}
@Composable
fun TrainerDetailScreen(c: AppContainer, id: Int, onBack: () -> Unit, onPokemon: (Int) -> Unit) {
    var trainer by remember { mutableStateOf<com.example.poketrainer.data.remote.dto.TrainerDto?>(null) }
    var error by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(id) {
        when (val r = c.trainerRepository.get(id)) {
            is com.example.poketrainer.data.ApiResult.Success -> trainer = r.data
            is com.example.poketrainer.data.ApiResult.Error -> error = r.message
        }
    }
    Scaffold(topBar = { TopAppBar(title = { Text("Detalle entrenador") }, navigationIcon = { TextButton(onClick = onBack) { Text("Atrás") } }) }) { pad ->
        Column(Modifier.padding(pad).padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            if (trainer == null) { if (error == null) CircularProgressIndicator() else Text(error!!) }
            else {
                Text(trainer!!.name, style = MaterialTheme.typography.headlineMedium)
                Text(trainer!!.email); Text("Región: ${trainer!!.region}")
                Text("Equipo Pokémon")
                trainer!!.pokemon.orEmpty().forEach { p -> TextButton(onClick = { onPokemon(p.id) }) { Text("${p.nombre} · Nv. ${p.nivel}") } }
            }
        }
    }
}
