package com.example.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.ChatBubble
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.ui.graphics.vector.ImageVector

sealed class Screen(val route: String, val title: String, val icon: ImageVector? = null) {
    // Bottom Nav items
    data object Home : Screen("home", "Home", Icons.Default.Home)
    data object AskLumen : Screen("ask_lumen", "Ask Lumen", Icons.Default.ChatBubble)
    data object Study : Screen("study_hub", "Study", Icons.Default.AutoAwesome)
    data object Library : Screen("library", "Library", Icons.Default.Book)
    data object Progress : Screen("progress", "Progress", Icons.Default.TrendingUp)
    data object Profile : Screen("profile", "Profile", Icons.Default.Person)

    // Feature destinations
    data object HomeworkHelp : Screen("homework_help", "Homework Help")
    data object NotesSummarizer : Screen("notes_summarizer", "Notes Summarizer")
    data object Flashcards : Screen("flashcards", "Flashcards")
    data object FlashcardReview : Screen("flashcard_review/{deckId}", "Review Deck") {
        fun createRoute(deckId: Long) = "flashcard_review/$deckId"
    }
    data object QuizGenerator : Screen("quiz_generator", "Quiz Generator")
    data object StudyPlanner : Screen("study_planner", "Study Planner")
}

val BottomNavScreens = listOf(
    Screen.Home,
    Screen.AskLumen,
    Screen.Study,
    Screen.Library,
    Screen.Progress,
    Screen.Profile
)
