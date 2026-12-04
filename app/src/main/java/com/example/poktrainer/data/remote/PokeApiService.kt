package com.example.poktrainer.data.remote

import com.example.poktrainer.data.remote.dto.LoginRequest
import com.example.poktrainer.data.remote.dto.LoginResponse
import com.example.poktrainer.data.remote.dto.PokemonResponse
import com.example.poktrainer.data.remote.dto.RegisterRequest
import com.example.poktrainer.data.remote.dto.TrainerResponse
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path

interface PokeApiService {
    @POST("auth/login")
    suspend fun login(@Body body: LoginRequest): LoginResponse

    @POST("auth/register")
    suspend fun register(@Body body: RegisterRequest): LoginResponse

    @GET("pokemon")
    suspend fun getPokemonList(): List<PokemonResponse>

    @GET("pokemon/{id}")
    suspend fun getPokemonById(@Path("id") id: Int): PokemonResponse
    @GET("trainers")
    suspend fun getTrainers(): List<TrainerResponse>

    @GET("profile")
    suspend fun getProfile(): TrainerResponse
}