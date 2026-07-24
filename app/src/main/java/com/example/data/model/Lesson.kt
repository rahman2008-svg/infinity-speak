package com.example.data.model

enum class QuestionType {
    MULTIPLE_CHOICE,
    FILL_IN_BLANK,
    MATCH_WORDS,
    ARRANGE_SENTENCE,
    LISTEN_AND_CHOOSE,
    SPEAK_PRACTICE,
    IMAGE_MATCHING,
    TRANSLATE,
    TRUE_FALSE,
    FLASHCARD
}

data class Question(
    val id: String,
    val type: QuestionType,
    val questionText: String,
    val audioText: String? = null,
    val options: List<String> = emptyList(),
    val correctAnswer: String,
    val explanation: String = "",
    val sentenceTokens: List<String> = emptyList(), // For arrange sentence
    val matchingPairs: Map<String, String> = emptyMap(), // For match word
    val imageEmoji: String? = null
)

data class LessonStep(
    val title: String,
    val targetWord: String,
    val phonetic: String,
    val translation: String,
    val exampleSentence: String,
    val exampleTranslation: String,
    val question: Question
)

data class CategoryUnit(
    val id: String,
    val name: String,
    val iconEmoji: String,
    val description: String,
    val level: String = "Beginner", // Beginner, Intermediate, Advanced
    val totalLessons: Int = 10,
    val completedLessons: Int = 0,
    val isLocked: Boolean = false
)

data class GrammarRule(
    val title: String,
    val ruleDescription: String,
    val example: String,
    val translation: String,
    val category: String
)
