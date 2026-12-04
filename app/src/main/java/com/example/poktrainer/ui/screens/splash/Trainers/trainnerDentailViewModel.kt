package com.example.poktrainer.ui.screens.splash.Trainerspackage
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.poktrainer.PokeTrainerApp
import com.example.poktrainer.data.ApiResult
import com.example.poktrainer.data.local.TokenManager
import com.example.poktrainer.data.remote.TrainerDto
import com.example.poktrainer.data.repository.TrainerRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class TrainerDetailUiState(
    val trainer: TrainerDto? = null,
    val isCurrentUser: Boolean = false,
    val isLoading: Boolean = true,
    val errorMessage: String? = null,
)

class TrainerDetailViewModel(
    private val trainerId: Int,
    private val repo: TrainerRepository,
    private val tokenManager: TokenManager,
) : ViewModel() {

    private val _uiState = MutableStateFlow(TrainerDetailUiState())
    val uiState: StateFlow<TrainerDetailUiState> = _uiState.asStateFlow()

    init {
        load()
    }

    fun load() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val currentUserId = tokenManager.trainerId.first()
            when (val res = repo.getTrainer(trainerId)) {
                is ApiResult.Success -> _uiState.update {
                    it.copy(
                        trainer = res.data,
                        isCurrentUser = currentUserId == res.data.id,
                        isLoading = false,
                    )
                }
                is ApiResult.Error -> _uiState.update {
                    it.copy(isLoading = false, errorMessage = res.message)
                }
            }
        }
    }

    companion object {
        fun factory(trainerId: Int) = viewModelFactory {
            initializer {
                val app = this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as PokeTrainerApp
                TrainerDetailViewModel(trainerId, app.container.trainerRepository, app.container.tokenManager)
            }
        }
    }
}
