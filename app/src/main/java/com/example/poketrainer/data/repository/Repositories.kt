package com.example.poketrainer.data.repository

import com.example.poketrainer.data.*
import com.example.poketrainer.data.local.TokenManager
import com.example.poketrainer.data.remote.PokeApiService
import com.example.poketrainer.data.remote.dto.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class AuthRepository(private val api: PokeApiService, private val tokens: TokenManager) {
    val isLoggedIn: Flow<Boolean> = tokens.token.map { !it.isNullOrBlank() }
    val trainerId: Flow<Int?> = tokens.trainerId
    suspend fun login(email: String, password: String): ApiResult<TrainerDto> = withContext(Dispatchers.IO) {
        when (val r = safeApiCall { api.login(LoginRequest(email, password)) }) {
            is ApiResult.Success -> { tokens.save(r.data.accessToken, r.data.trainer.id); ApiResult.Success(r.data.trainer) }
            is ApiResult.Error -> r
        }
    }
    suspend fun register(body: RegisterRequest): ApiResult<TrainerDto> = withContext(Dispatchers.IO) {
        when (val r = safeApiCall { api.register(body) }) {
            is ApiResult.Success -> { tokens.save(r.data.accessToken, r.data.trainer.id); ApiResult.Success(r.data.trainer) }
            is ApiResult.Error -> r
        }
    }
    suspend fun logout() { withContext(Dispatchers.IO) { safeApiCall { api.logout() }; tokens.clear() } }
    suspend fun deleteAccount(id: Int): ApiResult<MessageResponse> = withContext(Dispatchers.IO) {
        val r = safeApiCall { api.deleteTrainer(id) }
        if (r is ApiResult.Success) tokens.clear()
        r
    }
}

sealed interface PokemonChange {
    data object Saved : PokemonChange
    data class Released(val id: Int) : PokemonChange
}
class PokemonRepository(private val api: PokeApiService) {
    private val _changes = MutableSharedFlow<PokemonChange>(extraBufferCapacity = 8)
    val changes = _changes.asSharedFlow()
    suspend fun list(page: Int = 1) = withContext(Dispatchers.IO) { safeApiCall { api.getMyPokemon(page) } }
    suspend fun get(id: Int) = withContext(Dispatchers.IO) { safeApiCall { api.getPokemon(id).data } }
    suspend fun create(body: StorePokemonRequest) = withContext(Dispatchers.IO) {
        safeApiCall { api.createPokemon(body).data }.also { if (it is ApiResult.Success) _changes.emit(PokemonChange.Saved) }
    }
    suspend fun update(id: Int, body: UpdatePokemonRequest) = withContext(Dispatchers.IO) {
        safeApiCall { api.updatePokemon(id, body).data }.also { if (it is ApiResult.Success) _changes.emit(PokemonChange.Saved) }
    }
    suspend fun delete(id: Int) = withContext(Dispatchers.IO) {
        safeApiCall { api.deletePokemon(id) }.also { if (it is ApiResult.Success) _changes.emit(PokemonChange.Released(id)) }
    }
}
class TrainerRepository(private val api: PokeApiService) {
    suspend fun list(page: Int = 1) = withContext(Dispatchers.IO) { safeApiCall { api.getTrainers(page) } }
    suspend fun get(id: Int) = withContext(Dispatchers.IO) { safeApiCall { api.getTrainer(id).data } }
    suspend fun update(id: Int, body: UpdateTrainerRequest) = withContext(Dispatchers.IO) { safeApiCall { api.updateTrainer(id, body).data } }
}
