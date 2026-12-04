package com.example.poktrainer.data.remote.dto

data class LoginResponse(
    val token: String? = null
)

data class PokemonResponse(
    val id: Int = 0,
    val name: String = ""
)

data class TrainerResponse(
    val id: Int = 0,
    val name: String = ""
)