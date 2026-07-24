package com.example.data.remote

import com.example.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.Body
import retrofit2.http.POST
import retrofit2.http.Query
import java.util.concurrent.TimeUnit

data class GeminiPart(val text: String? = null)
data class GeminiContent(val parts: List<GeminiPart>)
data class GeminiRequest(
    val contents: List<GeminiContent>,
    val systemInstruction: GeminiContent? = null
)
data class GeminiCandidate(val content: GeminiContent)
data class GeminiResponse(val candidates: List<GeminiCandidate>? = null)

interface GeminiApi {
    @POST("v1beta/models/gemini-3.5-flash:generateContent")
    suspend fun generateContent(
        @Query("key") apiKey: String,
        @Body request: GeminiRequest
    ): GeminiResponse
}

object GeminiClient {
    private const val BASE_URL = "https://generativelanguage.googleapis.com/"

    private val okHttpClient = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .build()

    private val retrofit = Retrofit.Builder()
        .baseUrl(BASE_URL)
        .client(okHttpClient)
        .addConverterFactory(MoshiConverterFactory.create())
        .build()

    val api: GeminiApi by lazy {
        retrofit.create(GeminiApi::class.java)
    }

    suspend fun generateAiTutorReply(userMessage: String, targetLanguageName: String): String = withContext(Dispatchers.IO) {
        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            return@withContext getOfflineFallbackResponse(userMessage, targetLanguageName)
        }

        val systemPrompt = "You are Infinity AI, an encouraging language tutor for $targetLanguageName. " +
                "Respond in simple $targetLanguageName with an English translation in parentheses, and give a friendly tip or follow-up question."

        val request = GeminiRequest(
            contents = listOf(GeminiContent(parts = listOf(GeminiPart(text = userMessage)))),
            systemInstruction = GeminiContent(parts = listOf(GeminiPart(text = systemPrompt)))
        )

        try {
            val response = api.generateContent(apiKey, request)
            val replyText = response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text
            replyText ?: getOfflineFallbackResponse(userMessage, targetLanguageName)
        } catch (e: Exception) {
            getOfflineFallbackResponse(userMessage, targetLanguageName)
        }
    }

    private fun getOfflineFallbackResponse(userMessage: String, lang: String): String {
        return when (lang.lowercase()) {
            "spanish", "es" -> "¡Muy bien! (Very good!) You said: '$userMessage'. Can you try saying '¿Cómo estás?' next?"
            "french", "fr" -> "Très bien ! (Very good!) Your phrase '$userMessage' was great. Try asking 'Comment allez-vous ?' next!"
            "german", "de" -> "Sehr gut! (Very good!) Try saying 'Guten Tag, wie geht es Ihnen?' for formal greetings."
            "bangla", "bn" -> "খুব ভাল! (Very good!) আপনার বাক্য '$userMessage' সুন্দর হয়েছে। এবার বলুন 'আপনি কেমন আছেন?'"
            "arabic", "ar" -> "ممتاز! (Excellent!) Try practicing 'السلام عليكم' (Peace be upon you)."
            "japanese", "ja" -> "素晴らしい！ (Wonderful!) Try saying 'こんにちは' (Konnichiwa - Hello)."
            "korean", "ko" -> "잘했어요! (Great job!) Try practicing '안녕하세요' (Annyeonghaseyo - Hello)."
            else -> "Great attempt! In $lang, practice is key. Try forming a simple 3-word greeting sentence next!"
        }
    }
}
