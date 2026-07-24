package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.launch
import com.example.data.model.SupportedLanguages
import com.example.ui.components.TopAppBarHeader
import com.example.ui.screens.*
import com.example.ui.theme.IndigoPrimary
import com.example.ui.theme.InfinitySpeakTheme
import com.example.ui.viewmodel.MainViewModel

enum class AppScreen {
    HOME,
    COURSES,
    PRACTICE,
    LEAGUES,
    PROFILE,
    LESSON_PLAYER
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            InfinitySpeakTheme {
                InfinitySpeakApp()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InfinitySpeakApp(viewModel: MainViewModel = viewModel()) {
    val coroutineScope = rememberCoroutineScope()
    var currentScreen by remember { mutableStateOf(AppScreen.HOME) }
    var practiceInitialTab by remember { mutableIntStateOf(0) }
    var showLanguagePicker by remember { mutableStateOf(false) }

    val userProgress by viewModel.userProgress.collectAsStateWithLifecycle()
    val currentLanguage by viewModel.selectedLanguage.collectAsStateWithLifecycle()
    val vocabularyList by viewModel.vocabularyList.collectAsStateWithLifecycle()
    val favoritesList by viewModel.favoritesList.collectAsStateWithLifecycle()
    val unresolvedMistakes by viewModel.unresolvedMistakes.collectAsStateWithLifecycle()
    val lessonState by viewModel.lessonState.collectAsStateWithLifecycle()
    val aiChatMessages by viewModel.aiChatMessages.collectAsStateWithLifecycle()
    val isAiThinking by viewModel.isAiThinking.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()

    val wordOfTheDay = remember(vocabularyList) {
        vocabularyList.firstOrNull()
    }

    if (currentScreen == AppScreen.LESSON_PLAYER) {
        LessonPlayerScreen(
            lessonState = lessonState,
            onSelectAnswer = { viewModel.selectLessonAnswer(it) },
            onCheckAnswer = { viewModel.checkLessonAnswer() },
            onNextStep = { viewModel.nextLessonStep() },
            onCloseLesson = { currentScreen = AppScreen.HOME },
            onSpeakText = { viewModel.speakText(it) }
        )
        return
    }

    Scaffold(
        topBar = {
            TopAppBarHeader(
                progress = userProgress,
                currentLanguage = currentLanguage,
                onLanguageClick = { showLanguagePicker = true },
                onHeartsClick = { currentScreen = AppScreen.PROFILE }
            )
        },
        bottomBar = {
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.surface,
                windowInsets = WindowInsets.navigationBars
            ) {
                NavigationBarItem(
                    selected = currentScreen == AppScreen.HOME,
                    onClick = { currentScreen = AppScreen.HOME },
                    icon = { Icon(imageVector = Icons.Default.Home, contentDescription = "Home") },
                    label = { Text("Home") },
                    modifier = Modifier.testTag("nav_home_btn")
                )
                NavigationBarItem(
                    selected = currentScreen == AppScreen.COURSES,
                    onClick = { currentScreen = AppScreen.COURSES },
                    icon = { Icon(imageVector = Icons.Default.MenuBook, contentDescription = "Courses") },
                    label = { Text("Courses") },
                    modifier = Modifier.testTag("nav_courses_btn")
                )
                NavigationBarItem(
                    selected = currentScreen == AppScreen.PRACTICE,
                    onClick = { currentScreen = AppScreen.PRACTICE },
                    icon = { Icon(imageVector = Icons.Default.Psychology, contentDescription = "Practice") },
                    label = { Text("Practice") },
                    modifier = Modifier.testTag("nav_practice_btn")
                )
                NavigationBarItem(
                    selected = currentScreen == AppScreen.LEAGUES,
                    onClick = { currentScreen = AppScreen.LEAGUES },
                    icon = { Icon(imageVector = Icons.Default.EmojiEvents, contentDescription = "Leagues") },
                    label = { Text("Leagues") },
                    modifier = Modifier.testTag("nav_leagues_btn")
                )
                NavigationBarItem(
                    selected = currentScreen == AppScreen.PROFILE,
                    onClick = { currentScreen = AppScreen.PROFILE },
                    icon = { Icon(imageVector = Icons.Default.Person, contentDescription = "Profile") },
                    label = { Text("Profile") },
                    modifier = Modifier.testTag("nav_profile_btn")
                )
            }
        }
    ) { innerPadding ->
        Box(modifier = Modifier.padding(innerPadding)) {
            when (currentScreen) {
                AppScreen.HOME -> HomeScreen(
                    progress = userProgress,
                    currentLanguage = currentLanguage,
                    metrics = viewModel.repository.getDatasetMetrics(),
                    wordOfTheDay = wordOfTheDay,
                    onStartCategoryLesson = { category ->
                        viewModel.startLesson(category)
                        currentScreen = AppScreen.LESSON_PLAYER
                    },
                    onOpenAiTutor = {
                        practiceInitialTab = 0
                        currentScreen = AppScreen.PRACTICE
                    },
                    onOpenVocabulary = {
                        practiceInitialTab = 1
                        currentScreen = AppScreen.PRACTICE
                    },
                    onOpenRevision = {
                        practiceInitialTab = 2
                        currentScreen = AppScreen.PRACTICE
                    },
                    onSpeakText = { viewModel.speakText(it) }
                )
                AppScreen.COURSES -> CoursesScreen(
                    categories = viewModel.repository.getCourseCategories(),
                    onSelectCategory = { category ->
                        viewModel.startLesson(category)
                        currentScreen = AppScreen.LESSON_PLAYER
                    },
                    onViewGrammar = { unit ->
                        viewModel.startLesson(unit.id)
                        currentScreen = AppScreen.LESSON_PLAYER
                    }
                )
                AppScreen.PRACTICE -> PracticeScreen(
                    vocabularyList = vocabularyList,
                    favoritesList = favoritesList,
                    mistakesList = unresolvedMistakes,
                    aiChatMessages = aiChatMessages,
                    isAiThinking = isAiThinking,
                    searchQuery = searchQuery,
                    onSearchQueryChange = { viewModel.setSearchQuery(it) },
                    onToggleFavorite = { viewModel.toggleFavorite(it) },
                    onSpeakText = { viewModel.speakText(it) },
                    onSendAiMessage = { viewModel.sendAiMessage(it) },
                    onResolveMistake = { viewModel.resolveMistake(it) },
                    initialTab = practiceInitialTab
                )
                AppScreen.LEAGUES -> LeaguesQuestsScreen(
                    progress = userProgress,
                    onAddXp = { coroutineScope.launch { viewModel.repository.addXp(it) } }
                )
                AppScreen.PROFILE -> ProfileScreen(
                    progress = userProgress,
                    currentLanguage = currentLanguage,
                    onSwitchLanguage = { showLanguagePicker = true },
                    onRestoreHearts = { viewModel.restoreHeartsWithGems() }
                )
                else -> {}
            }
        }
    }

    if (showLanguagePicker) {
        AlertDialog(
            onDismissRequest = { showLanguagePicker = false },
            confirmButton = {
                Button(onClick = { showLanguagePicker = false }) {
                    Text("Close")
                }
            },
            title = {
                Text(
                    text = "Select Language (30+ Supported)",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(340.dp)
                ) {
                    items(SupportedLanguages.list) { lang ->
                        val isSelected = lang.code == currentLanguage.code
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    viewModel.selectLanguage(lang.code)
                                    showLanguagePicker = false
                                }
                                .testTag("lang_option_${lang.code}"),
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = if (isSelected) IndigoPrimary.copy(alpha = 0.2f) else MaterialTheme.colorScheme.surfaceVariant
                            )
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(text = lang.flagEmoji, fontSize = 22.sp)
                                Column {
                                    Text(text = lang.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                    Text(text = lang.nativeName, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }
                    }
                }
            }
        )
    }
}
