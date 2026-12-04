package com.example.poktrainer.ui.screens.splash.Trainers
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.*
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.poktrainer.R
import com.example.poktrainer.ui.Component.EmptyView
import com.example.poktrainer.ui.Component.ErrorView
import com.example.poktrainer.ui.Component.LoadingView
import com.example.poktrainer.ui.Components.TrainerCard

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TrainerListScreen(
    onTrainerClick: (Int) -> Unit,
    viewModel: TrainerListViewModel = viewModel(factory = TrainerListViewModel.Factory),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(title = { Text(stringResource(R.string.nav_trainers)) })
        }
    ) { padding ->
        PullToRefreshBox(
            isRefreshing = state.isRefreshing,
            onRefresh = { viewModel.load(refresh = true) },
            modifier = Modifier
                .padding(padding)
                .fillMaxSize(),
        ) {
            when {
                state.isLoading -> LoadingView()
                state.errorMessage != null -> ErrorView(
                    message = state.errorMessage!!,
                    onRetry = { viewModel.load(refresh = false) },
                )
                state.items.isEmpty() -> EmptyView(message = "Aún no hay entrenadores registrados.")
                else -> {
                    val listState = rememberLazyListState()
                    val shouldLoadMore by remember {
                        derivedStateOf {
                            val lastVisible = listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: 0
                            lastVisible >= state.items.size - 2
                        }
                    }
                    LaunchedEffect(shouldLoadMore) {
                        if (shouldLoadMore && state.currentPage < state.lastPage) viewModel.loadMore()
                    }

                    LazyColumn(
                        state = listState,
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.fillMaxSize(),
                    ) {
                        items(state.items, key = { it.id }) { trainer ->
                            TrainerCard(
                                trainer = trainer,
                                isCurrentUser = trainer.id == state.currentUserId,
                                onClick = { onTrainerClick(trainer.id) },
                            )
                        }
                        if (state.isLoadingMore) {
                            item {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(16.dp),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    CircularProgressIndicator(modifier = Modifier.size(28.dp))
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

