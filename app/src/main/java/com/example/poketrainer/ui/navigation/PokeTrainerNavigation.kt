package com.example.poketrainer.ui.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import com.example.poketrainer.di.AppContainer
import com.example.poketrainer.ui.screens.auth.LoginScreen
import com.example.poketrainer.ui.screens.auth.RegisterScreen
import com.example.poketrainer.ui.screens.auth.SplashScreen
import com.example.poketrainer.ui.screens.pokemon.PokemonDetailScreen
import com.example.poketrainer.ui.screens.pokemon.PokemonFormScreen
import com.example.poketrainer.ui.screens.pokemon.PokemonListScreen
import com.example.poketrainer.ui.screens.profile.ProfileScreen
import com.example.poketrainer.ui.screens.trainers.TrainerDetailScreen
import com.example.poketrainer.ui.screens.trainers.TrainersScreen

@Composable
fun PokeTrainerNavigation(container: AppContainer) {
    val backStack = rememberNavBackStack(Splash)
    val navigator = remember(backStack) { Navigator(backStack) }
    val loggedIn by container.authRepository.isLoggedIn.collectAsStateWithLifecycle(initialValue = false)
    LaunchedEffect(loggedIn) {
        if (!loggedIn && navigator.current !in listOf(Splash, Login, Register)) navigator.replaceAll(Login)
    }
    val tab = when (navigator.current) {
        MyPokemon, CreatePokemon, is PokemonDetail, is EditPokemon -> TopTab.TEAM
        Trainers, is TrainerDetail -> TopTab.TRAINERS
        Profile -> TopTab.PROFILE
        else -> null
    }
    Scaffold(
        bottomBar = {
            if (tab != null) NavigationBar {
                NavigationBarItem(selected = tab == TopTab.TEAM, onClick = { navigator.switchTab(TopTab.TEAM) }, icon = { Text("⚾") }, label = { Text("Mi equipo") })
                NavigationBarItem(selected = tab == TopTab.TRAINERS, onClick = { navigator.switchTab(TopTab.TRAINERS) }, icon = { Text("👥") }, label = { Text("Entrenadores") })
                NavigationBarItem(selected = tab == TopTab.PROFILE, onClick = { navigator.switchTab(TopTab.PROFILE) }, icon = { Text("👤") }, label = { Text("Perfil") })
            }
        }
    ) { padding ->
        NavDisplay(
            backStack = backStack,
            onBack = { navigator.goBack() },
            modifier = Modifier.padding(padding),
            entryDecorators = listOf(rememberSaveableStateHolderNavEntryDecorator(), rememberViewModelStoreNavEntryDecorator()),
            entryProvider = entryProvider {
                entry<Splash> { SplashScreen(container) { has -> navigator.replaceAll(if (has) MyPokemon else Login) } }
                entry<Login> { LoginScreen(container, { navigator.replaceAll(MyPokemon) }, { navigator.navigate(Register) }) }
                entry<Register> { RegisterScreen(container, { navigator.goBack() }, { navigator.replaceAll(MyPokemon) }) }
                entry<MyPokemon> { PokemonListScreen(container, { navigator.navigate(PokemonDetail(it)) }, { navigator.navigate(CreatePokemon) }) }
                entry<CreatePokemon> { PokemonFormScreen(container, null, { navigator.goBack() }, { navigator.replaceTop(PokemonDetail(it)) }) }
                entry<EditPokemon> { key -> PokemonFormScreen(container, key.id, { navigator.goBack() }, { navigator.replaceTop(PokemonDetail(it)) }) }
                entry<PokemonDetail> { key -> PokemonDetailScreen(container, key.id, { navigator.goBack() }, { navigator.navigate(EditPokemon(key.id)) }, { navigator.navigate(TrainerDetail(it)) }) }
                entry<Trainers> { TrainersScreen(container, { navigator.navigate(TrainerDetail(it)) }) }
                entry<TrainerDetail> { key -> TrainerDetailScreen(container, key.id, { navigator.goBack() }, { navigator.navigate(PokemonDetail(it)) }) }
                entry<Profile> { ProfileScreen(container, { navigator.replaceAll(Login) }) }
            }
        )
    }
}

