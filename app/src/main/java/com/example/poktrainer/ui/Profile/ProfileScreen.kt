package com.example.poktrainer.ui.Profile
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.poktrainer.R
import com.example.poktrainer.ui.Component.ConfirmDialog
import com.example.poktrainer.ui.Component.ErrorView
import com.example.poktrainer.ui.Component.LoadingView
import com.example.poktrainer.ui.Component.RegionDropdown
import com.example.poktrainer.ui.Components.getInitials

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    onSessionClosed: () -> Unit,
    viewModel: ProfileViewModel = viewModel(factory = ProfileViewModel.Factory),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(state.sessionClosed) {
        if (state.sessionClosed) onSessionClosed()
    }

    LaunchedEffect(state.snackbarMessage) {
        state.snackbarMessage?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearSnackbar()
        }
    }

    if (state.showLogoutDialog) {
        ConfirmDialog(
            title = "¿Cerrar sesión?",
            text = "Tendrás que iniciar sesión de nuevo para ver tu equipo.",
            confirmLabel = "Cerrar sesión",
            icon = Icons.AutoMirrored.Filled.Logout,
            onConfirm = viewModel::confirmLogout,
            onDismiss = viewModel::closeLogoutDialog,
        )
    }

    if (state.showDeleteDialog) {
        ConfirmDialog(
            title = "¿Eliminar tu cuenta?",
            text = "Se eliminarán tu cuenta y todos tus Pokémon de forma permanente.",
            confirmLabel = "Eliminar cuenta",
            icon = Icons.Default.DeleteForever,
            onConfirm = viewModel::confirmDeleteAccount,
            onDismiss = viewModel::closeDeleteDialog,
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(title = { Text(stringResource(R.string.nav_profile)) })
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { padding ->
        when {
            state.isLoading -> LoadingView(Modifier.padding(padding))
            state.errorMessage != null -> ErrorView(
                message = state.errorMessage!!,
                onRetry = viewModel::load,
                modifier = Modifier.padding(padding),
            )
            else -> {
                Column(
                    modifier = Modifier
                        .padding(padding)
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .imePadding()
                        .padding(horizontal = 20.dp, vertical = 12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.primaryContainer,
                        modifier = Modifier.size(84.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = getInitials(state.name),
                                style = MaterialTheme.typography.headlineMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                            )
                        }
                    }

                    Text(
                        text = "${state.pokemonCount} Pokémon en tu equipo",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )

                    OutlinedTextField(
                        value = state.name,
                        onValueChange = viewModel::onNameChange,
                        label = { Text("Nombre") },
                        leadingIcon = { Icon(Icons.Default.Person, contentDescription = null) },
                        isError = state.fieldErrors.containsKey("name"),
                        supportingText = state.fieldErrors["name"]?.let { { Text(it) } },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )

                    OutlinedTextField(
                        value = state.email,
                        onValueChange = viewModel::onEmailChange,
                        label = { Text("Email") },
                        leadingIcon = { Icon(Icons.Default.Email, contentDescription = null) },
                        isError = state.fieldErrors.containsKey("email"),
                        supportingText = state.fieldErrors["email"]?.let { { Text(it) } },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )

                    RegionDropdown(
                        selectedRegion = state.region,
                        onRegionSelected = viewModel::onRegionChange,
                    )

                    Button(
                        onClick = viewModel::save,
                        enabled = !state.isSaving,
                        shape = CircleShape,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp),
                    ) {
                        if (state.isSaving) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                strokeWidth = 2.dp,
                                color = MaterialTheme.colorScheme.onPrimary,
                            )
                        } else {
                            Text(stringResource(R.string.action_save))
                        }
                    }

                    HorizontalDivider(Modifier.padding(vertical = 8.dp))

                    OutlinedCard(
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Text(
                                text = "Sesión y cuenta",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                            )
                            OutlinedButton(
                                onClick = viewModel::openLogoutDialog,
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Text(stringResource(R.string.logout_button))
                            }
                            TextButton(
                                onClick = viewModel::openDeleteDialog,
                                colors = ButtonDefaults.textButtonColors(
                                    contentColor = MaterialTheme.colorScheme.error
                                ),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Text(stringResource(R.string.delete_account))
                            }
                        }
                    }
                }
            }
        }
    }
}

