package com.example.poktrainer.ui.screens.pokemon

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.poktrainer.PokeTrainerApp
import com.example.poktrainer.data.ApiResult
import com.example.poktrainer.data.remote.PokemonDto
import com.example.poktrainer.data.repository.PokemonRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class PokemonListUiState(
    val items: List<PokemonDto> = emptyList(),
    val currentPage: Int = 1,
    val lastPage: Int = 1,
    val isLoading: Boolean = true,
    val isRefreshing: Boolean = false,
    val isLoadingMore: Boolean = false,
    val errorMessage: String? = null,
    val snackbarMessage: String? = null,
    val pendingDelete: PokemonDto? = null,
)

class PokemonListViewModel(private val repo: PokemonRepository) : ViewModel() {
    private val _uiState = MutableStateFlow(PokemonListUiState())
    val uiState: StateFlow<PokemonListUiState> = _uiState.asStateFlow()

    init {
        load(refresh = false)
        viewModelScope.launch {
            repo.changes.collect { load(refresh = true) }
        }
    }

    fun load(refresh: Boolean = true) {
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isLoading = !refresh && it.items.isEmpty(),
                    isRefreshing = refresh,
                    errorMessage = null,
                )
            }
            when (val res = repo.getMyPokemon(page = 1)) {
                is ApiResult.Success -> _uiState.update {
                    it.copy(
                        items = res.data.data,
                        currentPage = res.data.meta.currentPage,
                        lastPage = res.data.meta.lastPage,
                        isLoading = false,
                        isRefreshing = false,
                    )
                }
                is ApiResult.Error -> _uiState.update {
                    it.copy(
                        isLoading = false,
                        isRefreshing = false,
                        errorMessage = if (it.items.isEmpty()) res.message else null,
                        snackbarMessage = if (it.items.isNotEmpty()) res.message else null,
                    )
                }
            }
        }
    }

    fun loadMore() {
        val s = _uiState.value
        if (s.isLoadingMore || s.currentPage >= s.lastPage) return
        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingMore = true) }
            when (val res = repo.getMyPokemon(page = s.currentPage + 1)) {
                is ApiResult.Success -> _uiState.update {
                    it.copy(
                        items = it.items + res.data.data,
                        currentPage = res.data.meta.currentPage,
                        lastPage = res.data.meta.lastPage,
                        isLoadingMore = false,
                    )
                }
                is ApiResult.Error -> _uiState.update {
                    it.copy(isLoadingMore = false, snackbarMessage = res.message)
                }
            }
        }
    }

    fun requestDelete(pokemon: PokemonDto) = _uiState.update { it.copy(pendingDelete = pokemon) }
    fun cancelDelete() = _uiState.update { it.copy(pendingDelete = null) }
    fun clearSnackbar() = _uiState.update { it.copy(snackbarMessage = null) }

    fun confirmDelete() {
        val target = _uiState.value.pendingDelete ?: return
        _uiState.update { it.copy(pendingDelete = null) }
        viewModelScope.launch {
            when (val res = repo.delete(target.id)) {
                is ApiResult.Success -> _uiState.update {
                    it.copy(
                        items = it.items.filterNot { p -> p.id == target.id },
                        snackbarMessage = "${target.nombre} ha sido liberado",
                    )
                }
                is ApiResult.Error -> _uiState.update { it.copy(snackbarMessage = res.message) }
            }
        }
    }

    companion object {
        val Factory = viewModelFactory {
            initializer {
                val app = this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as PokeTrainerApp
                PokemonListViewModel(app.container.pokemonRepository)
            }
        }
    }
}
