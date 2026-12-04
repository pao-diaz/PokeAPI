package com.example.poketrainer.ui.screens

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.poketrainer.data.ApiResult
import com.example.poketrainer.data.remote.dto.*
import com.example.poketrainer.data.repository.*
import com.example.poketrainer.ui.UiState
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class AuthViewModel(private val repo: AuthRepository) : ViewModel() {
    private val _message = MutableStateFlow<String?>(null)
    val message = _message.asStateFlow()
    private val _loading = MutableStateFlow(false)
    val loading = _loading.asStateFlow()
    fun login(email: String, password: String, done: () -> Unit) = viewModelScope.launch {
        _loading.value = true
        when (val r = repo.login(email.trim(), password)) {
            is ApiResult.Success -> done()
            is ApiResult.Error -> _message.value = r.message
        }
        _loading.value = false
    }
    fun register(name: String, email: String, password: String, confirmation: String, region: String, done: () -> Unit) = viewModelScope.launch {
        if (password != confirmation) { _message.value = "Las contraseñas no coinciden"; return@launch }
        _loading.value = true
        when (val r = repo.register(RegisterRequest(name.trim(), email.trim(), password, confirmation, region))) {
            is ApiResult.Success -> done()
            is ApiResult.Error -> _message.value = r.message
        }
        _loading.value = false
    }
    fun clearMessage() { _message.value = null }
}

class PokemonListViewModel(private val repo: PokemonRepository) : ViewModel() {
    private val _state = MutableStateFlow<UiState<List<PokemonDto>>>(UiState.Loading)
    val state = _state.asStateFlow()
    init {
        load()
        viewModelScope.launch {
            repo.changes.collect { change ->
                when (change) {
                    PokemonChange.Saved -> load()
                    is PokemonChange.Released -> _state.update { s ->
                        if (s is UiState.Success) UiState.Success(s.data.filterNot { it.id == change.id }) else s
                    }
                }
            }
        }
    }
    fun load() = viewModelScope.launch {
        _state.value = UiState.Loading
        _state.value = when (val r = repo.list()) {
            is ApiResult.Success -> UiState.Success(r.data.data)
            is ApiResult.Error -> UiState.Error(r.message, r.code)
        }
    }
}
class TrainersViewModel(private val repo: TrainerRepository) : ViewModel() {
    private val _state = MutableStateFlow<UiState<List<TrainerDto>>>(UiState.Loading)
    val state = _state.asStateFlow()
    init { load() }
    fun load() = viewModelScope.launch {
        _state.value = UiState.Loading
        _state.value = when (val r = repo.list()) {
            is ApiResult.Success -> UiState.Success(r.data.data)
            is ApiResult.Error -> UiState.Error(r.message, r.code)
        }
    }
}
class PokemonDetailViewModel(private val id: Int, private val repo: PokemonRepository) : ViewModel() {
    private val _state = MutableStateFlow<UiState<PokemonDto>>(UiState.Loading)
    val state = _state.asStateFlow()
    init { load() }
    fun load() = viewModelScope.launch {
        _state.value = UiState.Loading
        _state.value = when (val r = repo.get(id)) {
            is ApiResult.Success -> UiState.Success(r.data)
            is ApiResult.Error -> UiState.Error(r.message, r.code)
        }
    }
    fun release(done: () -> Unit) = viewModelScope.launch {
        if (repo.delete(id) is ApiResult.Success) done()
    }
}
class PokemonFormViewModel(private val repo: PokemonRepository, private val id: Int?) : ViewModel() {
    private val _message = MutableStateFlow<String?>(null)
    val message = _message.asStateFlow()
    private val _loading = MutableStateFlow(false)
    val loading = _loading.asStateFlow()
    fun save(name: String, type: String, level: Int, done: (Int) -> Unit) = viewModelScope.launch {
        if (name.isBlank() || type.isBlank()) { _message.value = "Nombre y tipo son obligatorios"; return@launch }
        _loading.value = true
        val result = if (id == null) repo.create(StorePokemonRequest(name.trim(), type.trim().lowercase(), level))
        else repo.update(id, UpdatePokemonRequest(name.trim(), type.trim().lowercase(), level))
        when (result) {
            is ApiResult.Success -> done(result.data.id)
            is ApiResult.Error -> _message.value = result.message
        }
        _loading.value = false
    }
}
