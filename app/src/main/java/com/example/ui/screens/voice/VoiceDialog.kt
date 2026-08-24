package com.example.ui.screens.voice

import android.Manifest
import android.content.pm.PackageManager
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
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MicOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.content.ContextCompat
import com.example.domain.models.AiResult
import com.example.domain.models.VoiceState
import com.example.domain.repository.AiRepository
import com.example.domain.repository.VoiceRepository
import com.example.ui.components.LumenOrb
import com.example.ui.components.MarkdownText
import com.example.ui.theme.LumenCyan
import com.example.ui.theme.LumenDarkBackground
import com.example.ui.theme.LumenError
import com.example.ui.theme.LumenGold
import com.example.ui.theme.LumenIndigo
import com.example.ui.theme.LumenPurple
import com.example.ui.theme.LumenSuccess
import kotlinx.coroutines.launch

@Composable
fun VoiceDialog(
    voiceRepository: VoiceRepository,
    aiRepository: AiRepository,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var voiceState by remember { mutableStateOf(VoiceState.IDLE) }
    var spokenQuery by remember { mutableStateOf("") }
    var aiAnswer by remember { mutableStateOf("") }
    var statusText by remember { mutableStateOf("Tap the microphone or orb to ask Lumen anything") }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            startListeningFlow(
                voiceRepository = voiceRepository,
                aiRepository = aiRepository,
                scope = scope,
                onStateUpdate = { voiceState = it },
                onQueryUpdate = { spokenQuery = it },
                onAnswerUpdate = { aiAnswer = it },
                onStatusUpdate = { statusText = it }
            )
        } else {
            Toast.makeText(context, "Microphone permission is required for voice query", Toast.LENGTH_SHORT).show()
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            voiceRepository.stopListening()
        }
    }

    LaunchedEffect(Unit) {
        val hasPermission = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.RECORD_AUDIO
        ) == PackageManager.PERMISSION_GRANTED

        if (hasPermission) {
            startListeningFlow(
                voiceRepository = voiceRepository,
                aiRepository = aiRepository,
                scope = scope,
                onStateUpdate = { voiceState = it },
                onQueryUpdate = { spokenQuery = it },
                onAnswerUpdate = { aiAnswer = it },
                onStatusUpdate = { statusText = it }
            )
        } else {
            permissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
        }
    }

    Dialog(
        onDismissRequest = {
            voiceRepository.stopListening()
            onDismiss()
        },
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .background(LumenDarkBackground)
                .testTag("voice_dialog_surface"),
            color = LumenDarkBackground
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp)
            ) {
                // Close button top right
                IconButton(
                    onClick = {
                        voiceRepository.stopListening()
                        onDismiss()
                    },
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .testTag("close_voice_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Close Voice Assistant",
                        tint = Color.White
                    )
                }

                // Main Voice Content
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(top = 40.dp, bottom = 20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    // Top: Title and status
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "Lumen Voice Query",
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = statusText,
                            style = MaterialTheme.typography.bodyMedium.copy(
                                color = when (voiceState) {
                                    VoiceState.LISTENING -> LumenCyan
                                    VoiceState.PROCESSING -> LumenGold
                                    VoiceState.ERROR -> LumenError
                                    else -> Color.White.copy(alpha = 0.7f)
                                },
                                textAlign = TextAlign.Center
                            ),
                            modifier = Modifier.padding(horizontal = 24.dp)
                        )
                    }

                    // Middle: Animated Lumen Orb / Response Card
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .padding(vertical = 16.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        if (aiAnswer.isNotBlank()) {
                            // Show AI Text Response Card (Text only, no audio output)
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .verticalScroll(rememberScrollState()),
                                shape = RoundedCornerShape(20.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = MaterialTheme.colorScheme.surfaceVariant
                                ),
                                border = BorderStroke(
                                    1.dp,
                                    Brush.linearGradient(listOf(LumenCyan, LumenIndigo))
                                )
                            ) {
                                Column(modifier = Modifier.padding(20.dp)) {
                                    if (spokenQuery.isNotBlank()) {
                                        Text(
                                            text = "“$spokenQuery”",
                                            style = MaterialTheme.typography.titleSmall.copy(
                                                fontWeight = FontWeight.Bold,
                                                color = LumenGold
                                            )
                                        )
                                        Spacer(modifier = Modifier.height(12.dp))
                                    }

                                    MarkdownText(markdown = aiAnswer)
                                }
                            }
                        } else {
                            // Pulsing interactive Orb
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                LumenOrb(
                                    isThinking = voiceState == VoiceState.PROCESSING,
                                    isSpeaking = false,
                                    size = 180.dp,
                                    modifier = Modifier.clickable {
                                        if (voiceState == VoiceState.IDLE || voiceState == VoiceState.ERROR) {
                                            startListeningFlow(
                                                voiceRepository = voiceRepository,
                                                aiRepository = aiRepository,
                                                scope = scope,
                                                onStateUpdate = { voiceState = it },
                                                onQueryUpdate = { spokenQuery = it },
                                                onAnswerUpdate = { aiAnswer = it },
                                                onStatusUpdate = { statusText = it }
                                            )
                                        }
                                    }
                                )

                                if (spokenQuery.isNotBlank() && aiAnswer.isBlank()) {
                                    Spacer(modifier = Modifier.height(20.dp))
                                    Text(
                                        text = "“$spokenQuery”",
                                        style = MaterialTheme.typography.bodyLarge.copy(
                                            color = Color.White,
                                            fontWeight = FontWeight.SemiBold,
                                            textAlign = TextAlign.Center
                                        ),
                                        modifier = Modifier.padding(horizontal = 24.dp)
                                    )
                                }
                            }
                        }
                    }

                    // Bottom: Control Buttons
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Mic Toggle Button
                        Box(
                            modifier = Modifier
                                .size(72.dp)
                                .clip(CircleShape)
                                .background(
                                    when (voiceState) {
                                        VoiceState.LISTENING -> LumenCyan
                                        VoiceState.PROCESSING -> LumenGold
                                        else -> LumenPurple
                                    }
                                )
                                .clickable {
                                    if (voiceState == VoiceState.LISTENING) {
                                        voiceRepository.stopListening()
                                        voiceState = VoiceState.IDLE
                                        statusText = "Listening paused. Tap to ask another question."
                                    } else {
                                        startListeningFlow(
                                            voiceRepository = voiceRepository,
                                            aiRepository = aiRepository,
                                            scope = scope,
                                            onStateUpdate = { voiceState = it },
                                            onQueryUpdate = { spokenQuery = it },
                                            onAnswerUpdate = { aiAnswer = it },
                                            onStatusUpdate = { statusText = it }
                                        )
                                    }
                                }
                                .testTag("mic_toggle_button"),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (voiceState == VoiceState.LISTENING) Icons.Default.Mic else Icons.Default.MicOff,
                                contentDescription = "Microphone",
                                tint = Color.Black,
                                modifier = Modifier.size(32.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun startListeningFlow(
    voiceRepository: VoiceRepository,
    aiRepository: AiRepository,
    scope: kotlinx.coroutines.CoroutineScope,
    onStateUpdate: (VoiceState) -> Unit,
    onQueryUpdate: (String) -> Unit,
    onAnswerUpdate: (String) -> Unit,
    onStatusUpdate: (String) -> Unit
) {
    onStateUpdate(VoiceState.LISTENING)
    onStatusUpdate("Listening... speak your question clearly.")
    onAnswerUpdate("")

    voiceRepository.startListening(
        onResult = { spokenText ->
            onQueryUpdate(spokenText)
            onStateUpdate(VoiceState.PROCESSING)
            onStatusUpdate("Lumen is preparing a direct explanation...")

            scope.launch {
                when (val result = aiRepository.sendMessage(spokenText, emptyList())) {
                    is AiResult.Success -> {
                        onAnswerUpdate(result.data)
                        onStateUpdate(VoiceState.IDLE)
                        onStatusUpdate("Direct answer ready below.")
                    }
                    is AiResult.Error -> {
                        onStateUpdate(VoiceState.ERROR)
                        onStatusUpdate("Error: ${result.message}")
                    }
                    AiResult.Loading -> {}
                }
            }
        },
        onError = { error ->
            onStateUpdate(VoiceState.ERROR)
            onStatusUpdate(error)
        }
    )
}
