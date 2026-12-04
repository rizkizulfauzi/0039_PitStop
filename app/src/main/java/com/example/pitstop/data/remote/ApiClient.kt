package com.example.pitstop.data.remote

import com.example.pitstop.BuildConfig
import com.example.pitstop.data.local.TokenStorage
import com.example.pitstop.data.model.RefreshRequest
import com.google.gson.GsonBuilder
import kotlinx.coroutines.runBlocking
import okhttp3.Authenticator
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import okhttp3.Route
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

/**
 * Retrofit client dengan interceptor Authorization otomatis dan
 * refresh token otomatis saat server membalas HTTP 401 (REQ-AUTH-03).
 */
object ApiClient {

    private val gson = GsonBuilder().create()

    fun create(tokens: TokenStorage): WebService {
        val plainClient = OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .build()

        val refreshService = Retrofit.Builder()
            .baseUrl(BuildConfig.API_BASE_URL)
            .client(plainClient)
            .addConverterFactory(GsonConverterFactory.create(gson))
            .build()
            .create(WebService::class.java)

        val authenticator = object : Authenticator {
            override fun authenticate(route: Route?, response: Response): Request? {
                if (response.request.header(HEADER_RETRY) != null) return null
                val refreshToken = tokens.cachedRefresh() ?: return null

                val renewed = runBlocking {
                    runCatching { refreshService.refresh(RefreshRequest(refreshToken)) }.getOrNull()
                }
                if (renewed == null) {
                    tokens.clearBlocking()
                    return null
                }
                runBlocking { tokens.saveTokens(renewed.accessToken, renewed.refreshToken) }

                return response.request.newBuilder()
                    .header("Authorization", "Bearer ${renewed.accessToken}")
                    .header(HEADER_RETRY, "1")
                    .build()
            }
        }

        val client = plainClient.newBuilder()
            .authenticator(authenticator)
            .addInterceptor { chain ->
                val token = tokens.cachedAccess()
                val request = if (token.isNullOrBlank()) {
                    chain.request()
                } else {
                    chain.request().newBuilder().header("Authorization", "Bearer $token").build()
                }
                chain.proceed(request)
            }
            .build()

        return Retrofit.Builder()
            .baseUrl(BuildConfig.API_BASE_URL)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create(gson))
            .build()
            .create(WebService::class.java)
    }

    private const val HEADER_RETRY = "X-PitStop-Retry"
}
