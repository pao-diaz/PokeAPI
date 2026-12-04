package com.example.poktrainer.data.repository

import com.example.poktrainer.data.ApiResult
import com.example.poktrainer.data.remote.PokeApiService
import com.example.poktrainer.data.remote.dto.MessageResponse
import com.example.poktrainer.data.remote.dto.PokemonResponse
import com.example.poktrainer.data.remote.dto.StorePokemonRequest
import com.example.poktrainer.data.remote.dto.UpdatePokemonRequest
import com.example.poktrainer.data.safeApiCall
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow

sealed interface PokemonChange {
    data object Saved : PokemonChange
    data class Released(val id: Int) : PokemonChange
}

class PokemonRepository(
    private val api: PokeApiService,
) {
    private val _changes = MutableSharedFlow<PokemonChange>(extraBufferCapacity = 1)
    val changes: SharedFlow<PokemonChange> = _changes.asSharedFlow()

    suspend fun getMyPokemon(page: Int = 1) = safeApiCall {
        api.getMyPokemon(page)
    }

    suspend fun getPokemon(id: Int): ApiResult<PokemonResponse> = safeApiCall {
        api.getPokemon(id)
    }

    suspend fun create(body: StorePokemonRequest): ApiResult<PokemonResponse> {
        val result = safeApiCall {
            api.createPokemon(body)
        }
        if (result is ApiResult.Success) {
            _changes.tryEmit(PokemonChange.Saved)
        }
        return result
    }

    suspend fun update(
        id: Int,
        body: UpdatePokemonRequest,
    ): ApiResult<PokemonResponse> {
        val result = safeApiCall {
            api.updatePokemon(id, body)
        }
        if (result is ApiResult.Success) {
            _changes.tryEmit(PokemonChange.Saved)
        }
        return result
    }

    suspend fun delete(id: Int): ApiResult<MessageResponse> {
        val result = safeApiCall {
            api.deletePokemon(id)
        }
        if (result is ApiResult.Success) {
            _changes.tryEmit(PokemonChange.Released(id))
        }
        return result
    }
}