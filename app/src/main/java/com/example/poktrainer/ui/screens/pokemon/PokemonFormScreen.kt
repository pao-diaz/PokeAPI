package com.example.poktrainer.ui.screens.pokemon

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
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
import com.example.poktrainer.data.remote.dto.StorePokemonRequest
import com.example.poktrainer.data.remote.dto.UpdatePokemonRequest
import com.example.poktrainer.data.repository.PokemonRepository
import com.example.poktrainer.ui.PreviewData
import com.example.poktrainer.ui.closeSessionIf401
import com.example.poktrainer.ui.components.*
import com.example.poktrainer.ui.container
import com.example.poktrainer.ui.theme.PokeTrainerTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

data class PokemonFormUiState(
    val nombre: String = "",
    val tipo: String = "",
    val nivel: Int = 1,
    val original: PokemonDto? = null,
    val isLoadingOriginal: Boolean = false,
    val loadError: String? = null,
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val fieldErrors: Map<String, String> = emptyMap(),
    val savedPokemonId: Int? = null,
    val savedMessage: String? = null,
    val forbidden: Boolean = false,
) {
    val nombreChanged get() = original != null && nombre.trim() != original.nombre
    val tipoChanged get() = original != null && tipo.trim().lowercase() != original.tipo
    val nivelChanged get() = original != null && nivel != original.nivel

    val changesCount: Int
        get() = if (original == null) {
            listOf(nombre.isNotBlank(), tipo.isNotBlank(), nivel != 1).count { it }
        } else {
            listOf(nombreChanged, tipoChanged, nivelChanged).count { it }
        }
    val hasChanges get() = changesCount > 0
}

class PokemonFormViewModel(
    private val pokemonId: Int?,
    private val repository: PokemonRepository,
    private val tokenManager: TokenManager,
) : ViewModel() {

    private val _uiState = MutableStateFlow(PokemonFormUiState(isLoadingOriginal = pokemonId != null))
    val uiState: StateFlow<PokemonFormUiState> = _uiState.asStateFlow()

    init { loadOriginal() }

    fun loadOriginal() {
        val id = pokemonId ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingOriginal = true, loadError = null) }
            when (val r = repository.getPokemon(id)) {
                is ApiResult.Success -> _uiState.update {
                    it.copy(
                        isLoadingOriginal = false, original = r.data,
                        nombre = r.data.nombre, tipo = r.data.tipo, nivel = r.data.nivel,
                    )
                }
                is ApiResult.Error -> {
                    r.closeSessionIf401(tokenManager)
                    _uiState.update { it.copy(isLoadingOriginal = false, loadError = r.message) }
                }
            }
        }
    }

    fun onNombreChange(v: String) = _uiState.update { it.copy(nombre = v, fieldErrors = it.fieldErrors - "nombre") }
    fun onTipoChange(v: String) = _uiState.update { it.copy(tipo = v, fieldErrors = it.fieldErrors - "tipo") }
    fun onNivelChange(v: Int) = _uiState.update { it.copy(nivel = v.coerceIn(1, 100), fieldErrors = it.fieldErrors - "nivel") }

    fun save() {
        val s = _uiState.value
        if (s.isLoading || s.isLoadingOriginal) return
        val errors = buildMap {
            if (s.nombre.isBlank()) put("nombre", "El nombre es obligatorio")
            if (s.tipo.isBlank()) put("tipo", "El tipo es obligatorio")
            if (s.nivel !in 1..100) put("nivel", "El nivel debe estar entre 1 y 100")
        }
        if (errors.isNotEmpty()) {
            _uiState.update { it.copy(fieldErrors = errors) }
            return
        }
        val nombre = s.nombre.trim()
        val tipo = s.tipo.trim().lowercase()
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null, fieldErrors = emptyMap()) }
            val result = if (pokemonId == null) {
                repository.create(StorePokemonRequest(nombre, tipo, s.nivel))
            } else {
                repository.update(
                    pokemonId,
                    UpdatePokemonRequest(
                        nombre = nombre.takeIf { it != s.original?.nombre },
                        tipo = tipo.takeIf { it != s.original?.tipo },
                        nivel = s.nivel.takeIf { it != s.original?.nivel },
                    ),
                )
            }
            when (result) {
                is ApiResult.Success -> {
                    val msg = if (pokemonId == null) {
                        "¡Capturaste a ${result.data.nombre}!" +
                                if (result.data.tipo != tipo) " Tipo actualizado desde PokéAPI" else ""
                    } else null
                    _uiState.update {
                        it.copy(isLoading = false, savedPokemonId = result.data.id, savedMessage = msg)
                    }
                }
                is ApiResult.Error -> {
                    result.closeSessionIf401(tokenManager)
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            forbidden = result.code == 403,
                            fieldErrors = result.fieldErrors.mapValues { e -> e.value.firstOrNull().orEmpty() },
                            errorMessage = when {
                                result.code == 403 -> "No puedes editar un Pokémon de otro entrenador"
                                result.fieldErrors.isEmpty() -> result.message
                                else -> null
                            },
                        )
                    }
                }
            }
        }
    }

    companion object {
        fun factory(pokemonId: Int?) = viewModelFactory {
            initializer { PokemonFormViewModel(pokemonId, container.pokemonRepository, container.tokenManager) }
        }
    }
}

@Composable
fun PokemonFormScreen(
    pokemonId: Int?,
    onBack: () -> Unit,
    onSaved: (Int) -> Unit,
    viewModel: PokemonFormViewModel = viewModel(factory = PokemonFormViewModel.factory(pokemonId)),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    LaunchedEffect(state.savedPokemonId) {
        state.savedPokemonId?.let { id ->
            state.savedMessage?.let { msg ->
                scope.launch { snackbarHostState.showSnackbar(msg) }
                delay(900)
            }
            onSaved(id)
        }
    }
    LaunchedEffect(state.forbidden) {
        if (state.forbidden) {
            state.errorMessage?.let { scope.launch { snackbarHostState.showSnackbar(it) } }
            delay(1200)
            onBack()
        }
    }

    PokemonFormContent(
        isEdit = pokemonId != null,
        state = state,
        snackbarHostState = snackbarHostState,
        onNombreChange = viewModel::onNombreChange,
        onTipoChange = viewModel::onTipoChange,
        onNivelChange = viewModel::onNivelChange,
        onSave = viewModel::save,
        onClose = onBack,
        onRetryLoad = viewModel::loadOriginal,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PokemonFormContent(
    isEdit: Boolean,
    state: PokemonFormUiState,
    snackbarHostState: SnackbarHostState,
    onNombreChange: (String) -> Unit,
    onTipoChange: (String) -> Unit,
    onNivelChange: (Int) -> Unit,
    onSave: () -> Unit,
    onClose: () -> Unit,
    onRetryLoad: () -> Unit,
) {
    var showDiscard by rememberSaveable { mutableStateOf(false) }
    BackHandler(enabled = state.hasChanges) { showDiscard = true }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (isEdit) "Editar Pokémon" else "Capturar Pokémon") },
                navigationIcon = {
                    IconButton(onClick = { if (state.hasChanges) showDiscard = true else onClose() }) {
                        Icon(Icons.Default.Close, "Cerrar")
                    }
                },
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { padding ->
        when {
            state.isLoadingOriginal -> LoadingView(Modifier.padding(padding))
            state.loadError != null -> ErrorView(state.loadError, onRetryLoad, Modifier.padding(padding))
            else -> Column(
                Modifier.padding(padding).fillMaxSize()
                    .verticalScroll(rememberScrollState()).imePadding().padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer)) {
                    Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        PokemonSprite(state.original?.spriteUrl, Modifier.size(64.dp))
                        Spacer(Modifier.width(12.dp))
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                state.nombre.ifBlank { "Nombre del Pokémon" },
                                style = MaterialTheme.typography.titleMedium,
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                LevelBadge("Nv. ${state.nivel}")
                                state.tipo.split(",").map { it.trim() }.filter { it.isNotEmpty() }
                                    .forEach { TypeChip(it) }
                            }
                        }
                    }
                }

                OutlinedTextField(
                    value = state.nombre, onValueChange = onNombreChange,
                    modifier = Modifier.fillMaxWidth(), label = { Text("Nombre") }, singleLine = true,
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words, imeAction = ImeAction.Next),
                    trailingIcon = {
                        if (state.nombre.isNotEmpty()) {
                            IconButton(onClick = { onNombreChange("") }) { Icon(Icons.Default.Clear, "Limpiar") }
                        }
                    },
                    isError = state.fieldErrors["nombre"] != null,
                    supportingText = fieldSupport(
                        state.fieldErrors["nombre"] ?: if (isEdit && state.nombreChanged) "Modificado" else null,
                    ),
                )

                if (!isEdit) {
                    Surface(
                        shape = MaterialTheme.shapes.medium,
                        color = MaterialTheme.colorScheme.secondaryContainer,
                        contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                    ) {
                        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Info, null)
                            Spacer(Modifier.width(12.dp))
                            Text(
                                "Si el Pokémon existe, el tipo y la imagen se completan automáticamente desde PokéAPI.",
                                style = MaterialTheme.typography.bodySmall,
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = state.tipo, onValueChange = onTipoChange,
                    modifier = Modifier.fillMaxWidth(), label = { Text("Tipo (ej. grass,poison)") }, singleLine = true,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                    isError = state.fieldErrors["tipo"] != null,
                    supportingText = fieldSupport(
                        state.fieldErrors["tipo"] ?: if (isEdit && state.tipoChanged) "Modificado" else null,
                    ),
                )
                Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("fire", "water", "grass", "electric", "psychic", "dragon").forEach { t ->
                        SuggestionChip(onClick = { onTipoChange(t) }, label = { Text(t) })
                    }
                }

                // david aqui es lo del nivel
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer)) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            Text("Nivel", style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                            LevelBadge(
                                if (isEdit && state.nivelChanged) "${state.original?.nivel} → ${state.nivel}"
                                else "Nv. ${state.nivel}",
                            )
                        }
                        Slider(
                            value = state.nivel.toFloat(),
                            onValueChange = { onNivelChange(it.roundToInt()) },
                            valueRange = 1f..100f,
                            steps = 98,
                        )
                        state.fieldErrors["nivel"]?.let {
                            Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                        }
                        if (isEdit) {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                listOf(-1 to "−1", 1 to "+1", 5 to "+5").forEach { (delta, label) ->
                                    OutlinedButton(onClick = { onNivelChange(state.nivel + delta) }, modifier = Modifier.weight(1f)) {
                                        Text(label)
                                    }
                                }
                            }
                        }
                    }
                }

                state.errorMessage?.let {
                    Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }

                Button(
                    onClick = onSave,
                    enabled = !state.isLoading && (!isEdit || state.hasChanges),
                    modifier = Modifier.fillMaxWidth().height(56.dp),
                ) {
                    if (state.isLoading) {
                        CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp, color = MaterialTheme.colorScheme.onPrimary)
                    } else {
                        Text(if (isEdit) "Guardar cambios" else "Capturar")
                    }
                }
                if (isEdit && state.hasChanges) {
                    Text(
                        if (state.changesCount == 1) "1 cambio sin guardar" else "${state.changesCount} cambios sin guardar",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.align(Alignment.CenterHorizontally),
                    )
                }
            }
        }
    }

    if (showDiscard) {
        ConfirmDialog(
            title = "¿Descartar cambios?",
            text = "Los cambios que no hayas guardado se perderán.",
            confirmLabel = "Descartar",
            onConfirm = { showDiscard = false; onClose() },
            onDismiss = { showDiscard = false },
        )
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun PokemonCreatePreview() {
    PokeTrainerTheme {
        PokemonFormContent(
            false, PokemonFormUiState(nombre = "Pikachu", tipo = "electric", nivel = 5),
            remember { SnackbarHostState() }, {}, {}, {}, {}, {}, {},
        )
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun PokemonEditPreview() {
    val p = PreviewData.pikachu
    PokeTrainerTheme {
        PokemonFormContent(
            true, PokemonFormUiState(nombre = p.nombre, tipo = p.tipo, nivel = 21, original = p),
            remember { SnackbarHostState() }, {}, {}, {}, {}, {}, {},
        )
    }
}
