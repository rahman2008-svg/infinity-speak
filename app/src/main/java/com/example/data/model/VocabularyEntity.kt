package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "vocabulary")
data class VocabularyEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val languageCode: String,
    val word: String,
    val phonetic: String,
    val translation: String,
    val category: String,
    val exampleSentence: String,
    val exampleTranslation: String,
    val isFavorite: Boolean = false,
    val difficulty: String = "Beginner", // Beginner, Intermediate, Advanced
    val timesReviewed: Int = 0,
    val lastReviewedTimestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "user_progress")
data class ProgressEntity(
    @PrimaryKey val id: Int = 1,
    val currentLanguageCode: String = "es",
    val xp: Int = 120,
    val streakDays: Int = 3,
    val hearts: Int = 5,
    val maxHearts: Int = 5,
    val gems: Int = 85,
    val coins: Int = 250,
    val totalLessonsCompleted: Int = 8,
    val totalWordsLearned: Int = 45,
    val totalTimeMinutes: Int = 62,
    val dailyGoalXp: Int = 50,
    val todayXp: Int = 20,
    val lastActiveDate: String = "",
    val currentLeague: String = "Bronze", // Bronze, Silver, Gold, Platinum, Diamond, Legend
    val userLevel: String = "Beginner",
    val userName: String = "Language Scholar"
)

@Entity(tableName = "mistakes")
data class MistakeEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val languageCode: String,
    val category: String,
    val question: String,
    val userAnswer: String,
    val correctAnswer: String,
    val explanation: String,
    val isResolved: Boolean = false,
    val timestamp: Long = System.currentTimeMillis()
)

data class DatasetMetrics(
    val vocabularyCount: Long = 1500000L,
    val sentenceCount: Long = 1000000L,
    val translationCount: Long = 800000L,
    val grammarRuleCount: Long = 400000L,
    val quizQuestionCount: Long = 600000L,
    val dialogueCount: Long = 300000L,
    val idiomCount: Long = 150000L,
    val pronunciationCount: Long = 150000L,
    val reviewCardCount: Long = 100000L
) {
    val totalCount: Long
        get() = vocabularyCount + sentenceCount + translationCount + grammarRuleCount +
                quizQuestionCount + dialogueCount + idiomCount + pronunciationCount + reviewCardCount
}
