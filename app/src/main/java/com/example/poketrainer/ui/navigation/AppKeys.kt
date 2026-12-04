package com.example.poketrainer.ui.navigation

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

@Serializable data object Splash : NavKey
@Serializable data object Login : NavKey
@Serializable data object Register : NavKey
@Serializable data object MyPokemon : NavKey
@Serializable data object CreatePokemon : NavKey
@Serializable data class PokemonDetail(val id: Int) : NavKey
@Serializable data class EditPokemon(val id: Int) : NavKey
@Serializable data object Trainers : NavKey
@Serializable data class TrainerDetail(val id: Int) : NavKey
@Serializable data object Profile : NavKey
