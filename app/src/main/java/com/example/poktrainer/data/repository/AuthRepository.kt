package com.example.poktrainer.data.repository

import com.example.poktrainer.data.ApiResult
import com.example.poktrainer.data.local.TokenManager
import com.example.poktrainer.data.remote.PokeApiService
import com.example.poktrainer.data.remote.dto.LoginRequest
import com.example.poktrainer.data.remote.dto.RegisterRequest
import com.example.poktrainer.data.remote.dto.TrainerDto
import com.example.poktrainer.data.safeApiCall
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