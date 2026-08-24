package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.navigation.Screen
import com.example.ui.components.LumenBottomBar
import com.example.ui.screens.chat.ChatScreen
import com.example.ui.screens.chat.ChatViewModel
import com.example.ui.screens.flashcards.FlashcardsScreen
import com.example.ui.screens.flashcards.FlashcardsViewModel
import com.example.ui.screens.home.HomeScreen
import com.example.ui.screens.home.HomeViewModel
import com.example.ui.screens.homework.HomeworkScreen
import com.example.ui.screens.homework.HomeworkViewModel
import com.example.ui.screens.library.LibraryScreen
import com.example.ui.screens.library.LibraryViewModel
import com.example.ui.screens.notes.NotesScreen
import com.example.ui.screens.notes.NotesViewModel
import com.example.ui.screens.planner.PlannerScreen
import com.example.ui.screens.planner.PlannerViewModel
import com.example.ui.screens.profile.ProfileScreen
import com.example.ui.screens.profile.ProfileViewModel
import com.example.ui.screens.progress.ProgressScreen
import com.example.ui.screens.progress.ProgressViewModel
import com.example.ui.screens.quiz.QuizScreen
import com.example.ui.screens.quiz.QuizViewModel
import com.example.ui.screens.study.StudyHubScreen
import com.example.ui.screens.voice.VoiceDialog
import com.example.ui.theme.LumenTheme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val app = application as LumenApplication
        val container = app.container

        setContent {
            LumenTheme {
                val navController = rememberNavController()
                var isVoiceDialogOpen by remember { mutableStateOf(false) }

                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    bottomBar = {
                        LumenBottomBar(navController = navController)
                    }
                ) { innerPadding ->
                    NavHost(
                        navController = navController,
                        startDestination = Screen.Home.route,
                        modifier = Modifier.padding(innerPadding)
                    ) {
                        // Home Screen
                        composable(Screen.Home.route) {
                            val homeVm: HomeViewModel = viewModel(
                                factory = HomeViewModel.provideFactory(container.studyRepository)
                            )
                            HomeScreen(
                                viewModel = homeVm,
                                onNavigateToChat = { navController.navigate(Screen.AskLumen.route) },
                                onNavigateToHomework = { navController.navigate(Screen.HomeworkHelp.route) },
                                onNavigateToNotes = { navController.navigate(Screen.NotesSummarizer.route) },
                                onNavigateToFlashcards = { navController.navigate(Screen.Flashcards.route) },
                                onNavigateToQuiz = { navController.navigate(Screen.QuizGenerator.route) },
                                onNavigateToPlanner = { navController.navigate(Screen.StudyPlanner.route) },
                                onNavigateToVoice = { isVoiceDialogOpen = true }
                            )
                        }

                        // Ask Lumen (Chat)
                        composable(Screen.AskLumen.route) {
                            val chatVm: ChatViewModel = viewModel(
                                factory = ChatViewModel.provideFactory(
                                    container.aiRepository,
                                    container.chatRepository
                                )
                            )
                            ChatScreen(
                                viewModel = chatVm,
                                onVoiceClick = { isVoiceDialogOpen = true },
                                onSpeakMessage = { text ->
                                    container.voiceRepository.speak(text)
                                }
                            )
                        }

                        // Study Hub
                        composable(Screen.Study.route) {
                            StudyHubScreen(
                                onNavigateToHomework = { navController.navigate(Screen.HomeworkHelp.route) },
                                onNavigateToNotes = { navController.navigate(Screen.NotesSummarizer.route) },
                                onNavigateToFlashcards = { navController.navigate(Screen.Flashcards.route) },
                                onNavigateToQuiz = { navController.navigate(Screen.QuizGenerator.route) },
                                onNavigateToPlanner = { navController.navigate(Screen.StudyPlanner.route) }
                            )
                        }

                        // Library
                        composable(Screen.Library.route) {
                            val libraryVm: LibraryViewModel = viewModel(
                                factory = LibraryViewModel.provideFactory(container.studyRepository)
                            )
                            LibraryScreen(
                                viewModel = libraryVm,
                                onNavigateToFlashcards = { navController.navigate(Screen.Flashcards.route) },
                                onNavigateToQuiz = { navController.navigate(Screen.QuizGenerator.route) },
                                onNavigateToPlanner = { navController.navigate(Screen.StudyPlanner.route) }
                            )
                        }

                        // Progress
                        composable(Screen.Progress.route) {
                            val progressVm: ProgressViewModel = viewModel(
                                factory = ProgressViewModel.provideFactory(container.studyRepository)
                            )
                            ProgressScreen(viewModel = progressVm)
                        }

                        // Profile
                        composable(Screen.Profile.route) {
                            val profileVm: ProfileViewModel = viewModel(
                                factory = ProfileViewModel.provideFactory(container.studyRepository)
                            )
                            ProfileScreen(viewModel = profileVm)
                        }

                        // Homework Solver
                        composable(Screen.HomeworkHelp.route) {
                            val homeworkVm: HomeworkViewModel = viewModel(
                                factory = HomeworkViewModel.provideFactory(
                                    container.aiRepository,
                                    container.studyRepository
                                )
                            )
                            HomeworkScreen(
                                viewModel = homeworkVm,
                                onNavigateBack = { navController.popBackStack() }
                            )
                        }

                        // Notes Summarizer
                        composable(Screen.NotesSummarizer.route) {
                            val notesVm: NotesViewModel = viewModel(
                                factory = NotesViewModel.provideFactory(
                                    container.aiRepository,
                                    container.studyRepository
                                )
                            )
                            NotesScreen(
                                viewModel = notesVm,
                                onNavigateBack = { navController.popBackStack() }
                            )
                        }

                        // Flashcards
                        composable(Screen.Flashcards.route) {
                            val flashcardsVm: FlashcardsViewModel = viewModel(
                                factory = FlashcardsViewModel.provideFactory(
                                    container.aiRepository,
                                    container.studyRepository
                                )
                            )
                            FlashcardsScreen(
                                viewModel = flashcardsVm,
                                onNavigateBack = { navController.popBackStack() }
                            )
                        }

                        // Quiz Generator
                        composable(Screen.QuizGenerator.route) {
                            val quizVm: QuizViewModel = viewModel(
                                factory = QuizViewModel.provideFactory(
                                    container.aiRepository,
                                    container.studyRepository
                                )
                            )
                            QuizScreen(
                                viewModel = quizVm,
                                onNavigateBack = { navController.popBackStack() }
                            )
                        }

                        // Study Planner
                        composable(Screen.StudyPlanner.route) {
                            val plannerVm: PlannerViewModel = viewModel(
                                factory = PlannerViewModel.provideFactory(
                                    container.aiRepository,
                                    container.studyRepository
                                )
                            )
                            PlannerScreen(
                                viewModel = plannerVm,
                                onNavigateBack = { navController.popBackStack() }
                            )
                        }
                    }

                    if (isVoiceDialogOpen) {
                        VoiceDialog(
                            voiceRepository = container.voiceRepository,
                            aiRepository = container.aiRepository,
                            onDismiss = { isVoiceDialogOpen = false }
                        )
                    }
                }
            }
        }
    }
}
