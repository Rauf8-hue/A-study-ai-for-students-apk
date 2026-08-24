package com.example.ui.screens.study

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.School
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.local.SecurePreferences
import com.example.domain.models.StudyCurriculum
import com.example.ui.sound.LumenSoundSystem
import com.example.ui.sound.SoundType
import com.example.ui.theme.LumenCyan
import com.example.ui.theme.LumenGold
import com.example.ui.theme.LumenIndigo
import com.example.ui.theme.LumenPurple

@Composable
fun StudyModeSetupDialog(
    securePreferences: SecurePreferences,
    soundSystem: LumenSoundSystem,
    onDismiss: () -> Unit,
    onSetupComplete: (level: String, className: String, board: String, subject: String, chapter: String) -> Unit
) {
    var step by remember { mutableIntStateOf(1) } // 1 to 5

    var selectedLevel by remember { mutableStateOf(securePreferences.getEducationLevel()) }
    var selectedClass by remember { mutableStateOf(securePreferences.getClassOrYear()) }
    var selectedBoard by remember { mutableStateOf(securePreferences.getBoardOrUniversity()) }
    var selectedSubject by remember { mutableStateOf(securePreferences.getSelectedSubject()) }
    var selectedChapter by remember { mutableStateOf(securePreferences.getSelectedChapter()) }
    var customChapterInput by remember { mutableStateOf("") }

    val classList = remember(selectedLevel) {
        StudyCurriculum.getClassesForLevel(selectedLevel)
    }

    val subjectList = remember(selectedLevel, selectedClass, selectedBoard) {
        StudyCurriculum.getSubjects(selectedLevel, selectedClass, selectedBoard)
    }

    val chapterList = remember(selectedSubject, selectedClass, selectedBoard) {
        StudyCurriculum.getChapters(selectedSubject, selectedClass, selectedBoard)
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .testTag("study_mode_setup_dialog"),
            color = MaterialTheme.colorScheme.background
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(20.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (step > 1) {
                            IconButton(
                                onClick = {
                                    soundSystem.play(SoundType.BUTTON_TAP)
                                    step -= 1
                                }
                            ) {
                                Icon(
                                    imageVector = Icons.Default.ArrowBack,
                                    contentDescription = "Back",
                                    tint = MaterialTheme.colorScheme.onBackground
                                )
                            }
                        }
                        Column {
                            Text(
                                text = "Study Mode Setup",
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontWeight = FontWeight.Black,
                                    color = LumenGold
                                )
                            )
                            Text(
                                text = "Step $step of 5 • Personalize your AI study syllabus",
                                style = MaterialTheme.typography.bodySmall.copy(
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            )
                        }
                    }

                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Close",
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Progress Bar
                LinearProgressIndicator(
                    progress = { step / 5f },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(3.dp)),
                    color = LumenGold,
                    trackColor = MaterialTheme.colorScheme.surfaceVariant
                )

                Spacer(modifier = Modifier.height(20.dp))

                // Step Contents
                Box(modifier = Modifier.weight(1f)) {
                    AnimatedContent(
                        targetState = step,
                        transitionSpec = { fadeIn() togetherWith fadeOut() },
                        label = "study_setup_step"
                    ) { currentStep ->
                        when (currentStep) {
                            1 -> StepSelectionList(
                                title = "Step 1: Choose Education Level",
                                subtitle = "Select your current tier of study",
                                options = StudyCurriculum.EDUCATION_LEVELS,
                                selected = selectedLevel,
                                onSelect = {
                                    selectedLevel = it
                                    soundSystem.play(SoundType.BUTTON_TAP)
                                    // Reset down-chain selections
                                    val newClasses = StudyCurriculum.getClassesForLevel(it)
                                    selectedClass = newClasses.firstOrNull() ?: ""
                                    step = 2
                                }
                            )
                            2 -> StepSelectionList(
                                title = "Step 2: Choose Class / Year",
                                subtitle = "Select your specific grade or academic year",
                                options = classList,
                                selected = selectedClass,
                                onSelect = {
                                    selectedClass = it
                                    soundSystem.play(SoundType.BUTTON_TAP)
                                    step = 3
                                }
                            )
                            3 -> StepSelectionList(
                                title = "Step 3: Choose Board / University",
                                subtitle = "Select your examining body or syllabus",
                                options = StudyCurriculum.BOARDS,
                                selected = selectedBoard,
                                onSelect = {
                                    selectedBoard = it
                                    soundSystem.play(SoundType.BUTTON_TAP)
                                    val newSubs = StudyCurriculum.getSubjects(selectedLevel, selectedClass, it)
                                    selectedSubject = newSubs.firstOrNull() ?: ""
                                    step = 4
                                }
                            )
                            4 -> StepSelectionList(
                                title = "Step 4: Select Subject",
                                subtitle = "Choose the active subject you are focusing on",
                                options = subjectList,
                                selected = selectedSubject,
                                onSelect = {
                                    selectedSubject = it
                                    soundSystem.play(SoundType.BUTTON_TAP)
                                    val newChaps = StudyCurriculum.getChapters(it, selectedClass, selectedBoard)
                                    selectedChapter = newChaps.firstOrNull() ?: ""
                                    step = 5
                                }
                            )
                            5 -> StepChapterSelection(
                                selectedSubject = selectedSubject,
                                chapters = chapterList,
                                selectedChapter = selectedChapter,
                                customChapter = customChapterInput,
                                onCustomChapterChange = { customChapterInput = it },
                                onSelectChapter = {
                                    selectedChapter = it
                                    customChapterInput = ""
                                    soundSystem.play(SoundType.BUTTON_TAP)
                                },
                                onSaveAndFinish = {
                                    val finalChapter = if (customChapterInput.isNotBlank()) customChapterInput.trim() else selectedChapter
                                    securePreferences.saveStudyPreferences(
                                        level = selectedLevel,
                                        className = selectedClass,
                                        board = selectedBoard,
                                        subject = selectedSubject,
                                        chapter = finalChapter
                                    )
                                    soundSystem.play(SoundType.STUDY_MODE_ENTER)
                                    onSetupComplete(selectedLevel, selectedClass, selectedBoard, selectedSubject, finalChapter)
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StepSelectionList(
    title: String,
    subtitle: String,
    options: List<String>,
    selected: String,
    onSelect: (String) -> Unit
) {
    Column(modifier = Modifier.fillMaxSize()) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge.copy(
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )
        )
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodyMedium.copy(
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        )

        Spacer(modifier = Modifier.height(16.dp))

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(options) { item ->
                val isSelected = selected == item
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .clickable { onSelect(item) }
                        .testTag("study_option_${item.replace(" ", "_")}"),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isSelected) LumenGold.copy(alpha = 0.15f) else MaterialTheme.colorScheme.surfaceVariant
                    ),
                    border = BorderStroke(
                        1.5.dp,
                        if (isSelected) LumenGold else MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = item,
                            style = MaterialTheme.typography.bodyLarge.copy(
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                color = if (isSelected) LumenGold else MaterialTheme.colorScheme.onSurface
                            )
                        )
                        if (isSelected) {
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = "Selected",
                                tint = LumenGold,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StepChapterSelection(
    selectedSubject: String,
    chapters: List<String>,
    selectedChapter: String,
    customChapter: String,
    onCustomChapterChange: (String) -> Unit,
    onSelectChapter: (String) -> Unit,
    onSaveAndFinish: () -> Unit
) {
    Column(modifier = Modifier.fillMaxSize()) {
        Text(
            text = "Step 5: Select Chapter or Topic",
            style = MaterialTheme.typography.titleLarge.copy(
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )
        )
        Text(
            text = "Choose from syllabus or enter a specific topic for $selectedSubject",
            style = MaterialTheme.typography.bodyMedium.copy(
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        )

        Spacer(modifier = Modifier.height(14.dp))

        // Custom chapter input
        OutlinedTextField(
            value = customChapter,
            onValueChange = onCustomChapterChange,
            modifier = Modifier.fillMaxWidth().testTag("custom_chapter_input"),
            placeholder = { Text("Or type a specific subtopic...") },
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = LumenCyan,
                unfocusedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f),
                focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant
            )
        )

        Spacer(modifier = Modifier.height(12.dp))

        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(chapters) { item ->
                val isSelected = selectedChapter == item && customChapter.isBlank()
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .clickable { onSelectChapter(item) }
                        .testTag("chapter_item_${item.take(15).replace(" ", "_")}"),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isSelected) LumenGold.copy(alpha = 0.15f) else MaterialTheme.colorScheme.surfaceVariant
                    ),
                    border = BorderStroke(
                        1.5.dp,
                        if (isSelected) LumenGold else MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = item,
                            modifier = Modifier.weight(1f),
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                color = if (isSelected) LumenGold else MaterialTheme.colorScheme.onSurface
                            )
                        )
                        if (isSelected) {
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = "Selected",
                                tint = LumenGold,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        Button(
            onClick = onSaveAndFinish,
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
                .testTag("save_study_setup_button"),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(containerColor = LumenGold)
        ) {
            Icon(
                imageVector = Icons.Default.AutoAwesome,
                contentDescription = null,
                tint = Color.Black,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text("Activate Study Mode", color = Color.Black, fontWeight = FontWeight.Bold, fontSize = 16.sp)
        }
    }
}
