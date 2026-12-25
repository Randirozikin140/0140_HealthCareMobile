package com.example.healthcaremobile.data

import com.example.healthcaremobile.BuildConfig
import com.jakewharton.retrofit2.converter.kotlinx.serialization.asConverterFactory
import kotlinx.serialization.json.Json
import okhttp3.Authenticator
import okhttp3.Interceptor
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import okhttp3.Route
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import java.io.IOException
import java.util.concurrent.TimeUnit

// Merakit Retrofit + OkHttp. Permintaan terautentikasi otomatis membawa access token,
// dan bila server menjawab 401, token diperbarui sekali lalu permintaan diulang.
class NetworkModule(baseUrl: String, session: SessionStore) {
    private val json = Json {
        ignoreUnknownKeys = true
        explicitNulls = false
    }
    private val mediaType = "application/json".toMediaType()

    // Klien tanpa token: login, registrasi, dan refresh.
    private val plainClient: OkHttpClient = baseClient().build()
    private val plainRetrofit: Retrofit = buildRetrofit(baseUrl, plainClient)
    private val authApi: AuthApi = plainRetrofit.create(AuthApi::class.java)
    val authPublicApi: AuthApi get() = authApi

    private val authedClient: OkHttpClient = baseClient()
        .addInterceptor(AccessTokenInterceptor(session))
        .authenticator(TokenAuthenticator(session, authApi))
        .build()
    private val authedRetrofit: Retrofit = buildRetrofit(baseUrl, authedClient)

    val userApi: UserApi = authedRetrofit.create(UserApi::class.java)
    val catalogApi: CatalogApi = authedRetrofit.create(CatalogApi::class.java)
    val appointmentApi: AppointmentApi = authedRetrofit.create(AppointmentApi::class.java)
    val medicalRecordApi: MedicalRecordApi = authedRetrofit.create(MedicalRecordApi::class.java)
    val adminApi: AdminApi = authedRetrofit.create(AdminApi::class.java)

    private fun baseClient(): OkHttpClient.Builder {
        val builder = OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)
        if (BuildConfig.DEBUG) {
            // Hanya baris permintaan dan status. Header Authorization dan body tidak dicetak.
            builder.addInterceptor(HttpLoggingInterceptor().apply { level = HttpLoggingInterceptor.Level.BASIC })
        }
        return builder
    }

    private fun buildRetrofit(baseUrl: String, client: OkHttpClient): Retrofit =
        Retrofit.Builder()
            .baseUrl(baseUrl)
            .client(client)
            .addConverterFactory(json.asConverterFactory(mediaType))
            .build()
}

private class AccessTokenInterceptor(private val session: SessionStore) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        val token = session.accessToken
        val isAuthEndpoint = request.url.encodedPath.startsWith("/api/auth/")
        val authed = if (token != null && !isAuthEndpoint) {
            request.newBuilder().header("Authorization", "Bearer $token").build()
        } else {
            request
        }
        return chain.proceed(authed)
    }
}

private class TokenAuthenticator(
    private val session: SessionStore,
    private val authApi: AuthApi,
) : Authenticator {

    override fun authenticate(route: Route?, response: Response): Request? {
        if (response.request.url.encodedPath.startsWith("/api/auth/")) return null
        val usedToken = response.request.header("Authorization")?.removePrefix("Bearer ") ?: return null
        if (responseCount(response) >= 2) return null

        synchronized(this) {
            val current = session.accessToken
            if (current != null && current != usedToken) {
                // Token sudah diperbarui oleh permintaan lain: ulangi dengan token terbaru.
                return response.request.newBuilder().header("Authorization", "Bearer $current").build()
            }
            val refresh = session.refreshToken
            if (refresh == null) {
                session.clear()
                return null
            }
            val result = try {
                authApi.refresh(RefreshRequest(refresh)).execute()
            } catch (e: IOException) {
                return null // jaringan terputus: jangan hapus sesi, biarkan permintaan asli gagal
            }
            val payload = result.body()?.data
            if (!result.isSuccessful || payload == null) {
                session.clear()
                return null
            }
            session.updateTokens(payload.accessToken, payload.refreshToken)
            return response.request.newBuilder().header("Authorization", "Bearer ${payload.accessToken}").build()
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
