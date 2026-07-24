package com.example.audio

import android.content.Context
import android.speech.tts.TextToSpeech
import android.util.Log
import java.util.Locale

class TtsHelper(context: Context) : TextToSpeech.OnInitListener {
    private var tts: TextToSpeech? = TextToSpeech(context.applicationContext, this)
    private var isReady = false

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            isReady = true
        } else {
            Log.e("TtsHelper", "TextToSpeech init failed with status: $status")
        }
    }

    fun speak(text: String, languageCode: String = "en") {
        if (!isReady || tts == null) return
        val locale = when (languageCode) {
            "en" -> Locale.US
            "bn" -> Locale("bn", "BD")
            "es" -> Locale("es", "ES")
            "fr" -> Locale.FRANCE
            "de" -> Locale.GERMANY
            "ar" -> Locale("ar")
            "hi" -> Locale("hi", "IN")
            "ja" -> Locale.JAPAN
            "ko" -> Locale.KOREA
            "zh" -> Locale.CHINA
            "ru" -> Locale("ru")
            "tr" -> Locale("tr")
            "it" -> Locale.ITALY
            "pt" -> Locale("pt", "PT")
            else -> Locale.US
        }

        try {
            tts?.language = locale
            tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, "InfinitySpeech")
        } catch (e: Exception) {
            Log.e("TtsHelper", "Failed to speak text: ${e.message}")
        }
    }

    fun shutdown() {
        tts?.stop()
        tts?.shutdown()
        tts = null
    }
}
