package com.example.poktrainer.di

import android.content.Context
import com.example.poktrainer.data.local.TokenManager
import com.example.poktrainer.data.remote.NetworkModule
import com.example.poktrainer.data.repository.AuthRepository
import com.example.poktrainer.data.repository.PokemonRepository
import com.example.poktrainer.data.repository.TrainerRepository

class AppContainer(context: Context) {

    val tokenManager = TokenManager(context)

    private val api = NetworkModule.createApi(tokenManager)

    val authRepository = AuthRepository(api, tokenManager)

    val pokemonRepository = PokemonRepository(api)

    val trainerRepository = TrainerRepository(api)
}
