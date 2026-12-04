package com.example.poktrainer.ui.screens.auth

data class LoginUiState(
    val email: String= "",
    val password: String = "",
    val isLoading: Boolean = false,
    val errorMessage: String?
)