package com.example.rosokin.data.remote

import com.example.rosokin.data.local.TokenManager
import okhttp3.Interceptor
import okhttp3.Response

class AuthInterceptor(private val tokenManager: TokenManager) : Interceptor {

    private val publicPaths = listOf("/auth/login", "/auth/register", "/auth/refresh")

    override fun intercept(chain: Interceptor.Chain): Response {
        val original = chain.request()
        val path = original.url.encodedPath

        if (publicPaths.any { path.endsWith(it) }) {
            return chain.proceed(original)
        }

        val token = tokenManager.getAccessToken()
        val requestBuilder = original.newBuilder()
        if (!token.isNullOrBlank()) {
            requestBuilder.header("Authorization", "Bearer $token")
        }

        return chain.proceed(requestBuilder.build())
    }
}