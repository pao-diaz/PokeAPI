package com.example.poktrainer.ui.screens.splash.Trainers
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

data class TrainerListUiState(
    val items: List<TrainerDto> = emptyList(),
    val currentUserId: Int? = null,
    val currentPage: Int = 1,
    val lastPage: Int = 1,
    val isLoading: Boolean = true,
    val isRefreshing: Boolean = false,
    val isLoadingMore: Boolean = false,
    val errorMessage: String? = null,
)

class TrainerListViewModel(
    private val repo: TrainerRepository,
    private val tokenManager: TokenManager,
) : ViewModel() {

    private val _uiState = MutableStateFlow(TrainerListUiState())
    val uiState: StateFlow<TrainerListUiState> = _uiState.asStateFlow()

    init {
        load(refresh = false)
    }

    fun load(refresh: Boolean = true) {
        viewModelScope.launch {
            val uid = tokenManager.trainerId.first()
            _uiState.update {
                it.copy(
                    currentUserId = uid,
                    isLoading = !refresh && it.items.isEmpty(),
                    isRefreshing = refresh,
                    errorMessage = null,
                )
            }
            when (val res = repo.getTrainers(page = 1)) {
                is ApiResult.Success -> _uiState.update {
                    it.copy(
                        items = res.data.data,
                        currentPage = res.data.meta.currentPage,
                        lastPage = res.data.meta.lastPage,
                        isLoading = false,
                        isRefreshing = false,
                    )
                }
                is ApiResult.Error -> _uiState.update {
                    it.copy(
                        isLoading = false,
                        isRefreshing = false,
                        errorMessage = if (it.items.isEmpty()) res.message else null,
                    )
                }
            }
        }
    }

    fun loadMore() {
        val s = _uiState.value
        if (s.isLoadingMore || s.currentPage >= s.lastPage) return
        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingMore = true) }
            when (val res = repo.getTrainers(page = s.currentPage + 1)) {
                is ApiResult.Success -> _uiState.update {
                    it.copy(
                        items = it.items + res.data.data,
                        currentPage = res.data.meta.currentPage,
                        lastPage = res.data.meta.lastPage,
                        isLoadingMore = false,
                    )
                }
                is ApiResult.Error -> _uiState.update { it.copy(isLoadingMore = false) }
            }
        }
    }

    companion object {
        val Factory = viewModelFactory {
            initializer {
                val app = this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as PokeTrainerApp
                TrainerListViewModel(app.container.trainerRepository, app.container.tokenManager)
            }
        }
    }
}

