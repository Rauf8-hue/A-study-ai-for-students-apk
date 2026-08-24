package com.example.ui.screens.profile

import android.content.Context
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Brush
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.local.SecurePreferences
import com.example.ui.components.LumenSectionHeader
import com.example.ui.components.LumenTopBar
import com.example.ui.notifications.StudyReminderHelper
import com.example.ui.screens.study.StudyModeSetupDialog
import com.example.ui.sound.LumenSoundSystem
import com.example.ui.sound.SoundType
import com.example.ui.theme.LumenCyan
import com.example.ui.theme.LumenError
import com.example.ui.theme.LumenGold
import com.example.ui.theme.LumenIndigo
import com.example.ui.theme.LumenPurple
import com.example.ui.theme.LumenSuccess
import com.example.ui.theme.ThemePresets
import kotlinx.coroutines.launch

@Composable
fun ProfileScreen(
    viewModel: ProfileViewModel,
    securePreferences: SecurePreferences,
    soundSystem: LumenSoundSystem,
    onNavigateToOnboarding: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val profile by viewModel.userProfile.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var name by remember { mutableStateOf(profile.name) }
    var grade by remember { mutableStateOf(profile.grade) }
    var targetExam by remember { mutableStateOf(profile.targetExam) }
    var dailyGoalMinutes by remember { mutableIntStateOf(profile.dailyStudyGoalMinutes) }

    // API Key states
    var maskedApiKey by remember { mutableStateOf(securePreferences.getMaskedApiKey()) }
    var showApiKeyDialog by remember { mutableStateOf(false) }
    var newApiKeyInput by remember { mutableStateOf("") }
    var isTestingConnection by remember { mutableStateOf(false) }
    var connectionTestResult by remember { mutableStateOf<String?>(null) }
    var showDeleteKeyConfirm by remember { mutableStateOf(false) }

    // Theme states
    val themePreset by securePreferences.themePresetFlow.collectAsStateWithLifecycle()
    val themeMode by securePreferences.themeModeFlow.collectAsStateWithLifecycle()
    val customBgUri by securePreferences.customBgUriFlow.collectAsStateWithLifecycle()
    val bgBlur by securePreferences.bgBlurFlow.collectAsStateWithLifecycle()
    val bgOpacity by securePreferences.bgOverlayOpacityFlow.collectAsStateWithLifecycle()

    // Sounds & Reminders states
    val soundEffectsEnabled by securePreferences.soundEffectsEnabledFlow.collectAsStateWithLifecycle()
    val studyRemindersEnabled by securePreferences.studyRemindersEnabledFlow.collectAsStateWithLifecycle()
    val reminderIntervalHours by securePreferences.reminderIntervalHoursFlow.collectAsStateWithLifecycle()

    // Study Mode Dialog
    var showStudySetupDialog by remember { mutableStateOf(false) }

    // Photo picker for custom background
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null) {
            securePreferences.setCustomBackgroundUri(uri.toString())
            soundSystem.play(SoundType.BUTTON_TAP)
        }
    }

    LaunchedEffect(profile) {
        name = profile.name
        grade = profile.grade
        targetExam = profile.targetExam
        dailyGoalMinutes = profile.dailyStudyGoalMinutes
    }

    Scaffold(
        topBar = {
            LumenTopBar(title = "Settings & Profile")
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = modifier
                .fillMaxSize()
                .padding(innerPadding)
                .testTag("profile_screen_content"),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Student Profile Header
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant
                    ),
                    border = BorderStroke(
                        1.5.dp,
                        Brush.linearGradient(listOf(LumenGold, LumenCyan))
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(56.dp)
                                .clip(CircleShape)
                                .background(LumenGold.copy(alpha = 0.2f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Person,
                                contentDescription = null,
                                tint = LumenGold,
                                modifier = Modifier.size(32.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(16.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = name.ifBlank { "Student" },
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontWeight = FontWeight.Black,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            )
                            Text(
                                text = "${securePreferences.getBoardOrUniversity()} • ${securePreferences.getClassOrYear()}",
                                style = MaterialTheme.typography.bodyMedium.copy(color = LumenCyan)
                            )
                        }
                        IconButton(
                            onClick = {
                                soundSystem.play(SoundType.BUTTON_TAP)
                                showStudySetupDialog = true
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Default.Edit,
                                contentDescription = "Edit Study Profile",
                                tint = LumenGold
                            )
                        }
                    }
                }
            }

            // GEMINI API KEY MANAGEMENT
            item {
                LumenSectionHeader(title = "Gemini API Connection", subtitle = "Secure on-device AI integration")
            }

            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant
                    ),
                    border = BorderStroke(1.dp, LumenGold.copy(alpha = 0.3f))
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.Key,
                                    contentDescription = null,
                                    tint = LumenGold,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Column {
                                    Text(
                                        text = "Active API Key",
                                        style = MaterialTheme.typography.titleSmall.copy(
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    )
                                    Text(
                                        text = maskedApiKey,
                                        style = MaterialTheme.typography.bodySmall.copy(
                                            color = LumenCyan,
                                            fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace
                                        )
                                    )
                                }
                            }

                            Row {
                                OutlinedButton(
                                    onClick = {
                                        soundSystem.play(SoundType.BUTTON_TAP)
                                        isTestingConnection = true
                                        connectionTestResult = null
                                        scope.launch {
                                            val key = securePreferences.getApiKey()
                                            val res = securePreferences.testGeminiConnection(key)
                                            isTestingConnection = false
                                            if (res.isSuccess) {
                                                soundSystem.play(SoundType.GOAL_ACCOMPLISHED)
                                                connectionTestResult = "Connected! API Key is working."
                                            } else {
                                                soundSystem.play(SoundType.QUIZ_WRONG)
                                                connectionTestResult = res.exceptionOrNull()?.message ?: "Connection issue."
                                            }
                                        }
                                    },
                                    shape = RoundedCornerShape(8.dp),
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                    border = BorderStroke(1.dp, LumenCyan)
                                ) {
                                    if (isTestingConnection) {
                                        CircularProgressIndicator(modifier = Modifier.size(14.dp), strokeWidth = 2.dp, color = LumenCyan)
                                    } else {
                                        Text("Test", color = LumenCyan, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                    }
                                }

                                Spacer(modifier = Modifier.width(6.dp))

                                OutlinedButton(
                                    onClick = {
                                        soundSystem.play(SoundType.BUTTON_TAP)
                                        newApiKeyInput = securePreferences.getApiKey()
                                        showApiKeyDialog = true
                                    },
                                    shape = RoundedCornerShape(8.dp),
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                    border = BorderStroke(1.dp, LumenGold)
                                ) {
                                    Text("Change", color = LumenGold, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }

                        connectionTestResult?.let { msg ->
                            Spacer(modifier = Modifier.height(10.dp))
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = if (msg.contains("Connected")) LumenSuccess.copy(alpha = 0.15f) else LumenError.copy(alpha = 0.15f),
                                border = BorderStroke(1.dp, if (msg.contains("Connected")) LumenSuccess else LumenError)
                            ) {
                                Text(
                                    text = msg,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        color = if (msg.contains("Connected")) LumenSuccess else LumenError,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    soundSystem.play(SoundType.BUTTON_TAP)
                                    showDeleteKeyConfirm = true
                                }
                                .padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.Delete, contentDescription = null, tint = LumenError, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Remove API Key & Reset", color = LumenError, style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold))
                        }
                    }
                }
            }

            // THEME & APPEARANCE SYSTEM
            item {
                LumenSectionHeader(title = "Theme & Customization", subtitle = "Personalize colors and background")
            }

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
                            text = "Theme Palette",
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        )
                        Spacer(modifier = Modifier.height(8.dp))

                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(ThemePresets.ALL_PRESETS) { preset ->
                                val isSelected = themePreset == preset.name
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (isSelected) preset.primary.copy(alpha = 0.2f) else MaterialTheme.colorScheme.surface,
                                    border = BorderStroke(
                                        1.5.dp,
                                        if (isSelected) preset.primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
                                    ),
                                    modifier = Modifier.clickable {
                                        soundSystem.play(SoundType.MODE_SWITCH)
                                        securePreferences.setThemePreset(preset.name)
                                    }
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(12.dp)
                                                .clip(CircleShape)
                                                .background(preset.primary)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = preset.name,
                                            style = MaterialTheme.typography.bodySmall.copy(
                                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                                color = if (isSelected) preset.primary else MaterialTheme.colorScheme.onSurface
                                            )
                                        )
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        Text(
                            text = "Theme Mode",
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        )
                        Spacer(modifier = Modifier.height(8.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf("Dark", "Light", "System").forEach { mode ->
                                val isSelected = themeMode.equals(mode, ignoreCase = true)
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (isSelected) LumenGold.copy(alpha = 0.2f) else MaterialTheme.colorScheme.surface,
                                    border = BorderStroke(1.5.dp, if (isSelected) LumenGold else MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)),
                                    modifier = Modifier
                                        .weight(1f)
                                        .clickable {
                                            soundSystem.play(SoundType.MODE_SWITCH)
                                            securePreferences.setThemeMode(mode)
                                        }
                                ) {
                                    Box(
                                        modifier = Modifier.padding(vertical = 10.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = mode,
                                            style = MaterialTheme.typography.bodySmall.copy(
                                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                                color = if (isSelected) LumenGold else MaterialTheme.colorScheme.onSurface
                                            )
                                        )
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        // Custom Background Image picker
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "Custom Background Art",
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                )
                                Text(
                                    text = if (customBgUri != null) "Custom image active" else "Default theme styling",
                                    style = MaterialTheme.typography.bodySmall.copy(color = LumenCyan)
                                )
                            }

                            Row {
                                if (customBgUri != null) {
                                    IconButton(
                                        onClick = {
                                            soundSystem.play(SoundType.BUTTON_TAP)
                                            securePreferences.setCustomBackgroundUri(null)
                                        }
                                    ) {
                                        Icon(Icons.Default.Clear, contentDescription = "Clear Image", tint = LumenError)
                                    }
                                }
                                OutlinedButton(
                                    onClick = {
                                        soundSystem.play(SoundType.BUTTON_TAP)
                                        photoPickerLauncher.launch("image/*")
                                    },
                                    shape = RoundedCornerShape(8.dp),
                                    border = BorderStroke(1.dp, LumenCyan)
                                ) {
                                    Icon(Icons.Default.Image, contentDescription = null, tint = LumenCyan, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Pick Image", color = LumenCyan, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }

                        if (customBgUri != null) {
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = "Overlay Opacity: ${(bgOpacity * 100).toInt()}%",
                                style = MaterialTheme.typography.labelSmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
                            )
                            Slider(
                                value = bgOpacity,
                                onValueChange = { securePreferences.setBackgroundOverlayOpacity(it) },
                                valueRange = 0.4f..0.95f,
                                colors = SliderDefaults.colors(thumbColor = LumenCyan, activeTrackColor = LumenCyan)
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        OutlinedButton(
                            onClick = {
                                soundSystem.play(SoundType.BUTTON_TAP)
                                securePreferences.resetAppearanceToDefault()
                            },
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.fillMaxWidth(),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
                        ) {
                            Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Reset Appearance to Default")
                        }
                    }
                }
            }

            // SOUNDS & REMINDERS
            item {
                LumenSectionHeader(title = "Audio & Smart Reminders", subtitle = "Sound feedback and daily study notifications")
            }

            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        // Sound Effects Toggle
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.VolumeUp, contentDescription = null, tint = LumenGold, modifier = Modifier.size(20.dp))
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text(
                                        text = "Built-in Sound System",
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                                    )
                                    Text(
                                        text = "Subtle harmonic audio cues on quizzes & taps",
                                        style = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    )
                                }
                            }

                            Switch(
                                checked = soundEffectsEnabled,
                                onCheckedChange = {
                                    securePreferences.setSoundEffectsEnabled(it)
                                    if (it) soundSystem.play(SoundType.BUTTON_TAP)
                                },
                                colors = SwitchDefaults.colors(checkedThumbColor = LumenGold, checkedTrackColor = LumenGold.copy(alpha = 0.4f))
                            )
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        // Smart Study Reminders Toggle
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Notifications, contentDescription = null, tint = LumenPurple, modifier = Modifier.size(20.dp))
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text(
                                        text = "Smart Study Reminders",
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                                    )
                                    Text(
                                        text = "Prompt: \"Have you completed your planned study?\"",
                                        style = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    )
                                }
                            }

                            Switch(
                                checked = studyRemindersEnabled,
                                onCheckedChange = {
                                    soundSystem.play(SoundType.BUTTON_TAP)
                                    securePreferences.setStudyRemindersEnabled(it)
                                },
                                colors = SwitchDefaults.colors(checkedThumbColor = LumenPurple, checkedTrackColor = LumenPurple.copy(alpha = 0.4f))
                            )
                        }

                        if (studyRemindersEnabled) {
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = "Reminder Interval: Every $reminderIntervalHours hours",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = LumenPurple,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                listOf(1, 2, 3, 4).forEach { hrs ->
                                    val isSelected = reminderIntervalHours == hrs
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = if (isSelected) LumenPurple.copy(alpha = 0.2f) else MaterialTheme.colorScheme.surface,
                                        border = BorderStroke(1.dp, if (isSelected) LumenPurple else MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)),
                                        modifier = Modifier
                                            .weight(1f)
                                            .clickable {
                                                soundSystem.play(SoundType.BUTTON_TAP)
                                                securePreferences.setReminderIntervalHours(hrs)
                                            }
                                    ) {
                                        Box(modifier = Modifier.padding(vertical = 8.dp), contentAlignment = Alignment.Center) {
                                            Text(
                                                text = "${hrs}h",
                                                style = MaterialTheme.typography.bodySmall.copy(
                                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                                    color = if (isSelected) LumenPurple else MaterialTheme.colorScheme.onSurface
                                                )
                                            )
                                        }
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            OutlinedButton(
                                onClick = {
                                    StudyReminderHelper.showStudyReminder(
                                        context,
                                        "Lumen Study Check-in 📚",
                                        "Have you completed your planned study for today? Time for revision."
                                    )
                                    soundSystem.play(SoundType.GOAL_ACCOMPLISHED)
                                    Toast.makeText(context, "Study notification triggered", Toast.LENGTH_SHORT).show()
                                },
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.fillMaxWidth(),
                                border = BorderStroke(1.dp, LumenPurple)
                            ) {
                                Text("Send Test Reminder Notification", color = LumenPurple, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

            // Edit Student Profile Info
            item {
                LumenSectionHeader(title = "Student Details", subtitle = "Manage name & daily study goals")
            }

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
                            text = "Display Name",
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedTextField(
                            value = name,
                            onValueChange = { name = it },
                            modifier = Modifier.fillMaxWidth().testTag("profile_name_input"),
                            shape = RoundedCornerShape(12.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = LumenGold,
                                unfocusedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f),
                                focusedContainerColor = MaterialTheme.colorScheme.surface,
                                unfocusedContainerColor = MaterialTheme.colorScheme.surface
                            )
                        )

                        Spacer(modifier = Modifier.height(14.dp))

                        Text(
                            text = "Daily Goal: $dailyGoalMinutes Minutes",
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        )
                        Slider(
                            value = dailyGoalMinutes.toFloat(),
                            onValueChange = { dailyGoalMinutes = it.toInt() },
                            valueRange = 15f..180f,
                            steps = 10,
                            colors = SliderDefaults.colors(thumbColor = LumenGold, activeTrackColor = LumenGold)
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        Button(
                            onClick = {
                                soundSystem.play(SoundType.GOAL_ACCOMPLISHED)
                                viewModel.updateProfile(
                                    name = name,
                                    grade = grade,
                                    targetExam = targetExam,
                                    language = profile.languagePreference,
                                    dailyGoalMinutes = dailyGoalMinutes
                                )
                                Toast.makeText(context, "Profile saved successfully!", Toast.LENGTH_SHORT).show()
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("save_profile_button"),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = LumenGold)
                        ) {
                            Icon(Icons.Default.Save, contentDescription = null, tint = Color.Black, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Save Profile Changes", color = Color.Black, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }

    // Dialog: Update API Key
    if (showApiKeyDialog) {
        AlertDialog(
            onDismissRequest = { showApiKeyDialog = false },
            title = { Text("Enter Gemini API Key") },
            text = {
                Column {
                    Text(
                        text = "Your API key is encrypted and stored strictly on this device.",
                        style = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedTextField(
                        value = newApiKeyInput,
                        onValueChange = { newApiKeyInput = it },
                        modifier = Modifier.fillMaxWidth().testTag("dialog_api_key_input"),
                        placeholder = { Text("AIzaSy...") },
                        shape = RoundedCornerShape(10.dp)
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val k = newApiKeyInput.trim()
                        if (k.isNotEmpty()) {
                            securePreferences.setApiKey(k)
                            maskedApiKey = securePreferences.getMaskedApiKey()
                            soundSystem.play(SoundType.GOAL_ACCOMPLISHED)
                            showApiKeyDialog = false
                            Toast.makeText(context, "API Key updated!", Toast.LENGTH_SHORT).show()
                        }
                    }
                ) {
                    Text("Save Key")
                }
            },
            dismissButton = {
                TextButton(onClick = { showApiKeyDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    // Dialog: Confirm Delete API Key
    if (showDeleteKeyConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteKeyConfirm = false },
            title = { Text("Remove API Key?") },
            text = {
                Text("Removing your Gemini API key will disable AI features until a new key is provided.")
            },
            confirmButton = {
                Button(
                    onClick = {
                        securePreferences.clearApiKey()
                        maskedApiKey = "Not Configured"
                        soundSystem.play(SoundType.BUTTON_TAP)
                        showDeleteKeyConfirm = false
                        onNavigateToOnboarding()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = LumenError)
                ) {
                    Text("Remove Key", color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteKeyConfirm = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    // Dialog: Study Mode Setup
    if (showStudySetupDialog) {
        StudyModeSetupDialog(
            securePreferences = securePreferences,
            soundSystem = soundSystem,
            onDismiss = { showStudySetupDialog = false },
            onSetupComplete = { _, _, _, _, _ ->
                showStudySetupDialog = false
                Toast.makeText(context, "Study preferences updated!", Toast.LENGTH_SHORT).show()
            }
        )
    }
}
