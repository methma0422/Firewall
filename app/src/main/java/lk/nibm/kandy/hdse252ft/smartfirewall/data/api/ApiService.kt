package lk.nibm.kandy.hdse252ft.smartfirewall.data.api

import lk.nibm.kandy.hdse252ft.smartfirewall.data.model.ThreatEvent
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Body

// ── API Response Models ────────────────────────────────────────
data class ThreatResponse(
    val id: Int,
    val timestamp: String,
    val node_id: String,
    val attack_type: String,
    val severity: String,
    val source_ip: String,
    val on_chain: Boolean
)

data class StatsResponse(
    val High: Int,
    val Medium: Int,
    val Low: Int,
    val total: Int
)

data class NodeResponse(
    val id: String,
    val ip: String,
    val status: String
)

data class AuthRequest(
    val username: String,
    val password: String
)

data class AuthResponse(
    val success: Boolean,
    val message: String
)

// ── Retrofit Interface ─────────────────────────────────────────
interface FirewallApi {
    @GET("threats")
    suspend fun getThreats(): List<ThreatResponse>

    @GET("stats")
    suspend fun getStats(): StatsResponse

    @GET("nodes")
    suspend fun getNodes(): List<NodeResponse>

    @POST("register")
    suspend fun register(@Body request: AuthRequest): AuthResponse

    @POST("login")
    suspend fun login(@Body request: AuthRequest): AuthResponse
}

// ── Singleton ──────────────────────────────────────────────────
object ApiClient {
    // Replace with your PC's IP address
    private const val BASE_URL = "http://192.168.1.4:8000/"

    val api: FirewallApi by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(FirewallApi::class.java)
    }
}