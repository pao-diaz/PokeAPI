package com.example.poktrainer.ui.screens.pokemon

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.poktrainer.data.ApiResult
import com.example.poktrainer.data.remote.PokeApiService
import com.example.poktrainer.data.remote.dto.PokemonResponse
import com.example.poktrainer.data.safeApiCall
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class PokemonListUiState(
    val items: List<PokemonResponse> = emptyList(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
)

class PokemonListViewModel(
    private val api: PokeApiService,
) : ViewModel() {

    private val _uiState = MutableStateFlow(PokemonListUiState(isLoading = true))
    val uiState: StateFlow<PokemonListUiState> = _uiState.asStateFlow()

    private val _isRefreshing = MutableStateFlow(false)
    val isRefreshing: StateFlow<Boolean> = _isRefreshing.asStateFlow()

    private val _messages = MutableSharedFlow<String>()
    val messages: SharedFlow<String> = _messages.asSharedFlow()

    init {
        load()
    }

    fun load(showLoading: Boolean = true) {
        viewModelScope.launch {
            if (showLoading) {
                _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            }
            when (val result = safeApiCall { api.getPokemonList() }) {
                is ApiResult.Success -> {
                    _uiState.update {
                        it.copy(isLoading = false, items = result.data, errorMessage = null)
                    }
                }
                is ApiResult.Error -> {
                    _uiState.update {
                        it.copy(isLoading = false, errorMessage = result.message)
                    }
                }
            }
        }
    }

    fun refresh() {
        viewModelScope.launch {
            _isRefreshing.value = true
            when (val result = safeApiCall { api.getPokemonList() }) {
                is ApiResult.Success -> {
                    _uiState.update { it.copy(items = result.data, errorMessage = null) }
                }
                is ApiResult.Error -> {
                    _messages.emit(result.message)
                }
            }
            _isRefreshing.value = false
        }
    }

    fun release(pokemon: PokemonResponse) {
        viewModelScope.launch {
            when (val result = safeApiCall { api.deletePokemon(pokemon.id) }) {
                is ApiResult.Success -> {
                    _uiState.update { current ->
                        current.copy(items = current.items.filterNot { it.id == pokemon.id })
                    }
                    _messages.emit("${pokemon.name.ifBlank { "Pokémon #${pokemon.id}" }} fue liberado")
                }
                is ApiResult.Error -> {
                    _messages.emit(result.message)
                }
            }
        }
    }

    companion object {
        fun factory(api: PokeApiService) = viewModelFactory {
            initializer { PokemonListViewModel(api) }
        }
    }
}

@Composable
fun PokemonListScreen(
    api: PokeApiService,
    onPokemonClick: (Int) -> Unit,
    onAddClick: () -> Unit,
    viewModel: PokemonListViewModel = viewModel(factory = PokemonListViewModel.factory(api)),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val isRefreshing by viewModel.isRefreshing.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        viewModel.messages.collect { message ->
            snackbarHostState.showSnackbar(message)
        }
    }

    PokemonListContent(
        state = state,
        isRefreshing = isRefreshing,
        snackbarHostState = snackbarHostState,
        onRefresh = viewModel::refresh,
        onRetry = { viewModel.load() },
        onPokemonClick = onPokemonClick,
        onAddClick = onAddClick,
        onRelease = viewModel::release,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PokemonListContent(
    state: PokemonListUiState,
    isRefreshing: Boolean,
    snackbarHostState: SnackbarHostState,
    onRefresh: () -> Unit,
    onRetry: () -> Unit,
    onPokemonClick: (Int) -> Unit,
    onAddClick: () -> Unit,
    onRelease: (PokemonResponse) -> Unit,
) {
    val listState = rememberLazyListState()
    val scrollBehavior = TopAppBarDefaults.enterAlwaysScrollBehavior()
    val expanded by remember { derivedStateOf { listState.firstVisibleItemIndex == 0 } }
    var selectedType by rememberSaveable { mutableStateOf<String?>(null) }
    var toRelease by remember { mutableStateOf<PokemonResponse?>(null) }

    Scaffold(
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("Mi equipo")
                        if (!state.isLoading && state.errorMessage == null) {
                            Text(
                                text = "${state.items.size} Pokémon capturados",
                                style = MaterialTheme.typography.bodySmall,
                            )
                        }
                    }
                },
                actions = {
                    IconButton(onClick = onRefresh) {
                        Icon(Icons.Default.Refresh, contentDescription = "Actualizar")
                    }
                },
                scrollBehavior = scrollBehavior,
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onAddClick,
                expanded = expanded,
                icon = { Icon(Icons.Default.Add, contentDescription = null) },
                text = { Text("Capturar") },
                shape = RoundedCornerShape(16.dp),
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { padding ->
        PullToRefreshBox(
            isRefreshing = isRefreshing,
            onRefresh = onRefresh,
            modifier = Modifier
                .padding(padding)
                .fillMaxSize(),
        ) {
            when {
                state.isLoading -> {
                    CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
                }

                state.errorMessage != null -> {
                    Column(
                        modifier = Modifier
                            .align(Alignment.Center)
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Text(
                            text = state.errorMessage,
                            color = MaterialTheme.colorScheme.error,
                        )
                        Button(onClick = onRetry) {
                            Text("Reintentar")
                        }
                    }
                }

                state.items.isEmpty() -> {
                    Column(
                        modifier = Modifier
                            .align(Alignment.Center)
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Text("Aún no has capturado ningún Pokémon")
                        Button(onClick = onAddClick) {
                            Text("Capturar mi primer Pokémon")
                        }
                    }
                }

                else -> {
                    val types = state.items.mapNotNull { it.type?.takeIf { t -> t.isNotBlank() } }.distinct()
                    val shown = selectedType?.let { chosen ->
                        state.items.filter { it.type.equals(chosen, ignoreCase = true) }
                    } ?: state.items

                    Column(modifier = Modifier.fillMaxSize()) {
                        if (types.isNotEmpty()) {
                            LazyRow(
                                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                item {
                                    FilterChip(
                                        selected = selectedType == null,
                                        onClick = { selectedType = null },
                                        label = { Text("Todos") },
                                    )
                                }
                                items(types) { typeName ->
                                    FilterChip(
                                        selected = selectedType == typeName,
                                        onClick = {
                                            selectedType = if (selectedType == typeName) null else typeName
                                        },
                                        label = { Text(typeName.replaceFirstChar { it.uppercase() }) },
                                    )
                                }
                            }
                        }

                        LazyColumn(
                            state = listState,
                            contentPadding = PaddingValues(
                                start = 16.dp,
                                end = 16.dp,
                                top = 4.dp,
                                bottom = 88.dp,
                            ),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            items(shown, key = { it.id }) { pokemon ->
                                val dismissState = rememberSwipeToDismissBoxState(
                                    confirmValueChange = { value ->
                                        if (value == SwipeToDismissBoxValue.EndToStart) {
                                            toRelease = pokemon
                                        }
                                        false
                                    },
                                )
                                SwipeToDismissBox(
                                    state = dismissState,
                                    modifier = Modifier.animateItem(),
                                    enableDismissFromStartToEnd = false,
                                    backgroundContent = {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .clip(RoundedCornerShape(12.dp))
                                                .background(MaterialTheme.colorScheme.errorContainer)
                                                .padding(end = 20.dp),
                                            contentAlignment = Alignment.CenterEnd,
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Delete,
                                                contentDescription = "Liberar",
                                                tint = MaterialTheme.colorScheme.onErrorContainer,
                                            )
                                        }
                                    },
                                ) {
                                    ElevatedCard(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable { onPokemonClick(pokemon.id) },
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(16.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                        ) {
                                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                                Text(
                                                    text = pokemon.name.ifBlank { "Pokémon #${pokemon.id}" },
                                                    style = MaterialTheme.typography.titleMedium,
                                                )
                                                val subtitle = buildList {
                                                    pokemon.type?.takeIf { it.isNotBlank() }?.let { add("Tipo: $it") }
                                                    pokemon.level?.let { add("Nv. $it") }
                                                }.joinToString(" • ")
                                                if (subtitle.isNotBlank()) {
                                                    Text(
                                                        text = subtitle,
                                                        style = MaterialTheme.typography.bodyMedium,
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    toRelease?.let { pokemon ->
        AlertDialog(
            onDismissRequest = { toRelease = null },
            icon = { Icon(Icons.Default.Delete, contentDescription = null) },
            title = { Text("¿Liberar a ${pokemon.name.ifBlank { "este Pokémon" }}?") },
            text = { Text("Esta acción no se puede deshacer.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        onRelease(pokemon)
                        toRelease = null
                    },
                ) {
                    Text("Liberar")
                }
            },
            dismissButton = {
                TextButton(onClick = { toRelease = null }) {
                    Text("Cancelar")
                }
            },
        )
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun PokemonListPreview() {
    MaterialTheme {
        PokemonListContent(
            state = PokemonListUiState(
                items = listOf(
                    PokemonResponse(id = 25, name = "Pikachu", type = "electric", level = 15),
                    PokemonResponse(id = 1, name = "Bulbasaur", type = "grass", level = 10),
                ),
            ),
            isRefreshing = false,
            snackbarHostState = remember { SnackbarHostState() },
            onRefresh = {},
            onRetry = {},
            onPokemonClick = {},
            onAddClick = {},
            onRelease = {},
        )
    }
}