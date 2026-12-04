package com.example.poktrainer.ui.screens.splash.Auth
import android.util.Patterns
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.poktrainer.PokeTrainerApp
import com.example.poktrainer.data.ApiResult
import com.example.poktrainer.data.remote.RegisterRequest
import com.example.poktrainer.data.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class RegisterUiState(
    val name: String = "",
    val email: String = "",
    val region: String = "Kanto",
    val password: String = "",
    val passwordConfirmation: String = "",
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val fieldErrors: Map<String, String> = emptyMap(),
    val isRegistered: Boolean = false,
)

class RegisterViewModel(private val authRepository: AuthRepository) : ViewModel() {
    private val _uiState = MutableStateFlow(RegisterUiState())
    val uiState: StateFlow<RegisterUiState> = _uiState.asStateFlow()

    fun onNameChange(value: String) =
        _uiState.update { it.copy(name = value, errorMessage = null, fieldErrors = it.fieldErrors - "name") }

    fun onEmailChange(value: String) =
        _uiState.update { it.copy(email = value, errorMessage = null, fieldErrors = it.fieldErrors - "email") }

    fun onRegionChange(value: String) =
        _uiState.update { it.copy(region = value) }

    fun onPasswordChange(value: String) =
        _uiState.update { it.copy(password = value, errorMessage = null, fieldErrors = it.fieldErrors - "password") }

    fun onPasswordConfirmationChange(value: String) =
        _uiState.update {
            it.copy(
                passwordConfirmation = value,
                errorMessage = null,
                fieldErrors = it.fieldErrors - "password_confirmation",
            )
        }

    fun register() {
        val s = _uiState.value
        if (s.isLoading) return

        val errors = mutableMapOf<String, String>()
        if (s.name.isBlank() || s.name.length > 255) {
            errors["name"] = "El nombre es obligatorio (máx. 255 caracteres)"
        }
        if (s.email.isBlank() || !Patterns.EMAIL_ADDRESS.matcher(s.email.trim()).matches()) {
            errors["email"] = "Ingresa un email válido"
        }
        if (s.password.length < 8) {
            errors["password"] = "Mínimo 8 caracteres"
        }
        if (s.password != s.passwordConfirmation) {
            errors["password_confirmation"] = "Las contraseñas no coinciden"
        }
        if (errors.isNotEmpty()) {
            _uiState.update { it.copy(fieldErrors = errors) }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null, fieldErrors = emptyMap()) }
            val req = RegisterRequest(
                name = s.name.trim(),
                email = s.email.trim(),
                password = s.password,
                passwordConfirmation = s.passwordConfirmation,
                region = s.region,
            )
            when (val result = authRepository.register(req)) {
                is ApiResult.Success -> _uiState.update { it.copy(isLoading = false, isRegistered = true) }
                is ApiResult.Error -> _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = if (result.fieldErrors.isEmpty()) result.message else null,
                        fieldErrors = result.fieldErrors.mapValues { e -> e.value.firstOrNull().orEmpty() },
                    )
                }
            }
        }
    }

    companion object {
        val Factory = viewModelFactory {
            initializer {
                val app = this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as PokeTrainerApp
                RegisterViewModel(app.container.authRepository)
            }
        }
    }
}
