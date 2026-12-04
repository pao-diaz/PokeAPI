package com.example.poktrainer.data.remote.dto

data class LoginRequest(
    val email: String = "",
    val password: String = ""
)

data class RegisterRequest(
    val name: String = "",
    val email: String = "",
    val password: String = ""
)