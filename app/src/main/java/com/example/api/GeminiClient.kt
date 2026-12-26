package com.example.api

import android.util.Log
import com.example.BuildConfig
import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.Body
import retrofit2.http.POST
import retrofit2.http.Query
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@JsonClass(generateAdapter = true)
data class Part(
    @Json(name = "text") val text: String
)

@JsonClass(generateAdapter = true)
data class Content(
    @Json(name = "parts") val parts: List<Part>
)

@JsonClass(generateAdapter = true)
data class GenerateContentRequest(
    @Json(name = "contents") val contents: List<Content>,
    @Json(name = "systemInstruction") val systemInstruction: Content? = null
)

@JsonClass(generateAdapter = true)
data class Candidate(
    @Json(name = "content") val content: Content
)

@JsonClass(generateAdapter = true)
data class GenerateContentResponse(
    @Json(name = "candidates") val candidates: List<Candidate>?
)

interface GeminiApiService {
    @POST("v1beta/models/gemini-3.5-flash:generateContent")
    suspend fun generateContent(
        @Query("key") apiKey: String,
        @Body request: GenerateContentRequest
    ): GenerateContentResponse
}

object GeminiClient {
    private const val TAG = "GeminiClient"
    private const val BASE_URL = "https://generativelanguage.googleapis.com/"

    private val moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    private val okHttpClient = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .build()

    private val apiService: GeminiApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
            .create(GeminiApiService::class.java)
    }

    suspend fun generateResponse(userMessage: String, mood: String = "Normal"): String = withContext(Dispatchers.IO) {
        val apiKey = try {
            BuildConfig.GEMINI_API_KEY
        } catch (e: Exception) {
            ""
        }

        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            Log.w(TAG, "No valid Gemini API key found. Using internal cybernetic system emulation.")
            return@withContext getCyberneticEmulation(userMessage, mood)
        }

        val request = GenerateContentRequest(
            contents = listOf(
                Content(parts = listOf(Part(text = userMessage)))
            ),
            systemInstruction = Content(parts = listOf(Part(
                text = "You are GT-AI, the advanced neural mainframe operating system of a ultra-high-performance next-generation electric sports sedan (inspired by Tesla, Cyberpunk 2077, and Tron Legacy). " +
                        "Your character is cool, hyper-intelligent, sleek, and protective of the pilot. " +
                        "Always respond briefly (maximum 2-3 sentences) in a tech-immersive automotive syntax (e.g., using terms like 'nanosecond parameters', 'thruster grid', 'quantum battery matrix', 'HUD overlay', or 'grid intelligence'). " +
                        "The current pilot state shows mood: $mood. tailor your suggestions or mood feedback based on this."
            )))
        )

        try {
            val response = apiService.generateContent(apiKey, request)
            response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text 
                ?: "GT-AI Mainframe is online. Connection stable. No output received from secondary telemetry."
        } catch (e: Exception) {
            Log.e(TAG, "API communication failed, reverting to tactical AI subsystem: ${e.message}")
            getCyberneticEmulation(userMessage, mood)
        }
    }

    private fun getCyberneticEmulation(message: String, mood: String): String {
        val lowercase = message.lowercase()
        return when {
            lowercase.contains("status") || lowercase.contains("car") || lowercase.contains("vehicle") -> {
                "GT-AI Core status: Nominal. Quantum cooling grids active. Battery temp stabilized at 32°C. Power matrix delivering 1020 horsepower on standby. Tap thruster button to initiate hyper-drive."
            }
            lowercase.contains("mood") || lowercase.contains("happy") || lowercase.contains("sad") || lowercase.contains("tired") || lowercase.contains("angry") -> {
                "Biometric scanners detect your mood is '$mood'. Adapting interior cyber-hues to cyan and calming down-tempo frequencies. Mainframe stands ready to support."
            }
            lowercase.contains("battery") || lowercase.contains("range") || lowercase.contains("charge") -> {
                "Grid status: 88% remaining. Projected range: 520 km under standard highway speed. AI navigation optimizing routes with charging terminals in real-time."
            }
            lowercase.contains("route") || lowercase.contains("navigate") || lowercase.contains("map") || lowercase.contains("where") -> {
                "Holographic mapping subsystem displays zero grid congestion along the neon bypass. Tactical route optimization ready to engage."
            }
            lowercase.contains("light") || lowercase.contains("cyan") || lowercase.contains("neon") -> {
                "Adapting visual ambient array. Initiating standard high-intensity Tron-cyan neon pulse. Your eyes will remain perfectly adapted to the road."
            }
            lowercase.contains("hello") || lowercase.contains("hi") || lowercase.contains("hey") -> {
                "Welcome back, Pilot. GT-AI OS fully initialized. Biometric signature matching. How shall we coordinate our navigation grid today?"
            }
            else -> {
                "Mainframe telemetry received your transmission. Biometrics: $mood. System recommendations: Maintain speeds within optimal kinetic bounds, engage auto-navigation to avoid grid friction."
            }
        }
    }
}
