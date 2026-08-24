package com.example.ui.screens.study

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Style
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.ui.components.LumenSectionHeader
import com.example.ui.components.LumenTopBar
import com.example.ui.components.QuickActionCard
import com.example.ui.theme.LumenBlue
import com.example.ui.theme.LumenCyan
import com.example.ui.theme.LumenGold
import com.example.ui.theme.LumenIndigo
import com.example.ui.theme.LumenPurple
import com.example.ui.theme.LumenSuccess
import com.example.ui.theme.LumenViolet

@Composable
fun StudyHubScreen(
    onNavigateToHomework: () -> Unit,
    onNavigateToNotes: () -> Unit,
    onNavigateToFlashcards: () -> Unit,
    onNavigateToQuiz: () -> Unit,
    onNavigateToPlanner: () -> Unit,
    modifier: Modifier = Modifier
) {
    Scaffold(
        topBar = {
            LumenTopBar(title = "Study Hub")
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = modifier
                .fillMaxSize()
                .testTag("study_hub_content"),
            contentPadding = PaddingValues(
                top = innerPadding.calculateTopPadding() + 8.dp,
                bottom = innerPadding.calculateBottomPadding() + 16.dp,
                start = 16.dp,
                end = 16.dp
            ),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                LumenSectionHeader(
                    title = "AI Study Toolkit",
                    subtitle = "Accelerate your learning with smart AI tools"
                )
            }

            item {
                QuickActionCard(
                    title = "Homework & Doubts Solver",
                    subtitle = "Step-by-step solutions for complex math proofs, physics problems & chemistry reactions",
                    icon = Icons.Default.CameraAlt,
                    iconColor = LumenCyan,
                    gradientColors = listOf(LumenCyan, LumenBlue),
                    onClick = onNavigateToHomework,
                    testTag = "hub_action_homework"
                )
            }

            item {
                QuickActionCard(
                    title = "Lecture Notes Summarizer",
                    subtitle = "Condense long chapters into high-yield cheat sheets, definitions & key takeaways",
                    icon = Icons.Default.MenuBook,
                    iconColor = LumenGold,
                    gradientColors = listOf(LumenGold, LumenIndigo),
                    onClick = onNavigateToNotes,
                    testTag = "hub_action_notes"
                )
            }

            item {
                QuickActionCard(
                    title = "AI Flashcard Generator",
                    subtitle = "Spaced repetition flashcards generated instantly from any syllabus topic",
                    icon = Icons.Default.Style,
                    iconColor = LumenViolet,
                    gradientColors = listOf(LumenViolet, LumenPurple),
                    onClick = onNavigateToFlashcards,
                    testTag = "hub_action_flashcards"
                )
            }

            item {
                QuickActionCard(
                    title = "Interactive Quiz Generator",
                    subtitle = "Test your readiness with timed MCQs, immediate explanations & score diagnostics",
                    icon = Icons.Default.Quiz,
                    iconColor = LumenSuccess,
                    gradientColors = listOf(LumenSuccess, LumenCyan),
                    onClick = onNavigateToQuiz,
                    testTag = "hub_action_quiz"
                )
            }

            item {
                QuickActionCard(
                    title = "Smart Exam Study Planner",
                    subtitle = "Personalized daily schedule based on your target date and available study hours",
                    icon = Icons.Default.DateRange,
                    iconColor = LumenGold,
                    gradientColors = listOf(LumenGold, LumenPurple),
                    onClick = onNavigateToPlanner,
                    testTag = "hub_action_planner"
                )
            }

            item {
                Spacer(modifier = Modifier.height(8.dp))
            }
        }
    }
}
