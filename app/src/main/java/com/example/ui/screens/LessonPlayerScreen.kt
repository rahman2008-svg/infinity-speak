package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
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
import com.example.data.model.QuestionType
import com.example.ui.theme.AmberGold
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.IndigoPrimary
import com.example.ui.theme.RoseHearts
import com.example.ui.viewmodel.LessonState

@Composable
fun LessonPlayerScreen(
    lessonState: LessonState,
    onSelectAnswer: (String) -> Unit,
    onCheckAnswer: () -> Unit,
    onNextStep: () -> Unit,
    onCloseLesson: () -> Unit,
    onSpeakText: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    if (lessonState.isLessonCompleted) {
        LessonCompletedCelebrationScreen(
            scoreXp = lessonState.scoreXp,
            mistakesCount = lessonState.mistakesCount,
            onClose = onCloseLesson
        )
        return
    }

    val currentStep = lessonState.steps.getOrNull(lessonState.currentIndex) ?: return
    val question = currentStep.question
    val progressFraction = (lessonState.currentIndex.toFloat() + 1f) / lessonState.steps.size.toFloat()

    Scaffold(
        topBar = {
            Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onCloseLesson) {
                        Icon(imageVector = Icons.Default.Close, contentDescription = "Close Lesson")
                    }
                    LinearProgressIndicator(
                        progress = { progressFraction },
                        modifier = Modifier
                            .weight(1f)
                            .padding(horizontal = 12.dp)
                            .height(10.dp)
                            .clip(RoundedCornerShape(5.dp)),
                        color = EmeraldSuccess,
                        trackColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                    Text(
                        text = "${lessonState.currentIndex + 1}/${lessonState.steps.size}",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        },
        bottomBar = {
            Surface(
                color = when {
                    !lessonState.isAnswerChecked -> MaterialTheme.colorScheme.surface
                    lessonState.isAnswerCorrect -> EmeraldSuccess.copy(alpha = 0.15f)
                    else -> RoseHearts.copy(alpha = 0.15f)
                },
                tonalElevation = 8.dp
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                ) {
                    if (lessonState.isAnswerChecked) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = if (lessonState.isAnswerCorrect) Icons.Default.CheckCircle else Icons.Default.Cancel,
                                contentDescription = "Result",
                                tint = if (lessonState.isAnswerCorrect) EmeraldSuccess else RoseHearts,
                                modifier = Modifier.size(32.dp)
                            )
                            Column {
                                Text(
                                    text = if (lessonState.isAnswerCorrect) "Excellent!" else "Not quite right",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = if (lessonState.isAnswerCorrect) EmeraldSuccess else RoseHearts
                                )
                                Text(
                                    text = question.explanation.ifBlank { "Correct answer: ${question.correctAnswer}" },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                    }

                    Button(
                        onClick = {
                            if (!lessonState.isAnswerChecked) {
                                onCheckAnswer()
                            } else {
                                onNextStep()
                            }
                        },
                        enabled = lessonState.selectedAnswer != null || question.type == QuestionType.SPEAK_PRACTICE || lessonState.isAnswerChecked,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                            .testTag("lesson_action_btn"),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (lessonState.isAnswerChecked && !lessonState.isAnswerCorrect) RoseHearts else EmeraldSuccess
                        )
                    ) {
                        Text(
                            text = if (!lessonState.isAnswerChecked) "CHECK ANSWER" else "CONTINUE",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                }
            }
        }
    ) { paddingValues ->
        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Target Word Card with TTS
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(text = "NEW CONCEPT", style = MaterialTheme.typography.labelSmall, color = IndigoPrimary, fontWeight = FontWeight.Bold)
                        Text(text = currentStep.targetWord, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.ExtraBold)
                        Text(text = "[${currentStep.phonetic}]", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    IconButton(
                        onClick = { onSpeakText(currentStep.targetWord) },
                        modifier = Modifier
                            .size(52.dp)
                            .background(IndigoPrimary, CircleShape)
                    ) {
                        Icon(imageVector = Icons.Default.VolumeUp, contentDescription = "Listen", tint = Color.White)
                    }
                }
            }

            // Question Header
            Text(
                text = question.questionText,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )

            // Options / Interactive Question Area
            when (question.type) {
                QuestionType.SPEAK_PRACTICE -> {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        IconButton(
                            onClick = {
                                onSpeakText(question.audioText ?: currentStep.targetWord)
                                onSelectAnswer(question.correctAnswer)
                            },
                            modifier = Modifier
                                .size(80.dp)
                                .background(IndigoPrimary, CircleShape)
                        ) {
                            Icon(imageVector = Icons.Default.Mic, contentDescription = "Speak", tint = Color.White, modifier = Modifier.size(40.dp))
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(text = "Tap mic to speak '${question.correctAnswer}'", style = MaterialTheme.typography.bodySmall)
                    }
                }
                QuestionType.ARRANGE_SENTENCE -> {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        val selectedTokens = remember { mutableStateListOf<String>() }
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 60.dp),
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant
                        ) {
                            Row(modifier = Modifier.padding(10.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                selectedTokens.forEach { token ->
                                    AssistChip(
                                        onClick = {
                                            selectedTokens.remove(token)
                                            onSelectAnswer(selectedTokens.joinToString(" "))
                                        },
                                        label = { Text(token) }
                                    )
                                }
                            }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            question.sentenceTokens.forEach { token ->
                                FilterChip(
                                    selected = selectedTokens.contains(token),
                                    onClick = {
                                        if (!selectedTokens.contains(token)) {
                                            selectedTokens.add(token)
                                            onSelectAnswer(selectedTokens.joinToString(" "))
                                        }
                                    },
                                    label = { Text(token) }
                                )
                            }
                        }
                    }
                }
                else -> {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        question.options.forEach { option ->
                            val isSelected = lessonState.selectedAnswer == option
                            OutlinedButton(
                                onClick = { onSelectAnswer(option) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(56.dp)
                                    .testTag("lesson_option_${option.replace(" ", "_")}"),
                                shape = RoundedCornerShape(16.dp),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    containerColor = if (isSelected) IndigoPrimary.copy(alpha = 0.15f) else MaterialTheme.colorScheme.surface
                                ),
                                border = ButtonDefaults.outlinedButtonBorder().copy(
                                    brush = androidx.compose.ui.graphics.SolidColor(if (isSelected) IndigoPrimary else MaterialTheme.colorScheme.outline)
                                )
                            ) {
                                Text(
                                    text = option,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    color = if (isSelected) IndigoPrimary else MaterialTheme.colorScheme.onSurface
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
fun LessonCompletedCelebrationScreen(
    scoreXp: Int,
    mistakesCount: Int,
    onClose: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(IndigoPrimary)
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(text = "🎉", fontSize = 72.sp)
            Text(text = "Lesson Complete!", style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.ExtraBold, color = Color.White)
            Text(text = "You earned +$scoreXp XP and strengthened your memory!", style = MaterialTheme.typography.bodyLarge, color = Color.White.copy(alpha = 0.9f))

            Spacer(modifier = Modifier.height(20.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                Surface(color = Color.White.copy(alpha = 0.2f), shape = RoundedCornerShape(16.dp)) {
                    Column(modifier = Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(text = "+$scoreXp XP", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = AmberGold)
                        Text(text = "TOTAL XP", style = MaterialTheme.typography.labelSmall, color = Color.White)
                    }
                }
                Surface(color = Color.White.copy(alpha = 0.2f), shape = RoundedCornerShape(16.dp)) {
                    Column(modifier = Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(text = if (mistakesCount == 0) "100%" else "${100 - (mistakesCount * 10)}%", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = EmeraldSuccess)
                        Text(text = "ACCURACY", style = MaterialTheme.typography.labelSmall, color = Color.White)
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = onClose,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .testTag("celebration_continue_btn"),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = EmeraldSuccess)
            ) {
                Text(text = "CONTINUE LEARNING", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = Color.White)
            }
        }
    }
}
