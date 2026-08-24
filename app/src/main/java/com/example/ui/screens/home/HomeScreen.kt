package com.example.ui.screens.home

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Style
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.ui.components.LumenOrb
import com.example.ui.components.LumenSectionHeader
import com.example.ui.components.QuickActionCard
import com.example.ui.components.StatPill
import com.example.ui.theme.LumenBlue
import com.example.ui.theme.LumenCyan
import com.example.ui.theme.LumenGold
import com.example.ui.theme.LumenIndigo
import com.example.ui.theme.LumenPurple
import com.example.ui.theme.LumenSuccess
import com.example.ui.theme.LumenViolet

@Composable
fun HomeScreen(
    viewModel: HomeViewModel,
    onNavigateToChat: () -> Unit,
    onNavigateToHomework: () -> Unit,
    onNavigateToNotes: () -> Unit,
    onNavigateToFlashcards: () -> Unit,
    onNavigateToQuiz: () -> Unit,
    onNavigateToPlanner: () -> Unit,
    onNavigateToVoice: () -> Unit,
    modifier: Modifier = Modifier
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("home_screen_content"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Hero Card with Luminous Branding
        item {
            HeroBanner(
                userName = state.profile.name,
                streak = state.profile.streakDays,
                onAskLumenClick = onNavigateToChat,
                onVoiceClick = onNavigateToVoice
            )
        }

        // Stats Row
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                StatPill(
                    label = "Day Streak",
                    value = "${state.profile.streakDays}🔥",
                    icon = Icons.Default.Bolt,
                    iconTint = LumenGold,
                    modifier = Modifier.weight(1f)
                )
                StatPill(
                    label = "Summaries",
                    value = "${state.profile.totalNotesSummarized}",
                    icon = Icons.Default.MenuBook,
                    iconTint = LumenCyan,
                    modifier = Modifier.weight(1f)
                )
                StatPill(
                    label = "Quizzes",
                    value = "${state.profile.totalQuizzesCompleted}",
                    icon = Icons.Default.Quiz,
                    iconTint = LumenPurple,
                    modifier = Modifier.weight(1f)
                )
                StatPill(
                    label = "Mastered",
                    value = "${state.profile.totalCardsMastered}",
                    icon = Icons.Default.Style,
                    iconTint = LumenSuccess,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Daily Motivation Tip from Lumen
        item {
            DailyTipCard(tip = state.dailyTip)
        }

        // Section: Study Power Tools
        item {
            LumenSectionHeader(
                title = "Study Power Tools",
                subtitle = "Choose what you want to conquer today"
            )
        }

        item {
            QuickActionCard(
                title = "Homework & Doubts Solver",
                subtitle = "Snap a photo or type tricky math/science questions for step-by-step logic",
                icon = Icons.Default.CameraAlt,
                iconColor = LumenCyan,
                gradientColors = listOf(LumenCyan, LumenBlue),
                onClick = onNavigateToHomework,
                testTag = "action_homework_solver"
            )
        }

        item {
            QuickActionCard(
                title = "Lecture Notes Summarizer",
                subtitle = "Turn dense textbook pages into crystal-clear cheat sheets & key definitions",
                icon = Icons.Default.MenuBook,
                iconColor = LumenGold,
                gradientColors = listOf(LumenGold, LumenIndigo),
                onClick = onNavigateToNotes,
                testTag = "action_notes_summarizer"
            )
        }

        item {
            QuickActionCard(
                title = "AI Flashcard Generator",
                subtitle = "Turn chapters into high-yield memory flashcards with spaced repetition",
                icon = Icons.Default.Style,
                iconColor = LumenViolet,
                gradientColors = listOf(LumenViolet, LumenPurple),
                onClick = onNavigateToFlashcards,
                testTag = "action_flashcards"
            )
        }

        item {
            QuickActionCard(
                title = "Interactive Quiz Generator",
                subtitle = "Test your grasp with instant MCQs, score reports, and answer breakdowns",
                icon = Icons.Default.Quiz,
                iconColor = LumenSuccess,
                gradientColors = listOf(LumenSuccess, LumenCyan),
                onClick = onNavigateToQuiz,
                testTag = "action_quiz_generator"
            )
        }

        item {
            QuickActionCard(
                title = "Smart Exam Study Planner",
                subtitle = "Get a realistic daily timetable tailored to your syllabus and weak spots",
                icon = Icons.Default.DateRange,
                iconColor = LumenGold,
                gradientColors = listOf(LumenGold, LumenPurple),
                onClick = onNavigateToPlanner,
                testTag = "action_study_planner"
            )
        }

        // Developer & App Identity Badge
        item {
            DeveloperBadge()
        }

        item {
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun HeroBanner(
    userName: String,
    streak: Int,
    onAskLumenClick: () -> Unit,
    onVoiceClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("hero_banner_card"),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        ),
        border = BorderStroke(
            1.5.dp,
            Brush.linearGradient(
                colors = listOf(LumenGold.copy(alpha = 0.6f), LumenCyan.copy(alpha = 0.4f))
            )
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            LumenGold.copy(alpha = 0.08f),
                            LumenIndigo.copy(alpha = 0.15f)
                        )
                    )
                )
                .padding(20.dp)
        ) {
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "LUMEN",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontWeight = FontWeight.Black,
                                    letterSpacing = 2.sp,
                                    color = LumenGold
                                )
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = LumenGold.copy(alpha = 0.2f)
                            ) {
                                Text(
                                    text = "AI",
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        color = LumenGold,
                                        fontWeight = FontWeight.Bold
                                    )
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Hello, $userName 👋",
                            style = MaterialTheme.typography.headlineMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        )
                    }

                    Box(
                        modifier = Modifier
                            .size(56.dp)
                            .clickable { onVoiceClick() },
                        contentAlignment = Alignment.Center
                    ) {
                        LumenOrb(size = 56.dp)
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = "Ready to learn smarter today? Ask me any doubt in English, Hindi, or Hinglish.",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                )

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { onAskLumenClick() }
                            .testTag("hero_chat_button"),
                        color = LumenGold,
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(vertical = 12.dp, horizontal = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Chat,
                                contentDescription = null,
                                tint = Color.Black,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Ask Lumen",
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = Color.Black
                                )
                            )
                        }
                    }

                    Surface(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { onVoiceClick() }
                            .testTag("hero_voice_button"),
                        color = MaterialTheme.colorScheme.surface,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, LumenCyan.copy(alpha = 0.5f))
                    ) {
                        Row(
                            modifier = Modifier.padding(vertical = 12.dp, horizontal = 14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.AutoAwesome,
                                contentDescription = null,
                                tint = LumenCyan,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Voice Mode",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontWeight = FontWeight.SemiBold,
                                    color = LumenCyan
                                )
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DailyTipCard(tip: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f)
        ),
        border = BorderStroke(1.dp, LumenIndigo.copy(alpha = 0.3f))
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(LumenIndigo.copy(alpha = 0.2f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.AutoAwesome,
                    contentDescription = null,
                    tint = LumenIndigo,
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(
                    text = "Lumen's Study Spark",
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = LumenIndigo
                    )
                )
                Text(
                    text = tip,
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                )
            }
        }
    }
}

@Composable
private fun DeveloperBadge() {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 8.dp),
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = Icons.Default.WorkspacePremium,
                contentDescription = null,
                tint = LumenGold,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "Lumen • Learn Smarter, Every Day • Developed by Rauf",
                style = MaterialTheme.typography.bodySmall.copy(
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            )
        }
    }
}
