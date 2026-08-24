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
import androidx.compose.material.icons.filled.VolumeOff
import androidx.compose.material.icons.filled.VolumeUp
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
            statusText = "Microphone permission is required for Voice Mode."
            Toast.makeText(context, "Microphone permission denied", Toast.LENGTH_SHORT).show()
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            voiceRepository.stopListening()
            voiceRepository.stopSpeaking()
        }
    }

    Dialog(
        onDismissRequest = {
            voiceRepository.stopListening()
            voiceRepository.stopSpeaking()
            onDismiss()
        },
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .testTag("voice_assistant_dialog"),
            color = LumenDarkBackground
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Top header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "LUMEN VOICE",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Black,
                                letterSpacing = 2.sp,
                                color = LumenGold
                            )
                        )
                    }

                    IconButton(
                        onClick = {
                            voiceRepository.stopListening()
                            voiceRepository.stopSpeaking()
                            onDismiss()
                        },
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

                Spacer(modifier = Modifier.height(30.dp))

                // Animated Interactive Lumen Orb
                Box(
                    modifier = Modifier
                        .size(180.dp)
                        .clip(CircleShape)
                        .clickable {
                            if (voiceState == VoiceState.SPEAKING) {
                                voiceRepository.stopSpeaking()
                                voiceState = VoiceState.IDLE
                                statusText = "Paused. Tap mic to ask again."
                            } else if (voiceState == VoiceState.LISTENING) {
                                voiceRepository.stopListening()
                                voiceState = VoiceState.IDLE
                                statusText = "Cancelled. Tap to speak."
                            } else {
                                if (ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED) {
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
                        }
                        .testTag("voice_interactive_orb"),
                    contentAlignment = Alignment.Center
                ) {
                    LumenOrb(
                        size = 180.dp,
                        state = voiceState,
                        isThinking = voiceState == VoiceState.PROCESSING
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Voice State Badge
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = when (voiceState) {
                        VoiceState.LISTENING -> LumenCyan.copy(alpha = 0.2f)
                        VoiceState.PROCESSING -> LumenGold.copy(alpha = 0.2f)
                        VoiceState.SPEAKING -> LumenSuccess.copy(alpha = 0.2f)
                        VoiceState.ERROR -> LumenError.copy(alpha = 0.2f)
                        else -> MaterialTheme.colorScheme.surfaceVariant
                    }
                ) {
                    Text(
                        text = when (voiceState) {
                            VoiceState.LISTENING -> "Listening to your question..."
                            VoiceState.PROCESSING -> "Synthesizing answer..."
                            VoiceState.SPEAKING -> "Lumen is speaking..."
                            VoiceState.ERROR -> "Voice Error"
                            else -> "Ready to Listen"
                        },
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = when (voiceState) {
                                VoiceState.LISTENING -> LumenCyan
                                VoiceState.PROCESSING -> LumenGold
                                VoiceState.SPEAKING -> LumenSuccess
                                VoiceState.ERROR -> LumenError
                                else -> MaterialTheme.colorScheme.onSurface
                            }
                        )
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Status text
                Text(
                    text = statusText,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    ),
                    modifier = Modifier.padding(horizontal = 16.dp)
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Content Output Area
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant
                    ),
                    border = BorderStroke(1.dp, LumenGold.copy(alpha = 0.3f))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp)
                            .verticalScroll(rememberScrollState())
                    ) {
                        if (spokenQuery.isNotBlank()) {
                            Text(
                                text = "You asked:",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = LumenCyan
                                )
                            )
                            Text(
                                text = "\"$spokenQuery\"",
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                        }

                        if (aiAnswer.isNotBlank()) {
                            Text(
                                text = "Lumen:",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = LumenGold
                                )
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            MarkdownText(
                                markdown = aiAnswer,
                                textColor = MaterialTheme.colorScheme.onSurface
                            )
                        } else if (spokenQuery.isBlank()) {
                            Box(
                                modifier = Modifier.fillMaxSize(),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "Ask any doubt in English, Hindi, or Hinglish.\n\ne.g. \"Explain Bernoulli's Principle in simple words\"\n\"Newton ke teeno laws short mein samjhao\"",
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        textAlign = TextAlign.Center,
                                        lineHeight = 22.sp
                                    )
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Bottom Mic Action Button
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Button(
                        onClick = {
                            if (voiceState == VoiceState.SPEAKING) {
                                voiceRepository.stopSpeaking()
                                voiceState = VoiceState.IDLE
                            } else {
                                if (ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED) {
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
                        },
                        shape = RoundedCornerShape(24.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (voiceState == VoiceState.LISTENING) LumenCyan else LumenGold
                        ),
                        modifier = Modifier
                            .height(52.dp)
                            .testTag("voice_start_speaking_button")
                    ) {
                        Icon(
                            imageVector = if (voiceState == VoiceState.SPEAKING) Icons.Default.VolumeOff else Icons.Default.Mic,
                            contentDescription = null,
                            tint = Color.Black,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (voiceState == VoiceState.LISTENING) "Listening..."
                            else if (voiceState == VoiceState.SPEAKING) "Stop Voice"
                            else "Tap to Speak",
                            color = Color.Black,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp
                        )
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
    onStatusUpdate("Listening... speak your doubt clearly")

    voiceRepository.startListening(
        onResult = { spokenText ->
            onQueryUpdate(spokenText)
            onStateUpdate(VoiceState.PROCESSING)
            onStatusUpdate("Synthesizing answer with Gemini...")

            scope.launch {
                when (val result = aiRepository.generateChatReply(emptyList(), spokenText, null)) {
                    is AiResult.Success -> {
                        onAnswerUpdate(result.data)
                        onStateUpdate(VoiceState.SPEAKING)
                        onStatusUpdate("Speaking response...")

                        voiceRepository.speak(result.data) {
                            onStateUpdate(VoiceState.IDLE)
                            onStatusUpdate("Finished speaking. Tap mic to ask follow-up.")
                        }
                    }
                    is AiResult.Error -> {
                        onStateUpdate(VoiceState.ERROR)
                        onStatusUpdate(result.message)
                        onAnswerUpdate(result.message)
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
