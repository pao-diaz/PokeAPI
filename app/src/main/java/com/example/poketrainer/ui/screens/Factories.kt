package com.example.poketrainer.ui.screens

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.CreationExtras
import com.example.poketrainer.di.AppContainer

class SimpleFactory<T : ViewModel>(private val creator: () -> T) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <VM : ViewModel> create(modelClass: Class<VM>, extras: CreationExtras): VM = creator() as VM
}
fun authFactory(c: AppContainer) = SimpleFactory { AuthViewModel(c.authRepository) }
fun listFactory(c: AppContainer) = SimpleFactory { PokemonListViewModel(c.pokemonRepository) }
fun trainersFactory(c: AppContainer) = SimpleFactory { TrainersViewModel(c.trainerRepository) }
fun detailFactory(c: AppContainer, id: Int) = SimpleFactory { PokemonDetailViewModel(id, c.pokemonRepository) }
fun formFactory(c: AppContainer, id: Int?) = SimpleFactory { PokemonFormViewModel(c.pokemonRepository, id) }
