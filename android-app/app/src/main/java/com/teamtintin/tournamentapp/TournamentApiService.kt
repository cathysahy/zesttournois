package com.teamtintin.tournamentapp

import okhttp3.Interceptor
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.*

interface TournamentApiService {
    @POST("api/login")
    suspend fun login(@Body request: LoginRequest): AuthResponse

    @POST("api/register")
    suspend fun register(@Body request: RegisterRequest): AuthResponse

    @GET("api/tournaments")
    suspend fun getTournaments(): List<TournamentDto>

    @GET("api/matches")
    suspend fun getMatches(): List<MatchDto>

    @POST("api/matches/{id}/result")
    suspend fun updateMatchResult(@Path("id") id: Long, @Body result: MatchResultRequest): MatchDto

    @GET("api/team/players")
    suspend fun getTeamPlayers(): List<PlayerDto>

    @POST("api/team/players")
    suspend fun addPlayer(@Body player: PlayerDto): PlayerDto

    @POST("api/payments/create-intent")
    suspend fun createPaymentIntent(@Body request: PaymentIntentRequest): PaymentIntentResponse
}

data class PaymentIntentRequest(
    val tournament_id: Long
)

data class PaymentIntentResponse(
    val client_secret: String,
    val publishable_key: String,
    val customer_id: String? = null,
    val ephemeral_key: String? = null
)

data class MatchResultRequest(
    val home_score: Int,
    val away_score: Int,
    val status: String = "Terminé"
)

object AuthManager {
    var token: String? = null
    var user: UserDto? = null

    fun isLogged(): Boolean = token != null
}

class AuthInterceptor : Interceptor {
    override fun intercept(chain: Interceptor.Chain): okhttp3.Response {
        val requestBuilder = chain.request().newBuilder()
        AuthManager.token?.let {
            requestBuilder.addHeader("Authorization", "Bearer $it")
        }
        requestBuilder.addHeader("Accept", "application/json")
        return chain.proceed(requestBuilder.build())
    }
}

object RetrofitClient {
    private const val BASE_URL = "http://10.0.2.2:8000/"

    private val okHttpClient = OkHttpClient.Builder()
        .addInterceptor(AuthInterceptor())
        .build()

    val apiService: TournamentApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(TournamentApiService::class.java)
    }
}
