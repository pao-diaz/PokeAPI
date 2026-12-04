package com.example.poktrainer.ui.screens.splash.Auth

import android.util.Patterns
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.poktrainer.PokeTrainerApp
import com.example.poktrainer.data.ApiResult
import com.example.poktrainer.data.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class LoginUiState(
    val email: String = "",
    val password: String = "",
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val fieldErrors: Map<String, String> = emptyMap(),
    val isLoggedIn: Boolean = false,
)

class LoginViewModel(private val authRepository: AuthRepository) : ViewModel() {
    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    fun onEmailChange(value: String) {
        _uiState.update { it.copy(email = value, errorMessage = null, fieldErrors = it.fieldErrors - "email") }
    }

    fun onPasswordChange(value: String) {
        _uiState.update { it.copy(password = value, errorMessage = null, fieldErrors = it.fieldErrors - "password") }
    }

    fun login() {
        val current = _uiState.value
        if (current.isLoading) return

        val errors = mutableMapOf<String, String>()
        if (current.email.isBlank() || !Patterns.EMAIL_ADDRESS.matcher(current.email.trim()).matches()) {
            errors["email"] = "Ingresa un email válido"
        }
        if (current.password.isEmpty()) {
            errors["password"] = "Ingresa tu contraseña"
        }
        if (errors.isNotEmpty()) {
            _uiState.update { it.copy(fieldErrors = errors) }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null, fieldErrors = emptyMap()) }
            when (val result = authRepository.login(current.email.trim(), current.password)) {
                is ApiResult.Success -> _uiState.update { it.copy(isLoading = false, isLoggedIn = true) }
                is ApiResult.Error -> _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = if (result.fieldErrors.isEmpty()) result.message else null,
                        fieldErrors = result.fieldErrors.mapValues { entry -> entry.value.firstOrNull().orEmpty() },
                    )
                }
            }
        }
    }

    companion object {
        val Factory = viewModelFactory {
            initializer {
                val app = this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as PokeTrainerApp
                LoginViewModel(app.container.authRepository)
            }
        }
    }
}
