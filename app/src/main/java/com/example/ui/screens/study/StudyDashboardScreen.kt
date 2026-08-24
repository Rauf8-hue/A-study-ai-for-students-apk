package com.example.ui.screens.study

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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Style
import androidx.compose.material.icons.filled.Timeline
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.SecurePreferences
import com.example.ui.components.LumenSectionHeader
import com.example.ui.components.LumenTopBar
import com.example.ui.components.QuickActionCard
import com.example.ui.sound.LumenSoundSystem
import com.example.ui.sound.SoundType
import com.example.ui.theme.LumenCyan
import com.example.ui.theme.LumenError
import com.example.ui.theme.LumenGold
import com.example.ui.theme.LumenIndigo
import com.example.ui.theme.LumenPurple
import com.example.ui.theme.LumenSuccess

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun StudyDashboardScreen(
    securePreferences: SecurePreferences,
    soundSystem: LumenSoundSystem,
    onNavigateToChat: () -> Unit,
    onNavigateToHomework: () -> Unit,
    onNavigateToNotes: () -> Unit,
    onNavigateToFlashcards: () -> Unit,
    onNavigateToQuiz: () -> Unit,
    onNavigateToPlanner: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showSetupDialog by remember { mutableStateOf(false) }

    var eduLevel by remember { mutableStateOf(securePreferences.getEducationLevel()) }
    var eduClass by remember { mutableStateOf(securePreferences.getClassOrYear()) }
    var eduBoard by remember { mutableStateOf(securePreferences.getBoardOrUniversity()) }
    var eduSubject by remember { mutableStateOf(securePreferences.getSelectedSubject()) }
    var eduChapter by remember { mutableStateOf(securePreferences.getSelectedChapter()) }

    Scaffold(
        topBar = {
            LumenTopBar(
                title = "Study Dashboard",
                actions = {
                    IconButtonWithSound(
                        onClick = {
                            soundSystem.play(SoundType.BUTTON_TAP)
                            showSetupDialog = true
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Default.Edit,
                            contentDescription = "Edit Syllabus",
                            tint = LumenGold
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = modifier
                .fillMaxSize()
                .padding(innerPadding)
                .testTag("study_dashboard_content"),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Active Curriculum Focus Card
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("active_syllabus_card"),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant
                    ),
                    border = BorderStroke(
                        1.5.dp,
                        Brush.linearGradient(listOf(LumenGold, LumenCyan))
                    )
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.verticalGradient(
                                    listOf(LumenGold.copy(alpha = 0.12f), LumenCyan.copy(alpha = 0.08f))
                                )
                            )
                            .padding(18.dp)
                    ) {
                        Column {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .size(36.dp)
                                            .clip(CircleShape)
                                            .background(LumenGold.copy(alpha = 0.2f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.School,
                                            contentDescription = null,
                                            tint = LumenGold,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column {
                                        Text(
                                            text = "$eduBoard • $eduClass",
                                            style = MaterialTheme.typography.labelMedium.copy(
                                                fontWeight = FontWeight.Bold,
                                                color = LumenCyan
                                            )
                                        )
                                        Text(
                                            text = eduSubject,
                                            style = MaterialTheme.typography.titleMedium.copy(
                                                fontWeight = FontWeight.Black,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                        )
                                    }
                                }

                                OutlinedButton(
                                    onClick = {
                                        soundSystem.play(SoundType.BUTTON_TAP)
                                        showSetupDialog = true
                                    },
                                    shape = RoundedCornerShape(10.dp),
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                                    border = BorderStroke(1.dp, LumenGold)
                                ) {
                                    Text("Change", color = LumenGold, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                }
                            }

                            Spacer(modifier = Modifier.height(14.dp))

                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.85f),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.MenuBook,
                                        contentDescription = null,
                                        tint = LumenGold,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Column {
                                        Text(
                                            text = "ACTIVE CHAPTER",
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                fontWeight = FontWeight.Bold
                                            )
                                        )
                                        Text(
                                            text = eduChapter,
                                            style = MaterialTheme.typography.bodyMedium.copy(
                                                fontWeight = FontWeight.SemiBold,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Dual Progress Rings / Bars
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    ProgressMetricCard(
                        title = "Study Progress",
                        percent = 68,
                        color = LumenGold,
                        subtitle = "14 of 21 topics covered",
                        modifier = Modifier.weight(1f)
                    )
                    ProgressMetricCard(
                        title = "Revision Status",
                        percent = 52,
                        color = LumenCyan,
                        subtitle = "Next review: Today evening",
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // Recommended Next Topic Banner
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant
                    ),
                    border = BorderStroke(1.dp, LumenPurple.copy(alpha = 0.4f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(modifier = Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(LumenPurple.copy(alpha = 0.2f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Lightbulb,
                                    contentDescription = null,
                                    tint = LumenPurple
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = "RECOMMENDED NEXT FOCUS",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        color = LumenPurple,
                                        fontWeight = FontWeight.Bold
                                    )
                                )
                                Text(
                                    text = "Active Recall on $eduChapter",
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                )
                            }
                        }

                        Button(
                            onClick = {
                                soundSystem.play(SoundType.BUTTON_TAP)
                                onNavigateToChat()
                            },
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = LumenPurple),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp)
                        ) {
                            Text("Start", color = Color.White, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            // Strong and Weak Topics Analytics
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
                            text = "Topic Mastery Insights",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        )
                        Spacer(modifier = Modifier.height(12.dp))

                        Text(
                            text = "Strong Areas (High Accuracy)",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = LumenSuccess,
                                fontWeight = FontWeight.Bold
                            )
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            TopicChip(text = "Coulomb's Law", isStrong = true)
                            TopicChip(text = "Electric Dipole", isStrong = true)
                            TopicChip(text = "Gauss's Theorem", isStrong = true)
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        Text(
                            text = "Needs Revision (Targeted Focus)",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = LumenError,
                                fontWeight = FontWeight.Bold
                            )
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            TopicChip(text = "Dielectric Polarization", isStrong = false)
                            TopicChip(text = "Capacitor Energy Loss Formula", isStrong = false)
                        }
                    }
                }
            }

            // Quick Study Tools
            item {
                LumenSectionHeader(title = "Study Mode Toolkit", subtitle = "Direct exam tools tailored to $eduSubject")
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    QuickActionCard(
                        title = "Solve Homework",
                        subtitle = "Step-by-step breakdown",
                        icon = Icons.Default.Bolt,
                        accentColor = LumenGold,
                        onClick = {
                            soundSystem.play(SoundType.BUTTON_TAP)
                            onNavigateToHomework()
                        },
                        modifier = Modifier.weight(1f)
                    )
                    QuickActionCard(
                        title = "Summarize Notes",
                        subtitle = "Core points & formulas",
                        icon = Icons.Default.MenuBook,
                        accentColor = LumenCyan,
                        onClick = {
                            soundSystem.play(SoundType.BUTTON_TAP)
                            onNavigateToNotes()
                        },
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    QuickActionCard(
                        title = "Practice Quiz",
                        subtitle = "$eduBoard aligned",
                        icon = Icons.Default.Quiz,
                        accentColor = LumenSuccess,
                        onClick = {
                            soundSystem.play(SoundType.QUIZ_MODE_ENTER)
                            onNavigateToQuiz()
                        },
                        modifier = Modifier.weight(1f)
                    )
                    QuickActionCard(
                        title = "Flashcards",
                        subtitle = "Active recall drill",
                        icon = Icons.Default.Style,
                        accentColor = LumenPurple,
                        onClick = {
                            soundSystem.play(SoundType.BUTTON_TAP)
                            onNavigateToFlashcards()
                        },
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            item {
                QuickActionCard(
                    title = "Smart Revision Timetable",
                    subtitle = "Morning & evening schedule tailored to school hours",
                    icon = Icons.Default.Timeline,
                    accentColor = LumenIndigo,
                    onClick = {
                        soundSystem.play(SoundType.BUTTON_TAP)
                        onNavigateToPlanner()
                    },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }

    if (showSetupDialog) {
        StudyModeSetupDialog(
            securePreferences = securePreferences,
            soundSystem = soundSystem,
            onDismiss = { showSetupDialog = false },
            onSetupComplete = { level, className, board, subject, chapter ->
                eduLevel = level
                eduClass = className
                eduBoard = board
                eduSubject = subject
                eduChapter = chapter
                showSetupDialog = false
            }
        )
    }
}

@Composable
private fun IconButtonWithSound(
    onClick: () -> Unit,
    content: @Composable () -> Unit
) {
    androidx.compose.material3.IconButton(onClick = onClick, content = content)
}

@Composable
private fun ProgressMetricCard(
    title: String,
    percent: Int,
    color: Color,
    subtitle: String,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                )
                Text(
                    text = "$percent%",
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = FontWeight.Black,
                        color = color
                    )
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            LinearProgressIndicator(
                progress = { percent / 100f },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp)),
                color = color,
                trackColor = MaterialTheme.colorScheme.surface
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall.copy(
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            )
        }
    }
}

@Composable
private fun TopicChip(text: String, isStrong: Boolean) {
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = if (isStrong) LumenSuccess.copy(alpha = 0.15f) else LumenError.copy(alpha = 0.15f),
        border = BorderStroke(
            1.dp,
            if (isStrong) LumenSuccess.copy(alpha = 0.4f) else LumenError.copy(alpha = 0.4f)
        )
    ) {
        Text(
            text = text,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            style = MaterialTheme.typography.bodySmall.copy(
                fontWeight = FontWeight.Medium,
                color = if (isStrong) LumenSuccess else LumenError
            )
        )
    }
}
