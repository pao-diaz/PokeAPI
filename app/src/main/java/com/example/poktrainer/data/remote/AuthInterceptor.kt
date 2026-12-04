package com.example.poktrainer.data.remote
import com.example.poktrainer.data.local.TokenManager
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import okhttp3.Interceptor
import okhttp3.Response

class AuthInterceptor(private val tokenManager: TokenManager) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val token = runBlocking { tokenManager.token.first() }
        val request = chain.request().newBuilder()
            .header("Accept", "application/json")
            .apply {
                if (token != null) header("Authorization", "Bearer $token")
            }
            .build()
        val response = chain.proceed(request)

        val path = chain.request().url.encodedPath
        if (response.code == 401 && !path.endsWith("/login") && !path.endsWith("/register")) {
            runBlocking { tokenManager.clear() }
        }
        return response
    }
}
