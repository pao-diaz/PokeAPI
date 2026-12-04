@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)

package com.example.poketrainer.ui.screens.auth

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.flow.first
import com.example.poketrainer.di.AppContainer
import com.example.poketrainer.ui.components.Pokeball
import com.example.poketrainer.ui.screens.*

@Composable
fun SplashScreen(c: AppContainer, onResult: (Boolean) -> Unit) {
    var checked by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        val token = c.tokenManager.token.first()
        checked = true
        onResult(!token.isNullOrBlank())
    }
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Pokeball(Modifier, 120.dp)
            Spacer(Modifier.height(16.dp))
            Text("PokéTrainer", style = MaterialTheme.typography.headlineLarge)
            Text("Tu aventura comienza aquí")
            Spacer(Modifier.height(24.dp))
            CircularProgressIndicator()
        }
    }
}

@Composable
fun LoginScreen(c: AppContainer, onLoggedIn: () -> Unit, onRegister: () -> Unit) {
    val vm: AuthViewModel = viewModel(factory = authFactory(c))
    val loading by vm.loading.collectAsStateWithLifecycle()
    val message by vm.message.collectAsStateWithLifecycle()
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    AuthLayout("Iniciar sesión") {
        OutlinedTextField(email, { email = it }, Modifier.fillMaxWidth(), label = { Text("Correo electrónico") }, leadingIcon = { Icon(Icons.Default.Email, null) }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email), singleLine = true)
        OutlinedTextField(password, { password = it }, Modifier.fillMaxWidth(), label = { Text("Contraseña") }, leadingIcon = { Icon(Icons.Default.Lock, null) }, visualTransformation = PasswordVisualTransformation(), singleLine = true)
        if (message != null) Text(message!!, color = MaterialTheme.colorScheme.error)
        Button(onClick = { vm.login(email, password, onLoggedIn) }, Modifier.fillMaxWidth().height(54.dp), enabled = !loading && email.isNotBlank() && password.isNotBlank()) {
            if (loading) CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp) else Text("Iniciar sesión")
        }
        TextButton(onClick = onRegister) { Text("¿No tienes cuenta? Regístrate") }
    }
}

@Composable
fun RegisterScreen(c: AppContainer, onBack: () -> Unit, onRegistered: () -> Unit) {
    val vm: AuthViewModel = viewModel(factory = authFactory(c))
    val loading by vm.loading.collectAsStateWithLifecycle()
    val message by vm.message.collectAsStateWithLifecycle()
    var name by remember { mutableStateOf("") }; var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }; var confirm by remember { mutableStateOf("") }
    var region by remember { mutableStateOf("Kanto") }
    AuthLayout("Crear entrenador") {
        OutlinedTextField(name, { name = it }, Modifier.fillMaxWidth(), label = { Text("Nombre") }, singleLine = true)
        OutlinedTextField(email, { email = it }, Modifier.fillMaxWidth(), label = { Text("Correo") }, singleLine = true)
        OutlinedTextField(region, { region = it }, Modifier.fillMaxWidth(), label = { Text("Región") }, singleLine = true)
        OutlinedTextField(password, { password = it }, Modifier.fillMaxWidth(), label = { Text("Contraseña") }, visualTransformation = PasswordVisualTransformation())
        OutlinedTextField(confirm, { confirm = it }, Modifier.fillMaxWidth(), label = { Text("Confirmar contraseña") }, visualTransformation = PasswordVisualTransformation())
        if (message != null) Text(message!!, color = MaterialTheme.colorScheme.error)
        Button(onClick = { vm.register(name, email, password, confirm, region, onRegistered) }, Modifier.fillMaxWidth(), enabled = !loading) {
            if (loading) CircularProgressIndicator(Modifier.size(20.dp)) else Text("Registrarme")
        }
        TextButton(onClick = onBack) { Text("Volver") }
    }
}

@Composable
private fun AuthLayout(title: String, content: @Composable ColumnScope.() -> Unit) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(24.dp), verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
        Pokeball(size = 88.dp)
        Spacer(Modifier.height(12.dp))
        Text("PokéTrainer", style = MaterialTheme.typography.headlineLarge)
        Text(title, style = MaterialTheme.typography.titleLarge)
        Spacer(Modifier.height(24.dp))
        content()
    }
}
