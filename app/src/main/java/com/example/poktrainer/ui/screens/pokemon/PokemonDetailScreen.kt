package com.example.poktrainer.ui.screens.pokemon

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.poktrainer.data.ApiResult
import com.example.poktrainer.data.local.TokenManager
import com.example.poktrainer.data.remote.dto.PokemonDto
import com.example.poktrainer.data.repository.PokemonChange
import com.example.poktrainer.data.repository.PokemonRepository
import com.example.poktrainer.ui.PreviewData
import com.example.poktrainer.ui.UiState
import com.example.poktrainer.ui.closeSessionIf401
import com.example.poktrainer.ui.components.*
import com.example.poktrainer.ui.container
import com.example.poktrainer.ui.formatDate
import com.example.poktrainer.ui.theme.PokeTrainerTheme
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class PokemonDetailViewModel(
    private val id: Int,
    private val repository: PokemonRepository,
    private val tokenManager: TokenManager,
) : ViewModel() {

    private val _uiState = MutableStateFlow<UiState<PokemonDto>>(UiState.Loading)
    val uiState: StateFlow<UiState<PokemonDto>> = _uiState.asStateFlow()

    val isOwner: StateFlow<Boolean> = combine(_uiState, tokenManager.trainerId) { s, trainerId ->
        s is UiState.Success && trainerId != null && s.data.userId == trainerId
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    private val _messages = MutableSharedFlow<String>(extraBufferCapacity = 1)
    val messages: SharedFlow<String> = _messages.asSharedFlow()

    private val _released = MutableSharedFlow<Unit>(extraBufferCapacity = 1)
    val released: SharedFlow<Unit> = _released.asSharedFlow()

    init {
        load()
        viewModelScope.launch {
            repository.changes.collect { change ->
                if (change == PokemonChange.Saved) {
                    load(showLoading = false)
                    _messages.emit("Cambios guardados")
                }
            }
        }
    }

    fun load(showLoading: Boolean = true) {
        viewModelScope.launch {
            if (showLoading) _uiState.value = UiState.Loading
            _uiState.value = when (val r = repository.getPokemon(id)) {
                is ApiResult.Success -> UiState.Success(r.data)
                is ApiResult.Error -> {
                    r.closeSessionIf401(tokenManager)
                    UiState.Error(if (r.code == 404) "Este Pokémon ya no existe" else r.message, r.code)
                }
            }
        }
    }

    fun release() {
        viewModelScope.launch {
            when (val r = repository.delete(id)) {
                is ApiResult.Success -> _released.emit(Unit)
                is ApiResult.Error -> {
                    r.closeSessionIf401(tokenManager)
                    _messages.emit(r.message)
                }
            }
        }
    }

    companion object {
        fun factory(id: Int) = viewModelFactory {
            initializer { PokemonDetailViewModel(id, container.pokemonRepository, container.tokenManager) }
        }
    }
}

@Composable
fun PokemonDetailScreen(
    id: Int,
    onBack: () -> Unit,
    onEdit: () -> Unit,
    onTrainerClick: (Int) -> Unit,
    viewModel: PokemonDetailViewModel = viewModel(factory = PokemonDetailViewModel.factory(id)),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val isOwner by viewModel.isOwner.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) { viewModel.messages.collect { snackbarHostState.showSnackbar(it) } }
    LaunchedEffect(Unit) { viewModel.released.collect { onBack() } }

    PokemonDetailContent(
        state = state,
        isOwner = isOwner,
        snackbarHostState = snackbarHostState,
        onBack = onBack,
        onEdit = onEdit,
        onRelease = viewModel::release,
        onTrainerClick = onTrainerClick,
        onRetry = { viewModel.load() },
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PokemonDetailContent(
    state: UiState<PokemonDto>,
    isOwner: Boolean,
    snackbarHostState: SnackbarHostState,
    onBack: () -> Unit,
    onEdit: () -> Unit,
    onRelease: () -> Unit,
    onTrainerClick: (Int) -> Unit,
    onRetry: () -> Unit,
) {
    var showRelease by remember { mutableStateOf(false) }
    val pokemon = (state as? UiState.Success)?.data
    val headerColor = pokemon?.tipos?.firstOrNull()?.let { typeColor(it) } ?: MaterialTheme.colorScheme.primary

    Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.surface)) {
        Box(
            Modifier.fillMaxWidth().height(320.dp)
                .clip(RoundedCornerShape(bottomStart = 32.dp, bottomEnd = 32.dp))
                .background(Brush.verticalGradient(listOf(headerColor.copy(alpha = 0.2f), headerColor.copy(alpha = 0.1f)))),
        )
        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                TopAppBar(
                    title = {},
                    navigationIcon = {
                        IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Volver") }
                    },
                    actions = {
                        if (isOwner && pokemon != null) {
                            IconButton(onClick = onEdit) { Icon(Icons.Default.Edit, "Editar") }
                            IconButton(onClick = { showRelease = true }) { Icon(Icons.Default.Delete, "Liberar") }
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent),
                )
            },
            snackbarHost = { SnackbarHost(snackbarHostState) },
        ) { padding ->
            when (state) {
                UiState.Loading -> LoadingView(Modifier.padding(padding))
                is UiState.Error -> ErrorView(
                    state.message,
                    onAction = if (state.code == 404) onBack else onRetry,
                    modifier = Modifier.padding(padding),
                    actionLabel = if (state.code == 404) "Volver" else "Reintentar",
                )
                is UiState.Success -> {
                    val p = state.data
                    Column(
                        Modifier.padding(padding).fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        Box(
                            Modifier.size(200.dp).clip(CircleShape).background(Color.White.copy(alpha = 0.6f)),
                            contentAlignment = Alignment.Center,
                        ) { PokemonSprite(p.spriteUrl, Modifier.size(168.dp), p.nombre) }

                        Text(p.nombre, style = MaterialTheme.typography.headlineMedium)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) { p.tipos.forEach { TypeChip(it) } }

                        Card(
                            Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
                        ) {
                            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                    Text("Nivel", style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                                    Text("${p.nivel} / 100", style = MaterialTheme.typography.titleMedium)
                                }
                                LinearProgressIndicator(progress = { p.nivel / 100f }, modifier = Modifier.fillMaxWidth().height(8.dp).clip(CircleShape))
                            }
                        }

                        OutlinedCard(Modifier.fillMaxWidth()) {
                            val transparent = ListItemDefaults.colors(containerColor = Color.Transparent)
                            ListItem(
                                modifier = Modifier.clickableItem { onTrainerClick(p.userId) },
                                colors = transparent,
                                overlineContent = { Text("Entrenador") },
                                headlineContent = { Text(p.trainer?.name ?: "Entrenador #${p.userId}") },
                                leadingContent = {
                                    InitialsAvatar(
                                        p.trainer?.name ?: "?", 40.dp,
                                        MaterialTheme.colorScheme.secondary, MaterialTheme.colorScheme.onSecondary,
                                    )
                                },
                                trailingContent = { Icon(Icons.Default.ChevronRight, null) },
                            )
                            HorizontalDivider()
                            ListItem(
                                colors = transparent,
                                overlineContent = { Text("Región") },
                                headlineContent = { Text(p.trainer?.region ?: "—") },
                            )
                            HorizontalDivider()
                            ListItem(
                                colors = transparent,
                                overlineContent = { Text("Capturado") },
                                headlineContent = { Text(formatDate(p.createdAt)) },
                            )
                        }
                    }
                }
            }
        }
    }

    if (showRelease && pokemon != null) {
        ConfirmDialog(
            title = "¿Liberar a ${pokemon.nombre}?",
            text = "Esta acción no se puede deshacer.",
            confirmLabel = "Liberar",
            icon = Icons.Default.Delete,
            onConfirm = { showRelease = false; onRelease() },
            onDismiss = { showRelease = false },
        )
    }
}

private fun Modifier.clickableItem(onClick: () -> Unit): Modifier =
    this.then(Modifier.clickable(onClick = onClick))

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun PokemonDetailPreview() {
    PokeTrainerTheme {
        PokemonDetailContent(
            UiState.Success(PreviewData.pikachu), true, remember { SnackbarHostState() }, {}, {}, {}, {}, {},
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun PokemonDetailNotFoundPreview() {
    PokeTrainerTheme {
        PokemonDetailContent(
            UiState.Error("Este Pokémon ya no existe", 404), false, remember { SnackbarHostState() }, {}, {}, {}, {}, {},
        )
    }
}
