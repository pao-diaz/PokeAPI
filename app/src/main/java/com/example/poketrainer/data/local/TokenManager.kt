package com.example.poketrainer.data.local

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.sessionStore by preferencesDataStore(name = "session")

class TokenManager(private val context: Context) {
    private val tokenKey = stringPreferencesKey("access_token")
    private val trainerIdKey = intPreferencesKey("trainer_id")
    val token: Flow<String?> = context.sessionStore.data.map { it[tokenKey] }
    val trainerId: Flow<Int?> = context.sessionStore.data.map { it[trainerIdKey] }

    suspend fun save(token: String, trainerId: Int) {
        context.sessionStore.edit {
            it[tokenKey] = token
            it[trainerIdKey] = trainerId
        }
    }
    suspend fun clear() { context.sessionStore.edit { it.clear() } }
}
