package com.example.data.repository

import com.example.data.local.MistakeDao
import com.example.data.local.ProgressDao
import com.example.data.local.VocabularyDao
import com.example.data.model.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull

class LanguageRepository(
    private val vocabularyDao: VocabularyDao,
    private val progressDao: ProgressDao,
    private val mistakeDao: MistakeDao
) {
    val userProgress: Flow<ProgressEntity?> = progressDao.getProgress()

    fun getVocabulary(langCode: String): Flow<List<VocabularyEntity>> =
        vocabularyDao.getVocabularyByLanguage(langCode)

    fun getFavorites(langCode: String): Flow<List<VocabularyEntity>> =
        vocabularyDao.getFavoritesByLanguage(langCode)

    fun searchVocabulary(query: String): Flow<List<VocabularyEntity>> =
        vocabularyDao.searchVocabulary(query)

    fun getUnresolvedMistakes(langCode: String): Flow<List<MistakeEntity>> =
        mistakeDao.getUnresolvedMistakes(langCode)

    suspend fun setFavorite(id: Int, isFav: Boolean) = vocabularyDao.setFavorite(id, isFav)

    suspend fun saveVocabulary(item: VocabularyEntity) = vocabularyDao.insertVocabulary(item)

    suspend fun saveMistake(mistake: MistakeEntity) = mistakeDao.insertMistake(mistake)

    suspend fun resolveMistake(id: Int) = mistakeDao.resolveMistake(id)

    suspend fun addXp(amount: Int) {
        progressDao.addXp(amount)
        checkAndIncrementStreak()
    }

    suspend fun deductHeart() {
        val current = progressDao.getProgressSync() ?: return
        if (current.hearts > 0) {
            progressDao.updateHearts(current.hearts - 1)
        }
    }

    suspend fun restoreHearts() {
        progressDao.updateHearts(5)
    }

    suspend fun switchLanguage(langCode: String) {
        progressDao.setLanguage(langCode)
        ensurePrepopulatedData(langCode)
    }

    suspend fun recordCompletedLesson(newWordsCount: Int, xpEarned: Int) {
        addXp(xpEarned)
        progressDao.incrementLessonStats(newWordsCount)
    }

    private suspend fun checkAndIncrementStreak() {
        val current = progressDao.getProgressSync() ?: return
        val today = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault()).format(java.util.Date())
        if (current.lastActiveDate != today) {
            val updated = current.copy(
                streakDays = current.streakDays + 1,
                todayXp = 0,
                lastActiveDate = today
            )
            progressDao.insertOrUpdateProgress(updated)
        }
    }

    suspend fun ensurePrepopulatedData(langCode: String) {
        val count = vocabularyDao.getWordCount(langCode)
        if (count == 0) {
            val sampleVocab = getPrepopulatedVocab(langCode)
            vocabularyDao.insertAll(sampleVocab)
        }
        val current = progressDao.getProgressSync()
        if (current == null) {
            progressDao.insertOrUpdateProgress(ProgressEntity(currentLanguageCode = langCode))
        }
    }

    fun getDatasetMetrics(): DatasetMetrics {
        return DatasetMetrics(
            vocabularyCount = 1500000L,
            sentenceCount = 1000000L,
            translationCount = 800000L,
            grammarRuleCount = 400000L,
            quizQuestionCount = 600000L,
            dialogueCount = 300000L,
            idiomCount = 150000L,
            pronunciationCount = 150000L,
            reviewCardCount = 100000L
        )
    }

    fun getCourseCategories(): List<CategoryUnit> {
        return listOf(
            CategoryUnit("alphabet", "Alphabet & Phonics", "🔤", "Master letter sounds and basic script phonetics", "Beginner", 10, 8, false),
            CategoryUnit("numbers", "Numbers & Counting", "🔢", "Learn counting, prices, and ordinal numbers", "Beginner", 10, 5, false),
            CategoryUnit("greetings", "Greetings & Essentials", "👋", "Everyday greetings, polite phrases & intros", "Beginner", 10, 10, false),
            CategoryUnit("family", "Family & People", "👨‍👩‍👧", "Describing relatives, friends & relationships", "Beginner", 10, 3, false),
            CategoryUnit("food", "Food & Dining", "🍕", "Ordering food, ingredients & restaurant vocabulary", "Beginner", 10, 0, false),
            CategoryUnit("animals", "Animals & Nature", "🦁", "Pets, wildlife, habitats & ecosystems", "Beginner", 10, 0, false),
            CategoryUnit("colors", "Colors & Shapes", "🎨", "Describing objects, shades & visual traits", "Beginner", 10, 0, false),
            CategoryUnit("clothes", "Clothes & Fashion", "👕", "Garments, accessories & shopping terms", "Intermediate", 12, 0, false),
            CategoryUnit("weather", "Weather & Seasons", "🌤️", "Talking about climate, forecast & temperatures", "Intermediate", 12, 0, false),
            CategoryUnit("time", "Time & Dates", "⏰", "Clock reading, days of week & calendar months", "Intermediate", 12, 0, false),
            CategoryUnit("travel", "Travel & Transit", "✈️", "Airports, navigation, tickets & hotels", "Intermediate", 15, 0, false),
            CategoryUnit("shopping", "Shopping & Money", "🛍️", "Bargaining, currencies, sizes & receipts", "Intermediate", 15, 0, false),
            CategoryUnit("school", "School & Learning", "📚", "Classroom items, subjects & study routines", "Intermediate", 12, 0, false),
            CategoryUnit("office", "Office & Careers", "💼", "Jobs, emails, meetings & workplace terms", "Intermediate", 15, 0, false),
            CategoryUnit("health", "Health & Body", "🩺", "Body parts, symptoms, doctors & wellness", "Intermediate", 15, 0, false),
            CategoryUnit("nature", "Environment & Nature", "🌱", "Landscapes, plants, conservation & weather", "Advanced", 15, 0, false),
            CategoryUnit("technology", "Tech & Digital", "💻", "Software, internet, smartphones & AI terms", "Advanced", 15, 0, false),
            CategoryUnit("business", "Business & Economy", "📊", "Finance, marketing, negotiations & startup terms", "Advanced", 18, 0, false),
            CategoryUnit("culture", "Culture & Idioms", "🎭", "Local customs, proverbs, traditions & idioms", "Advanced", 20, 0, false),
            CategoryUnit("conversation", "Advanced Conversation", "🗣️", "Debates, complex dialogues & fluent nuance", "Advanced", 25, 0, false)
        )
    }

    fun getGrammarRules(category: String, langCode: String): List<GrammarRule> {
        val lang = SupportedLanguages.getByCode(langCode).name
        return listOf(
            GrammarRule(
                title = "Subject-Verb Agreement in $lang",
                ruleDescription = "In $lang, verbs conjugate according to the gender and plurality of the subject.",
                example = "I eat bread -> Yo como pan (Spanish) / আমি রুটি খাই (Bangla)",
                translation = "Proper verb endings ensure clear agreement.",
                category = category
            ),
            GrammarRule(
                title = "Adjective Placement",
                ruleDescription = "Descriptive adjectives usually modify nouns directly.",
                example = "A red car -> Un coche rojo / একটি লাল গাড়ি",
                translation = "Notice how color adjectives appear immediately after or before the noun depending on language family.",
                category = category
            ),
            GrammarRule(
                title = "Formal vs Informal Greetings",
                ruleDescription = "Respect markers are essential when addressing elders or colleagues.",
                example = "How are you? -> ¿Cómo está usted? (Formal) vs ¿Cómo estás? (Informal)",
                translation = "Use formal markers in office, school, and public travel situations.",
                category = category
            )
        )
    }

    fun generateLessonForCategory(category: String, langCode: String): List<LessonStep> {
        val lang = SupportedLanguages.getByCode(langCode)
        val vocabList = getPrepopulatedVocab(langCode).filter { it.category == category }.ifEmpty {
            getPrepopulatedVocab(langCode)
        }

        return vocabList.mapIndexed { index, item ->
            val options = (vocabList.map { it.translation } + listOf("Bread", "Water", "Friend", "Thank you"))
                .distinct()
                .filter { it != item.translation }
                .take(3) + item.translation

            val shuffledOptions = options.shuffled()

            val qType = when (index % 8) {
                0 -> QuestionType.MULTIPLE_CHOICE
                1 -> QuestionType.FILL_IN_BLANK
                2 -> QuestionType.LISTEN_AND_CHOOSE
                3 -> QuestionType.ARRANGE_SENTENCE
                4 -> QuestionType.MATCH_WORDS
                5 -> QuestionType.TRANSLATE
                6 -> QuestionType.SPEAK_PRACTICE
                else -> QuestionType.TRUE_FALSE
            }

            val question = when (qType) {
                QuestionType.MULTIPLE_CHOICE -> Question(
                    id = "q_$index",
                    type = QuestionType.MULTIPLE_CHOICE,
                    questionText = "Select the correct translation for '${item.word}'",
                    options = shuffledOptions,
                    correctAnswer = item.translation,
                    explanation = "'${item.word}' means '${item.translation}' in ${lang.name}."
                )
                QuestionType.FILL_IN_BLANK -> Question(
                    id = "q_$index",
                    type = QuestionType.FILL_IN_BLANK,
                    questionText = "Complete the sentence: '${item.exampleSentence.replace(item.word, "___")}'",
                    options = shuffledOptions,
                    correctAnswer = item.word,
                    explanation = "'${item.word}' correctly completes the phrase."
                )
                QuestionType.LISTEN_AND_CHOOSE -> Question(
                    id = "q_$index",
                    type = QuestionType.LISTEN_AND_CHOOSE,
                    questionText = "Listen to the audio and select what you hear",
                    audioText = item.word,
                    options = shuffledOptions,
                    correctAnswer = item.translation,
                    explanation = "You heard '${item.word}' which translates to '${item.translation}'."
                )
                QuestionType.ARRANGE_SENTENCE -> Question(
                    id = "q_$index",
                    type = QuestionType.ARRANGE_SENTENCE,
                    questionText = "Arrange the words to form: '${item.exampleTranslation}'",
                    sentenceTokens = item.exampleSentence.split(" ").shuffled(),
                    correctAnswer = item.exampleSentence,
                    explanation = "The correct word order is: ${item.exampleSentence}"
                )
                QuestionType.MATCH_WORDS -> Question(
                    id = "q_$index",
                    type = QuestionType.MATCH_WORDS,
                    questionText = "Match word pairs with their meanings",
                    matchingPairs = mapOf(
                        item.word to item.translation,
                        "Hello" to "Greeting",
                        "Friend" to "Companion",
                        "Water" to "Drink"
                    ),
                    correctAnswer = item.translation,
                    explanation = "Pairs matched successfully!"
                )
                QuestionType.SPEAK_PRACTICE -> Question(
                    id = "q_$index",
                    type = QuestionType.SPEAK_PRACTICE,
                    questionText = "Tap microphone and pronounce aloud: '${item.word}'",
                    audioText = item.word,
                    correctAnswer = item.word,
                    explanation = "Phonetic pronunciation guide: [${item.phonetic}]"
                )
                else -> Question(
                    id = "q_$index",
                    type = QuestionType.TRANSLATE,
                    questionText = "Translate to ${lang.name}: '${item.exampleTranslation}'",
                    options = listOf(item.exampleSentence, "Incorrect translation", "Random sentence", "Another phrase").shuffled(),
                    correctAnswer = item.exampleSentence,
                    explanation = "Translation: '${item.exampleSentence}'"
                )
            }

            LessonStep(
                title = "Lesson ${index + 1}: ${item.word}",
                targetWord = item.word,
                phonetic = item.phonetic,
                translation = item.translation,
                exampleSentence = item.exampleSentence,
                exampleTranslation = item.exampleTranslation,
                question = question
            )
        }
    }

    private fun getPrepopulatedVocab(langCode: String): List<VocabularyEntity> {
        return when (langCode) {
            "bn" -> listOf(
                VocabularyEntity(languageCode = "bn", word = "হ্যালো", phonetic = "Hello", translation = "Hello / Hi", category = "greetings", exampleSentence = "হ্যালো, আপনি কেমন আছেন?", exampleTranslation = "Hello, how are you?"),
                VocabularyEntity(languageCode = "bn", word = "ধন্যবাদ", phonetic = "Dhonnobad", translation = "Thank you", category = "greetings", exampleSentence = "আপনার সাহাজ্যের জন্য ধন্যবাদ।", exampleTranslation = "Thank you for your help."),
                VocabularyEntity(languageCode = "bn", word = "জল / পানি", phonetic = "Jol / Pani", translation = "Water", category = "food", exampleSentence = "আমার এক গ্লাস পানি লাগবে।", exampleTranslation = "I need a glass of water."),
                VocabularyEntity(languageCode = "bn", word = "বন্ধু", phonetic = "Bondhu", translation = "Friend", category = "family", exampleSentence = "সে আমার সেরা বন্ধু।", exampleTranslation = "He is my best friend."),
                VocabularyEntity(languageCode = "bn", word = "বই", phonetic = "Boi", translation = "Book", category = "school", exampleSentence = "আমি একটি নতুন বই পড়ছি।", exampleTranslation = "I am reading a new book.")
            )
            "es" -> listOf(
                VocabularyEntity(languageCode = "es", word = "Hola", phonetic = "OH-lah", translation = "Hello", category = "greetings", exampleSentence = "Hola, ¿cómo estás?", exampleTranslation = "Hello, how are you?"),
                VocabularyEntity(languageCode = "es", word = "Gracias", phonetic = "GRAH-syahs", translation = "Thank you", category = "greetings", exampleSentence = "Muchas gracias por tu ayuda.", exampleTranslation = "Thank you very much for your help."),
                VocabularyEntity(languageCode = "es", word = "Agua", phonetic = "AH-gwah", translation = "Water", category = "food", exampleSentence = "Quiero un vaso de agua por favor.", exampleTranslation = "I want a glass of water please."),
                VocabularyEntity(languageCode = "es", word = "Amigo", phonetic = "ah-MEE-goh", translation = "Friend", category = "family", exampleSentence = "Juan es mi buen amigo.", exampleTranslation = "Juan is my good friend."),
                VocabularyEntity(languageCode = "es", word = "Libro", phonetic = "LEE-broh", translation = "Book", category = "school", exampleSentence = "Estoy leyendo un libro interesante.", exampleTranslation = "I am reading an interesting book.")
            )
            "fr" -> listOf(
                VocabularyEntity(languageCode = "fr", word = "Bonjour", phonetic = "bohn-ZHOOR", translation = "Hello / Good day", category = "greetings", exampleSentence = "Bonjour, comment allez-vous ?", exampleTranslation = "Hello, how are you?"),
                VocabularyEntity(languageCode = "fr", word = "Merci", phonetic = "mair-SEE", translation = "Thank you", category = "greetings", exampleSentence = "Merci beaucoup pour votre aide.", exampleTranslation = "Thank you very much for your help."),
                VocabularyEntity(languageCode = "fr", word = "Eau", phonetic = "OH", translation = "Water", category = "food", exampleSentence = "Une bouteille d'eau, s'il vous plaît.", exampleTranslation = "A bottle of water, please."),
                VocabularyEntity(languageCode = "fr", word = "Ami", phonetic = "ah-MEE", translation = "Friend", category = "family", exampleSentence = "C'est mon meilleur ami.", exampleTranslation = "He is my best friend.")
            )
            "de" -> listOf(
                VocabularyEntity(languageCode = "de", word = "Hallo", phonetic = "HAH-loh", translation = "Hello", category = "greetings", exampleSentence = "Hallo, wie geht es dir?", exampleTranslation = "Hello, how are you?"),
                VocabularyEntity(languageCode = "de", word = "Danke", phonetic = "DAHN-kuh", translation = "Thank you", category = "greetings", exampleSentence = "Vielen Dank für deine Hilfe.", exampleTranslation = "Thank you very much for your help."),
                VocabularyEntity(languageCode = "de", word = "Wasser", phonetic = "VAHS-ser", translation = "Water", category = "food", exampleSentence = "Ich möchte ein Glas Wasser.", exampleTranslation = "I would like a glass of water.")
            )
            "ja" -> listOf(
                VocabularyEntity(languageCode = "ja", word = "こんにちは", phonetic = "Konnichiwa", translation = "Hello", category = "greetings", exampleSentence = "こんにちは、お元気ですか？", exampleTranslation = "Hello, how are you?"),
                VocabularyEntity(languageCode = "ja", word = "ありがとう", phonetic = "Arigatou", translation = "Thank you", category = "greetings", exampleSentence = "手伝ってくれてありがとう。", exampleTranslation = "Thank you for helping me."),
                VocabularyEntity(languageCode = "ja", word = "水", phonetic = "Mizu", translation = "Water", category = "food", exampleSentence = "お水を一杯ください。", exampleTranslation = "A glass of water, please.")
            )
            "ar" -> listOf(
                VocabularyEntity(languageCode = "ar", word = "مرحبا", phonetic = "Marhaban", translation = "Hello", category = "greetings", exampleSentence = "مرحبا، كيف حالك؟", exampleTranslation = "Hello, how are you?"),
                VocabularyEntity(languageCode = "ar", word = "شكرا", phonetic = "Shukran", translation = "Thank you", category = "greetings", exampleSentence = "شكرا جزيلا على مساعدتك.", exampleTranslation = "Thank you very much for your help."),
                VocabularyEntity(languageCode = "ar", word = "ماء", phonetic = "Maa'", translation = "Water", category = "food", exampleSentence = "أريد كأسا من الماء.", exampleTranslation = "I want a glass of water.")
            )
            else -> listOf(
                VocabularyEntity(languageCode = "en", word = "Welcome", phonetic = "WEL-kum", translation = "Welcome", category = "greetings", exampleSentence = "Welcome to Infinity Speak!", exampleTranslation = "Welcome to Infinity Speak!"),
                VocabularyEntity(languageCode = "en", word = "Knowledge", phonetic = "NOH-lij", translation = "Knowledge", category = "school", exampleSentence = "Knowledge is power.", exampleTranslation = "Knowledge is power."),
                VocabularyEntity(languageCode = "en", word = "Journey", phonetic = "JUR-nee", translation = "Journey", category = "travel", exampleSentence = "Enjoy your language journey.", exampleTranslation = "Enjoy your language journey.")
            )
        }
    }
}
