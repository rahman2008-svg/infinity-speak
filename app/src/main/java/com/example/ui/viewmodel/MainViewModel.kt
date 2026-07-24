package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.TtsHelper
import com.example.data.local.InfinityDatabase
import com.example.data.model.*
import com.example.data.remote.GeminiClient
import com.example.data.repository.LanguageRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class AiChatMessage(
    val sender: String, // "user" or "ai"
    val text: String,
    val timestamp: Long = System.currentTimeMillis()
)

data class LessonState(
    val category: String = "greetings",
    val steps: List<LessonStep> = emptyList(),
    val currentIndex: Int = 0,
    val selectedAnswer: String? = null,
    val isAnswerChecked: Boolean = false,
    val isAnswerCorrect: Boolean = false,
    val scoreXp: Int = 0,
    val mistakesCount: Int = 0,
    val isLessonCompleted: Boolean = false
)

class MainViewModel(application: Application) : AndroidViewModel(application) {
    private val db = InfinityDatabase.getInstance(application)
    val repository = LanguageRepository(db.vocabularyDao(), db.progressDao(), db.mistakeDao())
    val ttsHelper = TtsHelper(application)

    val userProgress: StateFlow<ProgressEntity> = repository.userProgress
        .map { it ?: ProgressEntity() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), ProgressEntity())

    val selectedLanguage: StateFlow<Language> = userProgress
        .map { SupportedLanguages.getByCode(it.currentLanguageCode) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), SupportedLanguages.list.first())

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    val vocabularyList: StateFlow<List<VocabularyEntity>> = combine(selectedLanguage, searchQuery) { lang, query ->
        Pair(lang.code, query)
    }.flatMapLatest { (langCode, query) ->
        if (query.isBlank()) {
            repository.getVocabulary(langCode)
        } else {
            repository.searchVocabulary(query)
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val favoritesList: StateFlow<List<VocabularyEntity>> = selectedLanguage.flatMapLatest { lang ->
        repository.getFavorites(lang.code)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val unresolvedMistakes: StateFlow<List<MistakeEntity>> = selectedLanguage.flatMapLatest { lang ->
        repository.getUnresolvedMistakes(lang.code)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Lesson Execution State
    private val _lessonState = MutableStateFlow(LessonState())
    val lessonState: StateFlow<LessonState> = _lessonState.asStateFlow()

    // AI Speaking Chat State
    private val _aiChatMessages = MutableStateFlow<List<AiChatMessage>>(
        listOf(
            AiChatMessage("ai", "Hello! ¡Hola! I am your Infinity AI Speaking Partner. Speak or type to practice anytime!")
        )
    )
    val aiChatMessages: StateFlow<List<AiChatMessage>> = _aiChatMessages.asStateFlow()

    private val _isAiThinking = MutableStateFlow(false)
    val isAiThinking: StateFlow<Boolean> = _isAiThinking.asStateFlow()

    init {
        viewModelScope.launch {
            repository.ensurePrepopulatedData(userProgress.value.currentLanguageCode)
        }
    }

    fun selectLanguage(langCode: String) {
        viewModelScope.launch {
            repository.switchLanguage(langCode)
        }
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun toggleFavorite(item: VocabularyEntity) {
        viewModelScope.launch {
            repository.setFavorite(item.id, !item.isFavorite)
        }
    }

    fun speakText(text: String) {
        val langCode = userProgress.value.currentLanguageCode
        ttsHelper.speak(text, langCode)
    }

    fun startLesson(category: String) {
        viewModelScope.launch {
            val steps = repository.generateLessonForCategory(category, userProgress.value.currentLanguageCode)
            _lessonState.value = LessonState(
                category = category,
                steps = steps,
                currentIndex = 0,
                selectedAnswer = null,
                isAnswerChecked = false,
                isAnswerCorrect = false,
                scoreXp = 0,
                mistakesCount = 0,
                isLessonCompleted = false
            )
        }
    }

    fun selectLessonAnswer(answer: String) {
        if (_lessonState.value.isAnswerChecked) return
        _lessonState.value = _lessonState.value.copy(selectedAnswer = answer)
    }

    fun checkLessonAnswer() {
        val state = _lessonState.value
        val currentStep = state.steps.getOrNull(state.currentIndex) ?: return
        val selected = state.selectedAnswer ?: return

        val isCorrect = selected.trim().equals(currentStep.question.correctAnswer.trim(), ignoreCase = true)

        viewModelScope.launch {
            if (isCorrect) {
                _lessonState.value = state.copy(
                    isAnswerChecked = true,
                    isAnswerCorrect = true,
                    scoreXp = state.scoreXp + 15
                )
            } else {
                repository.deductHeart()
                repository.saveMistake(
                    MistakeEntity(
                        languageCode = userProgress.value.currentLanguageCode,
                        category = state.category,
                        question = currentStep.question.questionText,
                        userAnswer = selected,
                        correctAnswer = currentStep.question.correctAnswer,
                        explanation = currentStep.question.explanation
                    )
                )
                _lessonState.value = state.copy(
                    isAnswerChecked = true,
                    isAnswerCorrect = false,
                    mistakesCount = state.mistakesCount + 1
                )
            }
        }
    }

    fun nextLessonStep() {
        val state = _lessonState.value
        if (state.currentIndex + 1 < state.steps.size) {
            _lessonState.value = state.copy(
                currentIndex = state.currentIndex + 1,
                selectedAnswer = null,
                isAnswerChecked = false,
                isAnswerCorrect = false
            )
        } else {
            viewModelScope.launch {
                val earnedXp = state.scoreXp + 20
                repository.recordCompletedLesson(newWordsCount = state.steps.size, xpEarned = earnedXp)
                _lessonState.value = state.copy(isLessonCompleted = true)
            }
        }
    }

    fun restoreHeartsWithGems() {
        viewModelScope.launch {
            val progress = userProgress.value
            if (progress.gems >= 20) {
                db.progressDao().insertOrUpdateProgress(
                    progress.copy(
                        gems = progress.gems - 20,
                        hearts = 5
                    )
                )
            } else {
                repository.restoreHearts()
            }
        }
    }

    fun sendAiMessage(userText: String) {
        if (userText.isBlank()) return
        val currentList = _aiChatMessages.value.toMutableList()
        currentList.add(AiChatMessage("user", userText))
        _aiChatMessages.value = currentList

        _isAiThinking.value = true
        viewModelScope.launch {
            val targetLang = selectedLanguage.value.name
            val response = GeminiClient.generateAiTutorReply(userText, targetLang)
            val updatedList = _aiChatMessages.value.toMutableList()
            updatedList.add(AiChatMessage("ai", response))
            _aiChatMessages.value = updatedList
            _isAiThinking.value = false
            ttsHelper.speak(response, selectedLanguage.value.code)
        }
    }

    fun resolveMistake(id: Int) {
        viewModelScope.launch {
            repository.resolveMistake(id)
        }
    }

    override fun onCleared() {
        super.onCleared()
        ttsHelper.shutdown()
    }
}
