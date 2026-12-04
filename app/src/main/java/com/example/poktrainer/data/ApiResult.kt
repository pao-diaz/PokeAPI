package com.example.poktrainer.data

import com.google.gson.Gson
import retrofit2.HttpException
import java.io.IOException

sealed class ApiResult<out T> {
    data class Success<out T>(val data: T) : ApiResult<T>()
    data class Error(
        val message: String,
        val code: Int? = null,
        val fieldErrors: Map<String, List<String>> = emptyMap(),
    ) : ApiResult<Nothing>()
}

private data class SimpleApiError(
    val message: String? = null,
)

suspend fun <T> safeApiCall(call: suspend () -> T): ApiResult<T> {
    return try {
        ApiResult.Success(call())
    } catch (e: HttpException) {
        val rawBody = e.response()?.errorBody()?.string()
        val parsedMessage = runCatching {
            Gson().fromJson(rawBody, SimpleApiError::class.java)?.message
        }.getOrNull()

        val finalMessage = when {
            !parsedMessage.isNullOrBlank() -> parsedMessage
            e.code() == 401 -> "Sesión no autorizada o credenciales inválidas."
            e.code() == 404 -> "Recurso no encontrado."
            else -> "Error del servidor (${e.code()})."
        }

        ApiResult.Error(message = finalMessage, code = e.code())
    } catch (_: IOException) {
        ApiResult.Error(message = "Sin conexión a internet.")
    } catch (e: Exception) {
        ApiResult.Error(message = e.message ?: "Ocurrió un error inesperado.")
    }
}