package com.example.poketrainer.data

import com.example.poketrainer.data.remote.dto.ApiErrorResponse
import com.google.gson.Gson
import retrofit2.HttpException
import java.io.IOException

sealed interface ApiResult<out T> {
    data class Success<T>(val data: T) : ApiResult<T>
    data class Error(val code: Int?, val message: String, val fieldErrors: Map<String, List<String>> = emptyMap()) : ApiResult<Nothing>
}

suspend fun <T> safeApiCall(call: suspend () -> T): ApiResult<T> = try {
    ApiResult.Success(call())
} catch (e: HttpException) {
    val body = runCatching { e.response()?.errorBody()?.string() }.getOrNull()
    val parsed = runCatching { Gson().fromJson(body, ApiErrorResponse::class.java) }.getOrNull()
    val message = when (e.code()) {
        401 -> parsed?.message?.ifBlank { null } ?: "Credenciales incorrectas o sesión expirada"
        403 -> "No tienes permiso para esta acción"
        404 -> "Recurso no encontrado"
        422 -> parsed?.message?.ifBlank { null } ?: "Revisa los datos del formulario"
        429 -> "Demasiados intentos. Espera un momento"
        else -> "Error del servidor (${e.code()})"
    }
    ApiResult.Error(e.code(), message, parsed?.errors.orEmpty())
} catch (e: IOException) {
    ApiResult.Error(null, "Sin conexión. Revisa tu internet e inténtalo de nuevo")
} catch (e: Exception) {
    ApiResult.Error(null, e.message ?: "Ocurrió un error inesperado")
}
