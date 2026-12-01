package com.example.poktrainer.data.repository

import com.example.poketrainer.data.ApiResult
import com.example.poketrainer.data.local.TokenManager
import com.example.poketrainer.data.remote.PokeApiService
import com.example.poketrainer.data.remote.dto.RegisterRequest
import com.example.poketrainer.data.remote.dto.LoginRequest
import com.example.poketrainer.data.remote.dto.TrainerDto
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class AuthRepository(
    private val api: PokeApiService,
    private val tokenManager: TokenManager
) {
    val isLoggedIn: Flow<Boolean> =
        tokenManager.token.map { it != null }

    suspend fun login(
        email: String,
        password: String
    ): ApiResult<TrainerDto> {

        val result = safeApiCall {
            api.login(LoginRequest(email, password))
        }

        return when (result) {
            is ApiResult.Success -> {
                tokenManager.save(
                    result.data.accessToken,
                    result.data.trainer.id
                )
                ApiResult.Success(result.data.trainer)
            }

            is ApiResult.Error -> result
        }
    }

    suspend fun register(
        request: RegisterRequest
    ): ApiResult<TrainerDto> {

        val result = safeApiCall {
            api.register(request)
        }

        return when (result) {
            is ApiResult.Success -> {
                tokenManager.save(
                    result.data.accessToken,
                    result.data.trainer.id
                )
                ApiResult.Success(result.data.trainer)
            }

            is ApiResult.Error -> result
        }
    }

    suspend fun logout() {
        safeApiCall {
            api.logout()
        }
        tokenManager.clear()
    }
}
