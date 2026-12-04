package com.example.poktrainer.ui.screens.splash.Pokemon
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.poktrainer.PokeTrainerApp
import com.example.poktrainer.data.ApiResult.Error
import com.example.poktrainer.data.ApiResult.Success
import com.example.poktrainer.data.local.TokenManager
import com.example.poktrainer.data.remote.PokemonDto
import com.example.poktrainer.data.repository.PokemonRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class PokemonDetailUiState(
    val pokemon: PokemonDto? = null,
    val isOwner: Boolean = false,
    val isLoading: Boolean = true,
    val errorMessage: String? = null,
    val showDeleteDialog: Boolean = false,
    val isDeleted: Boolean = false,
    val snackbarMessage: String? = null,
)

class PokemonDetailViewModel(
    private val pokemonId: Int,
    private val repo: PokemonRepository,
    private val tokenManager: TokenManager,
) : ViewModel() {

    private val _uiState = MutableStateFlow(PokemonDetailUiState())
    val uiState: StateFlow<PokemonDetailUiState> = _uiState.asStateFlow()

    init {
        load()
        viewModelScope.launch {
            repo.changes.collect { load() }
        }
    }

    fun load() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val currentUserId = tokenManager.trainerId.first()
            when (val res = repo.getPokemon(pokemonId)) {
                is Success -> _uiState.update {
                    it.copy(
                        pokemon = res.data,
                        isOwner = currentUserId != null && res.data.userId == currentUserId,
                        isLoading = false,
                    )
                }
                is Error -> _uiState.update {
                    it.copy(isLoading = false, errorMessage = res.message)
                }
            }
        }
    }

    fun openDeleteDialog() = _uiState.update { it.copy(showDeleteDialog = true) }
    fun closeDeleteDialog() = _uiState.update { it.copy(showDeleteDialog = false) }
    fun clearSnackbar() = _uiState.update { it.copy(snackbarMessage = null) }

    fun confirmDelete() {
        _uiState.update { it.copy(showDeleteDialog = false) }
        viewModelScope.launch {
            when (val res = repo.delete(pokemonId)) {
                is Success -> _uiState.update { it.copy(isDeleted = true) }
                is Error -> _uiState.update { it.copy(snackbarMessage = res.message) }
            }
        }
    }

    companion object {
        fun factory(pokemonId: Int) = viewModelFactory {
            initializer {
                val app = this[AndroidViewModelFactory.APPLICATION_KEY] as PokeTrainerApp
                PokemonDetailViewModel(pokemonId, app.container.pokemonRepository, app.container.tokenManager)
            }
        }
    }
}
