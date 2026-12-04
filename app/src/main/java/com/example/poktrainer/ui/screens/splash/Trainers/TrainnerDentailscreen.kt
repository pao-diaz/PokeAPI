package com.example.poktrainer.ui.screens.splash.Trainers
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.poktrainer.ui.Component.ErrorView
import com.example.poktrainer.ui.Component.LoadingView
import com.example.poktrainer.ui.Components.PokemonCard
import com.example.poktrainer.ui.Components.getInitials
import com.example.poktrainer.ui.screens.splash.Trainerspackage.TrainerDetailViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TrainerDetailScreen(
    id: Int,
    onBack: () -> Unit,
    onPokemonClick: (Int) -> Unit,
    onEditProfile: () -> Unit,
    viewModel: TrainerDetailViewModel = viewModel(
        key = "trainer_detail_$id",
        factory = TrainerDetailViewModel.factory(id),
    ),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(state.trainer?.name ?: "Entrenador") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null)
                    }
                },
                actions = {
                    if (state.isCurrentUser) {
                        IconButton(onClick = onEditProfile) {
                            Icon(Icons.Default.Edit, contentDescription = "Editar perfil")
                        }
                    }
                },
            )
        }
    ) { padding ->
        when {
            state.isLoading -> LoadingView(Modifier.padding(padding))
            state.errorMessage != null -> ErrorView(
                message = state.errorMessage!!,
                onRetry = viewModel::load,
                modifier = Modifier.padding(padding),
            )
            state.trainer != null -> {
                val trainer = state.trainer!!
                val team = trainer.pokemon.orEmpty()

                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier
                        .padding(padding)
                        .fillMaxSize(),
                ) {
                    item {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 8.dp),
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.secondaryContainer,
                                modifier = Modifier.size(80.dp),
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = getInitials(trainer.name),
                                        style = MaterialTheme.typography.headlineMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                                    )
                                }
                            }
                            Spacer(Modifier.height(10.dp))
                            Text(
                                text = trainer.name,
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Bold,
                            )
                            Text(
                                text = "${trainer.region} · ${team.size} Pokémon",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }

                    if (team.isEmpty()) {
                        item {
                            Text(
                                text = "Este entrenador aún no ha capturado Pokémon.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(top = 16.dp),
                            )
                        }
                    } else {
                        items(team, key = { it.id }) { poke ->
                            PokemonCard(
                                pokemon = poke,
                                onClick = { onPokemonClick(poke.id) },
                            )
                        }
                    }
                }
            }
        }
    }
}

