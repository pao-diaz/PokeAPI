@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)

package com.example.poketrainer.ui.screens.profile

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.poketrainer.di.AppContainer
import com.example.poketrainer.data.ApiResult
import com.example.poketrainer.data.remote.dto.UpdateTrainerRequest
import kotlinx.coroutines.launch

@Composable
fun ProfileScreen(c: AppContainer, onLoggedOut: () -> Unit) {
    val scope = rememberCoroutineScope()
    val id by c.authRepository.trainerId.collectAsState(initial = null)
    var name by remember { mutableStateOf("") }; var email by remember { mutableStateOf("") }; var region by remember { mutableStateOf("") }
    var message by remember { mutableStateOf<String?>(null) }; var loading by remember { mutableStateOf(true) }
    LaunchedEffect(id) {
        if (id != null) when (val r = c.trainerRepository.get(id!!)) {
            is ApiResult.Success -> { name = r.data.name; email = r.data.email; region = r.data.region }
            is ApiResult.Error -> message = r.message
        }
        loading = false
    }
    Scaffold(topBar = { TopAppBar(title = { Text("Mi perfil") }) }) { pad ->
        Column(Modifier.fillMaxSize().padding(pad).padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            if (loading) CircularProgressIndicator()
            OutlinedTextField(name, { name = it }, Modifier.fillMaxWidth(), label = { Text("Nombre") })
            OutlinedTextField(email, { email = it }, Modifier.fillMaxWidth(), label = { Text("Correo") })
            OutlinedTextField(region, { region = it }, Modifier.fillMaxWidth(), label = { Text("Región") })
            if (message != null) Text(message!!, color = MaterialTheme.colorScheme.error)
            Button(onClick = {
                if (id != null) scope.launch {
                    when (val r = c.trainerRepository.update(id!!, UpdateTrainerRequest(name, email, region))) {
                        is ApiResult.Success -> message = "Perfil actualizado"
                        is ApiResult.Error -> message = r.message
                    }
                }
            }, Modifier.fillMaxWidth()) { Text("Guardar perfil") }
            OutlinedButton(onClick = { scope.launch { c.authRepository.logout(); onLoggedOut() } }, Modifier.fillMaxWidth()) { Text("Cerrar sesión") }
            OutlinedButton(onClick = {
                if (id != null) scope.launch {
                    when (val r = c.authRepository.deleteAccount(id!!)) {
                        is ApiResult.Success -> onLoggedOut()
                        is ApiResult.Error -> message = r.message
                    }
                }
            }, Modifier.fillMaxWidth()) { Text("Eliminar cuenta") }
        }
    }
}
