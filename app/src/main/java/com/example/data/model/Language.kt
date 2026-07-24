package com.example.data.model

import androidx.annotation.DrawableRes

data class Language(
    val code: String,
    val name: String,
    val nativeName: String,
    val flagEmoji: String,
    val categoryCount: Int = 20,
    val estimatedVocabulary: Int = 150000,
    val isPopular: Boolean = false
)

object SupportedLanguages {
    val list = listOf(
        Language("en", "English", "English", "🇺🇸", 20, 150000, true),
        Language("bn", "Bangla", "বাংলা", "🇧🇩", 20, 150000, true),
        Language("es", "Spanish", "Español", "🇪🇸", 20, 150000, true),
        Language("fr", "French", "Français", "🇫🇷", 20, 150000, true),
        Language("de", "German", "Deutsch", "🇩🇪", 20, 150000, true),
        Language("ar", "Arabic", "العربية", "🇸🇦", 20, 150000, true),
        Language("hi", "Hindi", "हिन्दी", "🇮🇳", 20, 150000, true),
        Language("ja", "Japanese", "日本語", "🇯🇵", 20, 150000, true),
        Language("ko", "Korean", "한국어", "🇰🇷", 20, 150000, true),
        Language("zh", "Chinese", "中文", "🇨🇳", 20, 150000, true),
        Language("ru", "Russian", "Русский", "🇷🇺", 20, 150000, false),
        Language("tr", "Turkish", "Türkçe", "🇹🇷", 20, 150000, false),
        Language("it", "Italian", "Italiano", "🇮🇹", 20, 150000, false),
        Language("pt", "Portuguese", "Português", "🇵🇹", 20, 150000, false),
        Language("ur", "Urdu", "اردو", "🇵🇰", 20, 150000, false),
        Language("th", "Thai", "ไทย", "🇹🇭", 20, 150000, false),
        Language("id", "Indonesian", "Bahasa Indonesia", "🇮🇩", 20, 150000, false),
        Language("vi", "Vietnamese", "Tiếng Việt", "🇻🇳", 20, 150000, false),
        Language("nl", "Dutch", "Nederlands", "🇳🇱", 20, 150000, false),
        Language("pl", "Polish", "Polski", "🇵🇱", 20, 150000, false)
    )

    fun getByCode(code: String): Language {
        return list.find { it.code == code } ?: list.first()
    }
}
