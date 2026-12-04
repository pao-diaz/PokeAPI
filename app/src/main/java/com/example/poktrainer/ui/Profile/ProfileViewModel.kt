package com.example.poktrainer.ui.Profile
import android.util.Patterns
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.poktrainer.PokeTrainerApp
import com.example.poktrainer.data.ApiResult
import com.example.poktrainer.data.local.TokenManager
import com.example.poktrainer.data.remote.UpdateTrainerRequest
import com.example.poktrainer.data.repository.AuthRepository
import com.example.poktrainer.data.repository.TrainerRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class ProfileUiState(
    val trainerId: Int? = null,
    val name: String = "",
    val email: String = "",
    val region: String = "Kanto",
    val pokemonCount: Int = 0,
    val isLoading: Boolean = true,
    val isSaving: Boolean = false,
    val errorMessage: String? = null,
    val fieldErrors: Map<String, String> = emptyMap(),
    val snackbarMessage: String? = null,
    val showLogoutDialog: Boolean = false,
    val showDeleteDialog: Boolean = false,
    val sessionClosed: Boolean = false,
)

class ProfileViewModel(
    private val trainerRepo: TrainerRepository,
    private val authRepo: AuthRepository,
    private val tokenManager: TokenManager,
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProfileUiState())
    val uiState: StateFlow<ProfileUiState> = _uiState.asStateFlow()

    init {
        load()
    }

    fun load() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val uid = tokenManager.trainerId.first()
            if (uid == null) {
                _uiState.update { it.copy(isLoading = false, sessionClosed = true) }
                return@launch
            }
            when (val res = trainerRepo.getTrainer(uid)) {
                is ApiResult.Success -> _uiState.update {
                    it.copy(
                        trainerId = res.data.id,
                        name = res.data.name,
                        email = res.data.email,
                        region = res.data.region,
                        pokemonCount = res.data.pokemon?.size ?: res.data.pokemonCount ?: 0,
                        isLoading = false,
                    )
                }
                is ApiResult.Error -> _uiState.update {
                    it.copy(isLoading = false, errorMessage = res.message)
                }
            }
        }
    }

    fun onNameChange(v: String) =
        _uiState.update { it.copy(name = v, fieldErrors = it.fieldErrors - "name") }

    fun onEmailChange(v: String) =
        _uiState.update { it.copy(email = v, fieldErrors = it.fieldErrors - "email") }

    fun onRegionChange(v: String) =
        _uiState.update { it.copy(region = v) }

    fun save() {
        val s = _uiState.value
        val uid = s.trainerId ?: return
        if (s.isSaving) return

        val errors = mutableMapOf<String, String>()
        if (s.name.isBlank()) errors["name"] = "El nombre es obligatorio"
        if (!Patterns.EMAIL_ADDRESS.matcher(s.email.trim()).matches()) errors["email"] = "Email inválido"
        if (errors.isNotEmpty()) {
            _uiState.update { it.copy(fieldErrors = errors) }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true, fieldErrors = emptyMap()) }
            val body = UpdateTrainerRequest(s.name.trim(), s.email.trim(), s.region)
            when (val res = trainerRepo.updateTrainer(uid, body)) {
                is ApiResult.Success -> _uiState.update {
                    it.copy(isSaving = false, snackbarMessage = "Perfil actualizado")
                }
                is ApiResult.Error -> _uiState.update {
                    it.copy(
                        isSaving = false,
                        snackbarMessage = if (res.fieldErrors.isEmpty()) res.message else null,
                        fieldErrors = res.fieldErrors.mapValues { e -> e.value.firstOrNull().orEmpty() },
                    )
                }
            }
        }
    }

    fun openLogoutDialog() = _uiState.update { it.copy(showLogoutDialog = true) }
    fun closeLogoutDialog() = _uiState.update { it.copy(showLogoutDialog = false) }
    fun openDeleteDialog() = _uiState.update { it.copy(showDeleteDialog = true) }
    fun closeDeleteDialog() = _uiState.update { it.copy(showDeleteDialog = false) }
    fun clearSnackbar() = _uiState.update { it.copy(snackbarMessage = null) }

    fun confirmLogout() {
        _uiState.update { it.copy(showLogoutDialog = false) }
        viewModelScope.launch {
            authRepo.logout()
            _uiState.update { it.copy(sessionClosed = true) }
        }
    }

    fun confirmDeleteAccount() {
        val uid = _uiState.value.trainerId ?: return
        _uiState.update { it.copy(showDeleteDialog = false) }
        viewModelScope.launch {
            when (val res = trainerRepo.deleteTrainer(uid)) {
                is ApiResult.Success -> {
                    tokenManager.clear()
                    _uiState.update { it.copy(sessionClosed = true) }
                }
                is ApiResult.Error -> _uiState.update { it.copy(snackbarMessage = res.message) }
            }
        }
    }

    companion object {
        val Factory = viewModelFactory {
            initializer {
                val app = this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as PokeTrainerApp
                ProfileViewModel(
                    app.container.trainerRepository,
                    app.container.authRepository,
                    app.container.tokenManager,
                )
            }
        }
    }
}
