package com.example.rosokin.data.remote

import com.example.rosokin.data.local.TokenManager
import com.example.rosokin.data.model.RefreshRequest
import okhttp3.Authenticator
import okhttp3.Request
import okhttp3.Response
import okhttp3.Route

class TokenAuthenticator(
    private val tokenManager: TokenManager,
    private val refreshApi: ApiService
) : Authenticator {

    override fun authenticate(route: Route?, response: Response): Request? {
        val path = response.request.url.encodedPath
        if (path.endsWith("/auth/login") || path.endsWith("/auth/register") || path.endsWith("/auth/refresh")) {
            return null
        }

        if (responseCount(response) >= 2) {
            tokenManager.notifySessionExpired()
            return null
        }

        synchronized(this) {
            val failedToken = response.request.header("Authorization")?.removePrefix("Bearer ")
            val latestToken = tokenManager.getAccessToken()

            if (!latestToken.isNullOrBlank() && latestToken != failedToken) {
                return response.request.newBuilder()
                    .header("Authorization", "Bearer $latestToken")
                    .build()
            }

            val refreshToken = tokenManager.getRefreshToken()
            if (refreshToken.isNullOrBlank()) {
                tokenManager.notifySessionExpired()
                return null
            }

            return try {
                val refreshRes = refreshApi.refreshTokenSync(RefreshRequest(refreshToken)).execute()
                val newAccessToken = refreshRes.body()?.data?.accessToken

                if (refreshRes.isSuccessful && !newAccessToken.isNullOrBlank()) {
                    tokenManager.saveAccessToken(newAccessToken)
                    response.request.newBuilder()
                        .header("Authorization", "Bearer $newAccessToken")
                        .build()
                } else {
                    tokenManager.notifySessionExpired()
                    null
                }
            } catch (e: Exception) {
                null
            }
        }
    }

    private fun responseCount(response: Response): Int {
        var count = 1
        var prior = response.priorResponse
        while (prior != null) {
            count++
            prior = prior.priorResponse
        }
        return count
    }
}