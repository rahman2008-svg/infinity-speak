package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.MistakeEntity
import com.example.data.model.VocabularyEntity
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.IndigoPrimary
import com.example.ui.theme.VioletTertiary
import com.example.ui.viewmodel.AiChatMessage

@Composable
fun PracticeScreen(
    vocabularyList: List<VocabularyEntity>,
    favoritesList: List<VocabularyEntity>,
    mistakesList: List<MistakeEntity>,
    aiChatMessages: List<AiChatMessage>,
    isAiThinking: Boolean,
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    onToggleFavorite: (VocabularyEntity) -> Unit,
    onSpeakText: (String) -> Unit,
    onSendAiMessage: (String) -> Unit,
    onResolveMistake: (Int) -> Unit,
    initialTab: Int = 0,
    modifier: Modifier = Modifier
) {
    var selectedTab by remember { mutableIntStateOf(initialTab) }
    val tabTitles = listOf("AI Speak", "Notebook", "SRS Revision", "Listening")

    Column(modifier = modifier.fillMaxSize()) {
        TabRow(
            selectedTabIndex = selectedTab,
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            tabTitles.forEachIndexed { index, title ->
                Tab(
                    selected = selectedTab == index,
                    onClick = { selectedTab = index },
                    text = { Text(text = title, fontWeight = FontWeight.Bold) },
                    selectedContentColor = IndigoPrimary,
                    unselectedContentColor = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        when (selectedTab) {
            0 -> AiSpeakingTutorTab(
                messages = aiChatMessages,
                isThinking = isAiThinking,
                onSendMessage = onSendAiMessage,
                onSpeakText = onSpeakText
            )
            1 -> VocabularyNotebookTab(
                vocabularyList = vocabularyList,
                favoritesList = favoritesList,
                searchQuery = searchQuery,
                onSearchQueryChange = onSearchQueryChange,
                onToggleFavorite = onToggleFavorite,
                onSpeakText = onSpeakText
            )
            2 -> SmartSrsRevisionTab(
                mistakesList = mistakesList,
                onResolveMistake = onResolveMistake,
                onSpeakText = onSpeakText
            )
            else -> ListeningPracticeTab(
                vocabularyList = vocabularyList,
                onSpeakText = onSpeakText
            )
        }
    }
}

@Composable
fun AiSpeakingTutorTab(
    messages: List<AiChatMessage>,
    isThinking: Boolean,
    onSendMessage: (String) -> Unit,
    onSpeakText: (String) -> Unit
) {
    var inputText by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // Chat Header
        Surface(
            color = MaterialTheme.colorScheme.surfaceVariant,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(color = IndigoPrimary, shape = CircleShape, modifier = Modifier.size(40.dp)) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(imageVector = Icons.Default.SmartToy, contentDescription = "AI Partner", tint = Color.White)
                    }
                }
                Column {
                    Text(text = "Infinity AI Partner", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text(text = "Live speaking practice & instant translations", style = MaterialTheme.typography.bodySmall)
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Chat Messages List
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(messages) { msg ->
                val isUser = msg.sender == "user"
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start
                ) {
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (isUser) IndigoPrimary else MaterialTheme.colorScheme.surfaceVariant
                        ),
                        modifier = Modifier.widthIn(max = 280.dp)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(
                                text = msg.text,
                                style = MaterialTheme.typography.bodyMedium,
                                color = if (isUser) Color.White else MaterialTheme.colorScheme.onSurface
                            )
                            if (!isUser) {
                                Spacer(modifier = Modifier.height(6.dp))
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.clickable { onSpeakText(msg.text) }
                                ) {
                                    Icon(imageVector = Icons.Default.VolumeUp, contentDescription = "Listen", tint = IndigoPrimary, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(text = "Listen Pronunciation", style = MaterialTheme.typography.labelSmall, color = IndigoPrimary, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }
            if (isThinking) {
                item {
                    Text(
                        text = "AI Partner is thinking...",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(8.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Input Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = inputText,
                onValueChange = { inputText = it },
                placeholder = { Text("Type or speak a phrase...") },
                modifier = Modifier
                    .weight(1f)
                    .testTag("ai_chat_input"),
                shape = RoundedCornerShape(20.dp),
                singleLine = true
            )

            IconButton(
                onClick = {
                    if (inputText.isNotBlank()) {
                        onSendMessage(inputText)
                        inputText = ""
                    }
                },
                modifier = Modifier
                    .size(50.dp)
                    .background(IndigoPrimary, CircleShape)
                    .testTag("send_ai_msg_btn")
            ) {
                Icon(imageVector = Icons.Default.Send, contentDescription = "Send", tint = Color.White)
            }
        }
    }
}

@Composable
fun VocabularyNotebookTab(
    vocabularyList: List<VocabularyEntity>,
    favoritesList: List<VocabularyEntity>,
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    onToggleFavorite: (VocabularyEntity) -> Unit,
    onSpeakText: (String) -> Unit
) {
    var showFavoritesOnly by remember { mutableStateOf(false) }
    val displayList = if (showFavoritesOnly) favoritesList else vocabularyList

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        OutlinedTextField(
            value = searchQuery,
            onValueChange = onSearchQueryChange,
            placeholder = { Text("Search 1,500,000+ vocabulary words...") },
            leadingIcon = { Icon(imageVector = Icons.Default.Search, contentDescription = "Search") },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            singleLine = true
        )

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            FilterChip(
                selected = showFavoritesOnly,
                onClick = { showFavoritesOnly = !showFavoritesOnly },
                label = { Text(if (showFavoritesOnly) "⭐ Favorites (${favoritesList.size})" else "All Words (${vocabularyList.size})") }
            )
            Text(
                text = "${displayList.size} Words",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(displayList, key = { it.id }) { item ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = CardDefaults.outlinedCardBorder()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(text = item.word, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                Text(text = "[${item.phonetic}]", style = MaterialTheme.typography.bodySmall, color = IndigoPrimary)
                            }
                            Text(text = item.translation, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(text = item.exampleSentence, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.outline)
                        }

                        Row {
                            IconButton(onClick = { onSpeakText(item.word) }) {
                                Icon(imageVector = Icons.Default.VolumeUp, contentDescription = "Listen", tint = IndigoPrimary)
                            }
                            IconButton(onClick = { onToggleFavorite(item) }) {
                                Icon(
                                    imageVector = if (item.isFavorite) Icons.Default.Star else Icons.Default.StarBorder,
                                    contentDescription = "Favorite",
                                    tint = if (item.isFavorite) Color(0xFFFFB300) else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SmartSrsRevisionTab(
    mistakesList: List<MistakeEntity>,
    onResolveMistake: (Int) -> Unit,
    onSpeakText: (String) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Surface(
            color = VioletTertiary.copy(alpha = 0.12f),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(imageVector = Icons.Default.Psychology, contentDescription = "SRS", tint = VioletTertiary)
                Column {
                    Text(text = "Spaced Repetition System (SRS)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text(text = "Reviewing past mistakes ensures 95%+ long-term retention.", style = MaterialTheme.typography.bodySmall)
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        if (mistakesList.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(imageVector = Icons.Default.CheckCircle, contentDescription = "Clean", tint = EmeraldSuccess, modifier = Modifier.size(64.dp))
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(text = "No pending mistake cards!", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text(text = "Great job! Keep completing lessons to track new learning gaps.", style = MaterialTheme.typography.bodySmall)
                }
            }
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                items(mistakesList, key = { it.id }) { mistake ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = CardDefaults.outlinedCardBorder()
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text(text = mistake.question, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(text = "Your Answer: ${mistake.userAnswer}", style = MaterialTheme.typography.bodySmall, color = Color.Red)
                            Text(text = "Correct Answer: ${mistake.correctAnswer}", style = MaterialTheme.typography.bodySmall, color = EmeraldSuccess, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.height(8.dp))
                            Button(
                                onClick = { onResolveMistake(mistake.id) },
                                colors = ButtonDefaults.buttonColors(containerColor = EmeraldSuccess),
                                modifier = Modifier.align(Alignment.End)
                            ) {
                                Text("Mark Mastered")
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ListeningPracticeTab(
    vocabularyList: List<VocabularyEntity>,
    onSpeakText: (String) -> Unit
) {
    var currentIndex by remember { mutableIntStateOf(0) }
    val currentWord = vocabularyList.getOrNull(currentIndex)
    var selectedOption by remember { mutableStateOf<String?>(null) }
    var isChecked by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(text = "Audio Comprehension", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        Text(text = "Listen carefully and choose the matching translation", style = MaterialTheme.typography.bodySmall)

        Spacer(modifier = Modifier.height(24.dp))

        // Big Audio Speaker Button
        IconButton(
            onClick = { currentWord?.let { onSpeakText(it.word) } },
            modifier = Modifier
                .size(90.dp)
                .background(IndigoPrimary, CircleShape)
        ) {
            Icon(imageVector = Icons.Default.VolumeUp, contentDescription = "Play Audio", tint = Color.White, modifier = Modifier.size(44.dp))
        }

        Spacer(modifier = Modifier.height(24.dp))

        currentWord?.let { word ->
            val options = remember(word) {
                (vocabularyList.map { it.translation }.filter { it != word.translation }.take(3) + word.translation).shuffled()
            }

            options.forEach { option ->
                OutlinedButton(
                    onClick = {
                        if (!isChecked) selectedOption = option
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = when {
                            isChecked && option == word.translation -> EmeraldSuccess.copy(alpha = 0.2f)
                            isChecked && selectedOption == option -> Color.Red.copy(alpha = 0.2f)
                            selectedOption == option -> IndigoPrimary.copy(alpha = 0.15f)
                            else -> MaterialTheme.colorScheme.surface
                        }
                    )
                ) {
                    Text(text = option, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = {
                    if (!isChecked) {
                        isChecked = true
                    } else {
                        isChecked = false
                        selectedOption = null
                        if (vocabularyList.isNotEmpty()) {
                            currentIndex = (currentIndex + 1) % vocabularyList.size
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = IndigoPrimary)
            ) {
                Text(text = if (!isChecked) "Check Answer" else "Next Word")
            }
        }
    }
}
