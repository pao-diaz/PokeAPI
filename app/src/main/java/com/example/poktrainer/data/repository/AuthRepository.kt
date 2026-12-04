package com.example.poktrainer.data.repository

import com.example.poketrainer.data.remote.dto.PokeApiService
import com.example.poktrainer.data.ApiResult
import com.example.poktrainer.data.local.TokenManager
import com.example.poktrainer.data.remote.LoginRequest
import com.example.poktrainer.data.remote.RegisterRequest
import com.example.poktrainer.data.remote.TrainerDto
import com.example.poktrainer.data.safeApiCall
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class AuthRepository(
    private val api: PokeApiService,
    private val tokenManager: TokenManager,
) {
    val isLoggedIn: Flow<Boolean> = tokenManager.token.map { it != null }

    suspend fun login(email: String, password: String): ApiResult<TrainerDto> {
        val result = safeApiCall { api.login(LoginRequest(email, password)) }
        if (result is ApiResult.Success) {
            tokenManager.save(result.data.accessToken, result.data.trainer.id)
        }
        return when (result) {
            is ApiResult.Success -> ApiResult.Success(result.data.trainer)
            is ApiResult.Error -> result
        }
    }

    suspend fun register(request: RegisterRequest): ApiResult<TrainerDto> {
        val result = safeApiCall { api.register(request) }
        if (result is ApiResult.Success) {
            tokenManager.save(result.data.accessToken, result.data.trainer.id)
        }
        return when (result) {
            is ApiResult.Success -> ApiResult.Success(result.data.trainer)
            is ApiResult.Error -> result
        }
    }

    suspend fun logout() {
        safeApiCall { api.logout() }
        tokenManager.clear()
    }
}
