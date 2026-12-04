package com.example.poktrainer.data.repository

import com.example.poktrainer.data.ApiResult
import com.example.poktrainer.data.local.TokenManager
import com.example.poktrainer.data.remote.PokeApiService
import com.example.poktrainer.data.remote.dto.LoginRequest
import com.example.poktrainer.data.remote.dto.LoginResponse
import com.example.poktrainer.data.remote.dto.RegisterRequest
import com.example.poktrainer.data.safeApiCall

class AuthRepository(
    private val api: PokeApiService,
    private val tokenManager: TokenManager,
) {
    suspend fun hasSession(): Boolean {
        return !tokenManager.getToken().isNullOrBlank()
    }

    suspend fun login(email: String, password: String): ApiResult<LoginResponse> {
        val result = safeApiCall {
            api.login(LoginRequest(email = email, password = password))
        }
        return persistTokenIfPresent(result)
    }

    suspend fun register(request: RegisterRequest): ApiResult<LoginResponse> {
        val result = safeApiCall {
            api.register(request)
        }
        return persistTokenIfPresent(result)
    }

    suspend fun logout() {
        tokenManager.clearToken()
    }

    private suspend fun persistTokenIfPresent(
        result: ApiResult<LoginResponse>,
    ): ApiResult<LoginResponse> {
        if (result is ApiResult.Success) {
            result.data.token?.takeIf { it.isNotBlank() }?.let { token ->
                tokenManager.saveToken(token)
            }
        }
        return result
    }
}