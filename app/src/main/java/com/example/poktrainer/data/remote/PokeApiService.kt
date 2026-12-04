package com.example.poketrainer.data.remote.dto

import com.example.poketrainer.data.remote.dto.*
import com.example.poktrainer.data.remote.AuthResponse
import com.example.poktrainer.data.remote.DataResponse
import com.example.poktrainer.data.remote.LoginRequest
import com.example.poktrainer.data.remote.MessageResponse
import com.example.poktrainer.data.remote.PageResponse
import com.example.poktrainer.data.remote.PokemonDto
import com.example.poktrainer.data.remote.RegisterRequest
import com.example.poktrainer.data.remote.StorePokemonRequest
import com.example.poktrainer.data.remote.TrainerDto
import com.example.poktrainer.data.remote.UpdatePokemonRequest
import com.example.poktrainer.data.remote.UpdateTrainerRequest
import retrofit2.http.*

interface PokeApiService {
    @POST("register")
    suspend fun register(@Body body: RegisterRequest): AuthResponse

    @POST("login")
    suspend fun login(@Body body: LoginRequest): AuthResponse

    @POST("logout")
    suspend fun logout(): MessageResponse


    @GET("trainers")
    suspend fun getTrainers(@Query("page") page: Int = 1): PageResponse<TrainerDto>

    @GET("trainers/{id}")
    suspend fun getTrainer(@Path("id") id: Int): DataResponse<TrainerDto>

    @PATCH("trainers/{id}")
    suspend fun updateTrainer(
        @Path("id") id: Int,
        @Body body: UpdateTrainerRequest,
    ): DataResponse<TrainerDto>

    @DELETE("trainers/{id}")
    suspend fun deleteTrainer(@Path("id") id: Int): MessageResponse

    // ---- Pokémon ----
    @GET("pokemons")
    suspend fun getMyPokemon(@Query("page") page: Int = 1): PageResponse<PokemonDto>

    @POST("pokemons")
    suspend fun createPokemon(@Body body: StorePokemonRequest): DataResponse<PokemonDto>

    @GET("pokemons/{id}")
    suspend fun getPokemon(@Path("id") id: Int): DataResponse<PokemonDto>

    @PATCH("pokemons/{id}")
    suspend fun updatePokemon(
        @Path("id") id: Int,
        @Body body: UpdatePokemonRequest,
    ): DataResponse<PokemonDto>

    @DELETE("pokemons/{id}")
    suspend fun deletePokemon(@Path("id") id: Int): MessageResponse
}
