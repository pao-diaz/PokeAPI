package com.example.poktrainer.ui.screens.splash.Pokemon
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.poktrainer.PokeTrainerApp
import com.example.poktrainer.data.ApiResult
import com.example.poktrainer.data.remote.StorePokemonRequest
import com.example.poktrainer.data.remote.UpdatePokemonRequest
import com.example.poktrainer.data.repository.PokemonRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class PokemonFormUiState(
    val isEdit: Boolean = false,
    val nombre: String = "",
    val tipo: String = "",
    val nivel: Int = 1,
    val spriteUrl: String? = null,
    val isLoadingInitial: Boolean = false,
    val isSaving: Boolean = false,
    val errorMessage: String? = null,
    val fieldErrors: Map<String, String> = emptyMap(),
    val savedPokemonId: Int? = null,
)

class PokemonFormViewModel(
    private val pokemonId: Int?,
    private val repo: PokemonRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        PokemonFormUiState(isEdit = pokemonId != null, isLoadingInitial = pokemonId != null)
    )
    val uiState: StateFlow<PokemonFormUiState> = _uiState.asStateFlow()

    init {
        if (pokemonId != null) {
            viewModelScope.launch {
                when (val res = repo.getPokemon(pokemonId)) {
                    is ApiResult.Success -> _uiState.update {
                        it.copy(
                            isLoadingInitial = false,
                            nombre = res.data.nombre,
                            tipo = res.data.tipo,
                            nivel = res.data.nivel,
                            spriteUrl = res.data.spriteUrl,
                        )
                    }
                    is ApiResult.Error -> _uiState.update {
                        it.copy(isLoadingInitial = false, errorMessage = res.message)
                    }
                }
            }
        }
    }

    fun onNombreChange(v: String) =
        _uiState.update { it.copy(nombre = v, errorMessage = null, fieldErrors = it.fieldErrors - "nombre") }

    fun onTipoChange(v: String) =
        _uiState.update { it.copy(tipo = v, errorMessage = null, fieldErrors = it.fieldErrors - "tipo") }

    fun onNivelChange(v: Int) =
        _uiState.update { it.copy(nivel = v.coerceIn(1, 100), errorMessage = null, fieldErrors = it.fieldErrors - "nivel") }

    fun toggleTypePreset(typeKey: String) {
        val current = _uiState.value.tipo.split(",").map { it.trim().lowercase() }.filter { it.isNotEmpty() }.toMutableList()
        if (current.contains(typeKey)) current.remove(typeKey) else current.add(typeKey)
        onTipoChange(current.joinToString(","))
    }

    fun save() {
        val s = _uiState.value
        if (s.isSaving) return

        val errors = mutableMapOf<String, String>()
        if (s.nombre.isBlank() || s.nombre.length > 100) errors["nombre"] = "Nombre obligatorio (máx. 100 caracteres)"
        if (s.tipo.isBlank() || s.tipo.length > 50) errors["tipo"] = "Tipo obligatorio (máx. 50 caracteres)"
        if (s.nivel !in 1..100) errors["nivel"] = "Nivel entre 1 y 100"
        if (errors.isNotEmpty()) {
            _uiState.update { it.copy(fieldErrors = errors) }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true, errorMessage = null, fieldErrors = emptyMap()) }
            val res = if (pokemonId == null) {
                repo.create(StorePokemonRequest(s.nombre.trim(), s.tipo.trim(), s.nivel))
            } else {
                repo.update(pokemonId,
                    UpdatePokemonRequest(s.nombre.trim(), s.tipo.trim(), s.nivel)
                )
            }
            when (res) {
                is ApiResult.Success -> _uiState.update { it.copy(isSaving = false, savedPokemonId = res.data.id) }
                is ApiResult.Error -> _uiState.update {
                    it.copy(
                        isSaving = false,
                        errorMessage = if (res.fieldErrors.isEmpty()) res.message else null,
                        fieldErrors = res.fieldErrors.mapValues { e -> e.value.firstOrNull().orEmpty() },
                    )
                }
            }
        }
    }

    companion object {
        fun factory(pokemonId: Int?) = viewModelFactory {
            initializer {
                val app = this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as PokeTrainerApp
                PokemonFormViewModel(pokemonId, app.container.pokemonRepository)
            }
        }
    }
}
