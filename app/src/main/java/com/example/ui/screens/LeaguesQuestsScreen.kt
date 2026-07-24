package com.example.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.ProgressEntity
import com.example.ui.theme.AmberGold
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.IndigoPrimary

data class QuestItem(
    val title: String,
    val description: String,
    val progress: Float,
    val xpReward: Int,
    val isClaimed: Boolean
)

data class LeaderboardUser(
    val rank: Int,
    val name: String,
    val xp: Int,
    val isCurrentUser: Boolean = false
)

@Composable
fun LeaguesQuestsScreen(
    progress: ProgressEntity,
    onAddXp: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("🏆 League", "🎯 Daily Quests", "🏅 Badges")

    val leaderboard = remember(progress.xp) {
        listOf(
            LeaderboardUser(1, "Sofia Rossi 🇪🇸", 4500),
            LeaderboardUser(2, "Kenji Sato 🇯🇵", 3800),
            LeaderboardUser(3, "Rahim Ahmed 🇧🇩", 3100),
            LeaderboardUser(4, progress.userName + " (You)", progress.xp, isCurrentUser = true),
            LeaderboardUser(5, "Elena Rostova 🇷🇺", 1200),
            LeaderboardUser(6, "Pierre Dubois 🇫🇷", 950)
        ).sortedByDescending { it.xp }.mapIndexed { index, user -> user.copy(rank = index + 1) }
    }

    Column(modifier = modifier.fillMaxSize()) {
        TabRow(selectedTabIndex = selectedTab, containerColor = MaterialTheme.colorScheme.surface) {
            tabs.forEachIndexed { index, title ->
                Tab(
                    selected = selectedTab == index,
                    onClick = { selectedTab = index },
                    text = { Text(text = title, fontWeight = FontWeight.Bold) }
                )
            }
        }

        when (selectedTab) {
            0 -> LeagueTab(progress = progress, leaderboard = leaderboard)
            1 -> DailyQuestsTab(progress = progress, onAddXp = onAddXp)
            else -> BadgesTab(progress = progress)
        }
    }
}

@Composable
fun LeagueTab(progress: ProgressEntity, leaderboard: List<LeaderboardUser>) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = IndigoPrimary),
                shape = RoundedCornerShape(20.dp)
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Icon(imageVector = Icons.Default.EmojiEvents, contentDescription = "League", tint = AmberGold, modifier = Modifier.size(36.dp))
                        Column {
                            Text(text = "${progress.currentLeague} League", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = Color.White)
                            Text(text = "Top 3 advance to Silver League next week!", style = MaterialTheme.typography.bodySmall, color = Color.White.copy(alpha = 0.8f))
                        }
                    }
                }
            }
        }

        items(leaderboard) { user ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (user.isCurrentUser) MaterialTheme.colorScheme.surfaceVariant else MaterialTheme.colorScheme.surface
                ),
                border = CardDefaults.outlinedCardBorder()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text(
                            text = "#${user.rank}",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = when (user.rank) {
                                1 -> AmberGold
                                2 -> Color.Gray
                                3 -> Color(0xFFCD7F32)
                                else -> MaterialTheme.colorScheme.onSurfaceVariant
                            }
                        )
                        Text(text = user.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                    }
                    Text(text = "${user.xp} XP", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = IndigoPrimary)
                }
            }
        }
    }
}

@Composable
fun DailyQuestsTab(progress: ProgressEntity, onAddXp: (Int) -> Unit) {
    val quests = listOf(
        QuestItem("Complete 2 Lessons", "Finish any 2 category units", 0.8f, 50, false),
        QuestItem("Earn 50 XP", "Gain 50 XP today", (progress.todayXp.toFloat() / 50f).coerceIn(0f, 1f), 30, false),
        QuestItem("Speak with AI Partner", "Send at least 3 messages in AI Speak", 1.0f, 40, true),
        QuestItem("Maintain 3-Day Streak", "Log in and learn 3 days in a row", (progress.streakDays.toFloat() / 3f).coerceIn(0f, 1f), 60, false)
    )

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(quests) { quest ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = CardDefaults.outlinedCardBorder()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(text = quest.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text(text = quest.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Text(text = "+${quest.xpReward} XP", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = AmberGold)
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    LinearProgressIndicator(
                        progress = { quest.progress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(4.dp)),
                        color = EmeraldSuccess,
                        trackColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
fun BadgesTab(progress: ProgressEntity) {
    val badges = listOf(
        Triple("🔥 Streak Master", "Maintained a 3-day learning streak", true),
        Triple("🌟 Polyglot Starter", "Explored 3 different languages", true),
        Triple("🗣️ AI Conversationalist", "Practiced 10 turns with AI Partner", true),
        Triple("🎯 Perfect Quiz", "Scored 100% accuracy in a unit", false),
        Triple("👑 Legend League", "Reach the top Diamond/Legend League", false)
    )

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(badges) { (title, desc, isUnlocked) ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (isUnlocked) MaterialTheme.colorScheme.surface else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                ),
                border = CardDefaults.outlinedCardBorder()
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(
                        imageVector = if (isUnlocked) Icons.Default.Verified else Icons.Default.Lock,
                        contentDescription = "Badge",
                        tint = if (isUnlocked) AmberGold else Color.Gray,
                        modifier = Modifier.size(36.dp)
                    )
                    Column {
                        Text(text = title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text(text = desc, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
    }
}
