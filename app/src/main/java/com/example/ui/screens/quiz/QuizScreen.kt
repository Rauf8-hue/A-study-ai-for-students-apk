package com.example.ui.screens.quiz

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Help
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Style
import androidx.compose.material.icons.filled.Timeline
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.domain.models.QuizQuestion
import com.example.domain.models.StudyCurriculum
import com.example.ui.components.LumenLoadingCard
import com.example.ui.components.LumenTopBar
import com.example.ui.components.MarkdownText
import com.example.ui.sound.LumenSoundSystem
import com.example.ui.sound.SoundType
import com.example.ui.theme.LumenCyan
import com.example.ui.theme.LumenError
import com.example.ui.theme.LumenGold
import com.example.ui.theme.LumenIndigo
import com.example.ui.theme.LumenPurple
import com.example.ui.theme.LumenSuccess

@Composable
fun QuizScreen(
    viewModel: QuizViewModel,
    soundSystem: LumenSoundSystem,
    onNavigateBack: () -> Unit,
    onNavigateToFlashcards: () -> Unit = {},
    onNavigateToPlanner: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val difficulties = listOf("Easy", "Medium", "Hard", "Exam Level")
    val questionCounts = listOf(3, 5, 8, 10)

    Scaffold(
        topBar = {
            LumenTopBar(
                title = if (state.activeQuestions.isNotEmpty() && !state.isQuizFinished)
                    "Question ${state.currentQuestionIndex + 1}/${state.activeQuestions.size}"
                else if (state.isQuizFinished)
                    "Quiz Performance"
                else
                    "Quiz Generator",
                canNavigateBack = true,
                onNavigateBack = {
                    soundSystem.play(SoundType.BUTTON_TAP)
                    if (state.activeQuestions.isNotEmpty() && !state.isQuizFinished) {
                        viewModel.resetQuiz()
                    } else {
                        onNavigateBack()
                    }
                }
            )
        }
    ) { innerPadding ->
        Box(
            modifier = modifier
                .fillMaxSize()
                .padding(innerPadding)
                .testTag("quiz_screen_content")
        ) {
            when {
                state.isQuizFinished -> {
                    QuizPerformanceDashboard(
                        state = state,
                        soundSystem = soundSystem,
                        onRetake = {
                            soundSystem.play(SoundType.BUTTON_TAP)
                            viewModel.generateQuiz()
                        },
                        onNewQuiz = {
                            soundSystem.play(SoundType.BUTTON_TAP)
                            viewModel.resetQuiz()
                        },
                        onNavigateToFlashcards = {
                            soundSystem.play(SoundType.BUTTON_TAP)
                            onNavigateToFlashcards()
                        },
                        onNavigateToPlanner = {
                            soundSystem.play(SoundType.BUTTON_TAP)
                            onNavigateToPlanner()
                        }
                    )
                }
                state.activeQuestions.isNotEmpty() -> {
                    ActiveQuizQuestionView(
                        state = state,
                        soundSystem = soundSystem,
                        onOptionSelected = { optionIndex ->
                            val currentQ = state.activeQuestions.getOrNull(state.currentQuestionIndex)
                            if (currentQ != null) {
                                if (optionIndex == currentQ.correctIndex) {
                                    soundSystem.play(SoundType.QUIZ_CORRECT)
                                } else {
                                    soundSystem.play(SoundType.QUIZ_WRONG)
                                }
                            }
                            viewModel.selectOption(state.currentQuestionIndex, optionIndex)
                        },
                        onNext = {
                            soundSystem.play(SoundType.BUTTON_TAP)
                            viewModel.nextQuestion()
                        },
                        onPrev = {
                            soundSystem.play(SoundType.BUTTON_TAP)
                            viewModel.prevQuestion()
                        }
                    )
                }
                else -> {
                    QuizSetupView(
                        state = state,
                        difficulties = difficulties,
                        questionCounts = questionCounts,
                        soundSystem = soundSystem,
                        onTopicChange = { viewModel.updateTopic(it) },
                        onDifficultyChange = {
                            soundSystem.play(SoundType.BUTTON_TAP)
                            viewModel.updateDifficulty(it)
                        },
                        onCountChange = {
                            soundSystem.play(SoundType.BUTTON_TAP)
                            viewModel.updateQuestionCount(it)
                        },
                        onGenerate = {
                            soundSystem.play(SoundType.QUIZ_MODE_ENTER)
                            viewModel.generateQuiz()
                        },
                        onApplyCurriculum = { level, className, board, subject, chapter ->
                            viewModel.updateCurriculumContext(level, className, board, subject, chapter)
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun QuizSetupView(
    state: QuizUiState,
    difficulties: List<String>,
    questionCounts: List<Int>,
    soundSystem: LumenSoundSystem,
    onTopicChange: (String) -> Unit,
    onDifficultyChange: (String) -> Unit,
    onCountChange: (Int) -> Unit,
    onGenerate: () -> Unit,
    onApplyCurriculum: (level: String, className: String, board: String, subject: String, chapter: String) -> Unit
) {
    var selectedLevel by remember { mutableStateOf("Higher Secondary") }
    var selectedSubject by remember { mutableStateOf("Physics") }

    val popularTopics = listOf(
        "General Knowledge & Current Affairs",
        "Physics: Electrostatics",
        "Chemistry: Chemical Kinetics",
        "Mathematics: Integrals",
        "Biology: Molecular Basis",
        "Computer: Python & SQL"
    )

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Luminous Header Card
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant
                ),
                border = BorderStroke(1.dp, LumenSuccess.copy(alpha = 0.4f))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(LumenSuccess.copy(alpha = 0.2f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Quiz,
                                contentDescription = null,
                                tint = LumenSuccess,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "Interactive Study Quiz",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            )
                            Text(
                                text = "Instant evaluation with step-by-step diagnostic breakdown",
                                style = MaterialTheme.typography.bodySmall.copy(
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            )
                        }
                    }
                }
            }
        }

        // Quiz Topic Input
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant
                )
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Quiz Subject / Topic",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = state.topic,
                        onValueChange = onTopicChange,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("quiz_topic_input"),
                        placeholder = { Text("e.g., JKBOSE Class 12 Physics Ray Optics") },
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = LumenSuccess,
                            unfocusedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f),
                            focusedContainerColor = MaterialTheme.colorScheme.surface,
                            unfocusedContainerColor = MaterialTheme.colorScheme.surface
                        )
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = "Quick Presets:",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(popularTopics) { topic ->
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)),
                                modifier = Modifier.clickable {
                                    soundSystem.play(SoundType.BUTTON_TAP)
                                    onTopicChange(topic)
                                }
                            ) {
                                Text(
                                    text = topic,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        color = LumenCyan,
                                        fontWeight = FontWeight.Medium
                                    )
                                )
                            }
                        }
                    }
                }
            }
        }

        // Difficulty & Count Selector
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant
                )
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Difficulty Level",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(difficulties) { diff ->
                            val isSelected = state.difficulty == diff
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = if (isSelected) LumenSuccess.copy(alpha = 0.2f) else MaterialTheme.colorScheme.surface,
                                border = BorderStroke(
                                    1.dp,
                                    if (isSelected) LumenSuccess else MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
                                ),
                                modifier = Modifier
                                    .clickable { onDifficultyChange(diff) }
                                    .testTag("quiz_diff_$diff")
                            ) {
                                Text(
                                    text = diff,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                        color = if (isSelected) LumenSuccess else MaterialTheme.colorScheme.onSurface
                                    )
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = "Number of Questions",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(questionCounts) { count ->
                            val isSelected = state.questionCount == count
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = if (isSelected) LumenSuccess.copy(alpha = 0.2f) else MaterialTheme.colorScheme.surface,
                                border = BorderStroke(
                                    1.dp,
                                    if (isSelected) LumenSuccess else MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
                                ),
                                modifier = Modifier
                                    .clickable { onCountChange(count) }
                                    .testTag("quiz_count_$count")
                            ) {
                                Text(
                                    text = "$count Questions",
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                        color = if (isSelected) LumenSuccess else MaterialTheme.colorScheme.onSurface
                                    )
                                )
                            }
                        }
                    }
                }
            }
        }

        // Generate Action Button
        item {
            Button(
                onClick = onGenerate,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("start_quiz_button"),
                shape = RoundedCornerShape(14.dp),
                enabled = !state.isGenerating,
                colors = ButtonDefaults.buttonColors(containerColor = LumenSuccess)
            ) {
                if (state.isGenerating) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        color = Color.Black,
                        strokeWidth = 2.dp
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Generating Quiz...", color = Color.Black, fontWeight = FontWeight.Bold)
                } else {
                    Icon(
                        imageVector = Icons.Default.PlayArrow,
                        contentDescription = null,
                        tint = Color.Black,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Start Quiz", color = Color.Black, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                }
            }
        }

        if (state.isGenerating) {
            item {
                LumenLoadingCard(message = "Lumen is creating high-yield quiz questions for you...")
            }
        }

        state.errorMessage?.let { error ->
            item {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = LumenError.copy(alpha = 0.15f),
                    border = BorderStroke(1.dp, LumenError.copy(alpha = 0.4f))
                ) {
                    Text(
                        text = error,
                        color = LumenError,
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun ActiveQuizQuestionView(
    state: QuizUiState,
    soundSystem: LumenSoundSystem,
    onOptionSelected: (Int) -> Unit,
    onNext: () -> Unit,
    onPrev: () -> Unit
) {
    val question = state.activeQuestions.getOrNull(state.currentQuestionIndex) ?: return
    val selectedOption = state.selectedOptions[state.currentQuestionIndex]
    val isAnswered = selectedOption != null

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            // Progress Bar
            LinearProgressIndicator(
                progress = { (state.currentQuestionIndex + 1).toFloat() / state.activeQuestions.size },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp)),
                color = LumenSuccess,
                trackColor = MaterialTheme.colorScheme.surfaceVariant
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Question Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant
                ),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Text(
                        text = "QUESTION ${state.currentQuestionIndex + 1}",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            color = LumenSuccess,
                            letterSpacing = 1.sp
                        )
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = question.question,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            lineHeight = 24.sp
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Options List
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                question.options.forEachIndexed { index, optionText ->
                    val isThisSelected = selectedOption == index
                    val isCorrect = question.correctIndex == index

                    val (containerColor, borderColor, textColor) = when {
                        !isAnswered -> Triple(
                            MaterialTheme.colorScheme.surfaceVariant,
                            MaterialTheme.colorScheme.outline.copy(alpha = 0.3f),
                            MaterialTheme.colorScheme.onSurface
                        )
                        isCorrect -> Triple(
                            LumenSuccess.copy(alpha = 0.2f),
                            LumenSuccess,
                            LumenSuccess
                        )
                        isThisSelected -> Triple(
                            LumenError.copy(alpha = 0.2f),
                            LumenError,
                            LumenError
                        )
                        else -> Triple(
                            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                            MaterialTheme.colorScheme.outline.copy(alpha = 0.15f),
                            MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .clickable(enabled = !isAnswered) { onOptionSelected(index) }
                            .testTag("quiz_option_$index"),
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = containerColor),
                        border = BorderStroke(1.5.dp, borderColor)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(28.dp)
                                    .clip(CircleShape)
                                    .background(borderColor.copy(alpha = 0.2f)),
                                contentAlignment = Alignment.Center
                            ) {
                                val optionLetter = ('A' + index).toString()
                                Text(
                                    text = optionLetter,
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontWeight = FontWeight.Bold,
                                        color = textColor
                                    )
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                text = optionText,
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontWeight = if (isThisSelected || (isAnswered && isCorrect)) FontWeight.Bold else FontWeight.Normal,
                                    color = MaterialTheme.colorScheme.onSurface
                                ),
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }

            // Explanation box when answered
            AnimatedVisibility(visible = isAnswered && question.explanation.isNotBlank()) {
                Spacer(modifier = Modifier.height(14.dp))
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = LumenCyan.copy(alpha = 0.12f),
                    border = BorderStroke(1.dp, LumenCyan.copy(alpha = 0.3f))
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            text = "💡 Direct Explanation:",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                color = LumenCyan
                            )
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = question.explanation,
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        )
                    }
                }
            }
        }

        // Navigation Footer (Previous / Next)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            OutlinedButton(
                onClick = onPrev,
                enabled = state.currentQuestionIndex > 0,
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Previous")
            }

            Button(
                onClick = onNext,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = LumenSuccess),
                modifier = Modifier.testTag("quiz_next_button")
            ) {
                Text(
                    text = if (state.currentQuestionIndex + 1 == state.activeQuestions.size) "Finish & View Analysis" else "Next Question",
                    color = Color.Black,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun QuizPerformanceDashboard(
    state: QuizUiState,
    soundSystem: LumenSoundSystem,
    onRetake: () -> Unit,
    onNewQuiz: () -> Unit,
    onNavigateToFlashcards: () -> Unit,
    onNavigateToPlanner: () -> Unit
) {
    val total = state.activeQuestions.size
    val score = state.finalScore
    val accuracy = state.accuracyPercentage
    val correctCount = score
    val incorrectCount = (total - score).coerceAtLeast(0)

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("quiz_performance_dashboard"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Score Header Card
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant
                ),
                border = BorderStroke(
                    1.5.dp,
                    Brush.linearGradient(listOf(LumenGold, LumenSuccess))
                )
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.verticalGradient(
                                listOf(LumenGold.copy(alpha = 0.15f), LumenSuccess.copy(alpha = 0.1f))
                            )
                        )
                        .padding(20.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = if (accuracy >= 80) "EXCELLENT PERFORMANCE!" else if (accuracy >= 50) "SOLID EFFORT!" else "NEEDS REVISION",
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = if (accuracy >= 80) LumenSuccess else if (accuracy >= 50) LumenGold else LumenError,
                                letterSpacing = 1.5.sp
                            )
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "$score / $total",
                            style = MaterialTheme.typography.displaySmall.copy(
                                fontWeight = FontWeight.Black,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        )
                        Text(
                            text = "$accuracy% Accuracy",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = LumenCyan
                            )
                        )
                    }
                }
            }
        }

        // Breakdown stats
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                StatCard(
                    title = "Correct",
                    value = "$correctCount",
                    color = LumenSuccess,
                    modifier = Modifier.weight(1f)
                )
                StatCard(
                    title = "Incorrect",
                    value = "$incorrectCount",
                    color = LumenError,
                    modifier = Modifier.weight(1f)
                )
                StatCard(
                    title = "Accuracy",
                    value = "$accuracy%",
                    color = LumenGold,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Recommended Next Steps
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant
                ),
                border = BorderStroke(1.dp, LumenCyan.copy(alpha = 0.3f))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "AI Diagnostic Recommendation",
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontWeight = FontWeight.Bold,
                            color = LumenCyan
                        )
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = state.recommendedRevision,
                        style = MaterialTheme.typography.bodyMedium.copy(
                            color = MaterialTheme.colorScheme.onSurface,
                            lineHeight = 20.sp
                        )
                    )
                }
            }
        }

        // Weak Topics Identification
        if (state.weakTopics.isNotEmpty()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "Topics to Review (Missed Questions)",
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = LumenError
                            )
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            state.weakTopics.forEach { topic ->
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = LumenError.copy(alpha = 0.12f),
                                    border = BorderStroke(1.dp, LumenError.copy(alpha = 0.3f))
                                ) {
                                    Text(
                                        text = topic,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                        style = MaterialTheme.typography.bodySmall.copy(
                                            color = LumenError,
                                            fontWeight = FontWeight.Medium
                                        )
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Action Buttons: Retake, Create Flashcards, Schedule Revision
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = onRetake,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = LumenGold)
                ) {
                    Icon(Icons.Default.Replay, contentDescription = null, tint = Color.Black, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Retake", color = Color.Black, fontWeight = FontWeight.Bold)
                }

                Button(
                    onClick = onNewQuiz,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = LumenSuccess)
                ) {
                    Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = Color.Black, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("New Quiz", color = Color.Black, fontWeight = FontWeight.Bold)
                }
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onNavigateToFlashcards,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, LumenPurple)
                ) {
                    Icon(Icons.Default.Style, contentDescription = null, tint = LumenPurple, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Drill Flashcards", color = LumenPurple, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }

                OutlinedButton(
                    onClick = onNavigateToPlanner,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, LumenIndigo)
                ) {
                    Icon(Icons.Default.Timeline, contentDescription = null, tint = LumenIndigo, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Schedule Revision", color = LumenIndigo, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun StatCard(title: String, value: String, color: Color, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelSmall.copy(
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Black,
                    color = color
                )
            )
        }
    }
}
