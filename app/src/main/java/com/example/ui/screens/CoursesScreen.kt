package com.example.ui.screens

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
import com.example.data.model.CategoryUnit
import com.example.data.model.GrammarRule
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.IndigoPrimary

@Composable
fun CoursesScreen(
    categories: List<CategoryUnit>,
    onSelectCategory: (String) -> Unit,
    onViewGrammar: (CategoryUnit) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedLevelTab by remember { mutableStateOf("All") }
    val levelTabs = listOf("All", "Beginner", "Intermediate", "Advanced")

    val filteredCategories = remember(selectedLevelTab, categories) {
        if (selectedLevelTab == "All") categories else categories.filter { it.level == selectedLevelTab }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(top = 16.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Title Header
        item {
            Text(
                text = "Course Syllabus & Roadmap",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.ExtraBold
            )
            Text(
                text = "Structured paths from Alphabet to Advanced Conversation",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        // Level Filter Tabs Row
        item {
            ScrollableTabRow(
                selectedTabIndex = levelTabs.indexOf(selectedLevelTab),
                edgePadding = 0.dp,
                containerColor = Color.Transparent,
                divider = {}
            ) {
                levelTabs.forEach { level ->
                    Tab(
                        selected = selectedLevelTab == level,
                        onClick = { selectedLevelTab = level },
                        text = {
                            Text(
                                text = level,
                                fontWeight = if (selectedLevelTab == level) FontWeight.Bold else FontWeight.Normal
                            )
                        }
                    )
                }
            }
        }

        // Category Units List
        items(filteredCategories, key = { it.id }) { unit ->
            CategoryUnitCard(
                unit = unit,
                onStartLesson = { onSelectCategory(unit.id) },
                onViewGrammar = { onViewGrammar(unit) }
            )
        }
    }
}

@Composable
fun CategoryUnitCard(
    unit: CategoryUnit,
    onStartLesson: () -> Unit,
    onViewGrammar: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("course_unit_card_${unit.id}"),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = CardDefaults.outlinedCardBorder()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        shape = CircleShape,
                        modifier = Modifier.size(48.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(text = unit.iconEmoji, fontSize = 24.sp)
                        }
                    }
                    Column {
                        Text(
                            text = unit.name,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "${unit.level} • ${unit.completedLessons}/${unit.totalLessons} Lessons",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                IconButton(onClick = onViewGrammar) {
                    Icon(imageVector = Icons.Default.MenuBook, contentDescription = "Grammar Rules", tint = IndigoPrimary)
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = unit.description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                LinearProgressIndicator(
                    progress = { if (unit.totalLessons > 0) unit.completedLessons.toFloat() / unit.totalLessons.toFloat() else 0f },
                    modifier = Modifier
                        .weight(1f)
                        .height(8.dp)
                        .clip(RoundedCornerShape(4.dp)),
                    color = EmeraldSuccess,
                    trackColor = MaterialTheme.colorScheme.surfaceVariant
                )
                Spacer(modifier = Modifier.width(12.dp))
                Button(
                    onClick = onStartLesson,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = IndigoPrimary)
                ) {
                    Text(text = "Start Unit")
                }
            }
        }
    }
}
