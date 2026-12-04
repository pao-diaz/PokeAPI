package com.example.poktrainer.ui.screens.splash.Pokemon
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.poktrainer.ui.Component.ConfirmDialog
import com.example.poktrainer.ui.Component.ErrorView
import com.example.poktrainer.ui.Component.LoadingView
import com.example.poktrainer.ui.Components.LevelBadge
import com.example.poktrainer.ui.Components.PokemonSprite
import com.example.poktrainer.ui.Components.TypeChip
import com.example.poktrainer.ui.Components.pokemonTypeColor

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PokemonDetailScreen(
    id: Int,
    onBack: () -> Unit,
    onEdit: () -> Unit,
    onTrainerClick: (Int) -> Unit,
    viewModel: PokemonDetailViewModel = viewModel(
        key = "pokemon_detail_$id",
        factory = PokemonDetailViewModel.factory(id),
    ),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(state.isDeleted) {
        if (state.isDeleted) onBack()
    }

    LaunchedEffect(state.snackbarMessage) {
        state.snackbarMessage?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearSnackbar()
        }
    }

    if (state.showDeleteDialog && state.pokemon != null) {
        ConfirmDialog(
            title = "¿Liberar a ${state.pokemon!!.nombre}?",
            text = "Esta acción no se puede deshacer.",
            confirmLabel = "Liberar",
            onConfirm = viewModel::confirmDelete,
            onDismiss = viewModel::closeDeleteDialog,
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(state.pokemon?.nombre ?: "Detalle") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null)
                    }
                },
                actions = {
                    if (state.isOwner) {
                        IconButton(onClick = onEdit) {
                            Icon(Icons.Default.Edit, contentDescription = "Editar")
                        }
                        IconButton(onClick = viewModel::openDeleteDialog) {
                            Icon(
                                Icons.Default.Delete,
                                contentDescription = "Liberar",
                                tint = MaterialTheme.colorScheme.error,
                            )
                        }
                    }
                },
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { padding ->
        when {
            state.isLoading -> LoadingView(Modifier.padding(padding))
            state.errorMessage != null -> ErrorView(
                message = state.errorMessage!!,
                onRetry = viewModel::load,
                modifier = Modifier.padding(padding),
            )
            state.pokemon != null -> {
                val poke = state.pokemon!!
                val typeColor = pokemonTypeColor(poke.tipos.firstOrNull().orEmpty())

                Column(
                    modifier = Modifier
                        .padding(padding)
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState()),
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(220.dp)
                            .background(
                                Brush.verticalGradient(
                                    listOf(typeColor.copy(alpha = 0.35f), MaterialTheme.colorScheme.surface)
                                )
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        PokemonSprite(
                            spriteUrl = poke.spriteUrl,
                            contentDescription = poke.nombre,
                            size = 160.dp,
                        )
                    }

                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = poke.nombre,
                                style = MaterialTheme.typography.headlineMedium,
                                fontWeight = FontWeight.Bold,
                            )
                            LevelBadge(text = "Nv. ${poke.nivel}")
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            poke.tipos.forEach { TypeChip(type = it) }
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = "Progreso de nivel (${poke.nivel} / 100)",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            LinearProgressIndicator(
                                progress = { (poke.nivel / 100f).coerceIn(0f, 1f) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(10.dp)
                                    .clip(RoundedCornerShape(5.dp)),
                            )
                        }

                        poke.trainer?.let { trainer ->
                            OutlinedCard(
                                onClick = { onTrainerClick(trainer.id) },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                ) {
                                    Icon(Icons.Default.Person, contentDescription = null)
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "Entrenador",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                        Text(
                                            text = "${trainer.name} · ${trainer.region}",
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                        )
                                    }
                                    Icon(Icons.Default.ChevronRight, contentDescription = null)
                                }
                            }
                        }

                        if (state.isOwner) {
                            Spacer(Modifier.height(8.dp))
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                FilledTonalButton(
                                    onClick = onEdit,
                                    modifier = Modifier.weight(1f),
                                ) {
                                    Text("Editar")
                                }
                                OutlinedButton(
                                    onClick = viewModel::openDeleteDialog,
                                    colors = ButtonDefaults.outlinedButtonColors(
                                        contentColor = MaterialTheme.colorScheme.error
                                    ),
                                    modifier = Modifier.weight(1f),
                                ) {
                                    Text("Liberar")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

