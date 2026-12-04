package com.example.poketrainer.data.remote.dto

import com.google.gson.annotations.SerializedName

data class TrainerDto(
    val id: Int,
    val name: String,
    val email: String,
    val region: String,
    @SerializedName("pokemon_count") val pokemonCount: Int? = null,
    val pokemon: List<PokemonDto>? = null
)

data class PokemonDto(
    val id: Int,
    @SerializedName("user_id") val userId: Int,
    val nombre: String,
    val tipo: String,
    val nivel: Int,
    @SerializedName("sprite_url") val spriteUrl: String? = null,
    val trainer: TrainerDto? = null
) {
    val tipos: List<String> get() = tipo.split(",").map { it.trim() }.filter { it.isNotBlank() }
}

data class AuthResponse(
    val trainer: TrainerDto,
    @SerializedName("access_token") val accessToken: String,
    @SerializedName("token_type") val tokenType: String
)
data class DataResponse<T>(val data: T)
data class PageResponse<T>(val data: List<T>, val meta: PageMeta? = null)
data class PageMeta(
    @SerializedName("current_page") val currentPage: Int = 1,
    @SerializedName("last_page") val lastPage: Int = 1,
    val total: Int = 0
)
data class MessageResponse(val message: String = "")
data class ApiErrorResponse(val message: String = "", val errors: Map<String, List<String>>? = null)

data class LoginRequest(val email: String, val password: String, @SerializedName("device_name") val deviceName: String = "android")
data class RegisterRequest(
    val name: String, val email: String, val password: String,
    @SerializedName("password_confirmation") val passwordConfirmation: String,
    val region: String = "Kanto",
    @SerializedName("device_name") val deviceName: String = "android"
)
data class UpdateTrainerRequest(val name: String? = null, val email: String? = null, val region: String? = null)
data class StorePokemonRequest(val nombre: String, val tipo: String, val nivel: Int = 1)
data class UpdatePokemonRequest(val nombre: String? = null, val tipo: String? = null, val nivel: Int? = null)
