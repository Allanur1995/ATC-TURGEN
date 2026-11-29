package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.R
import com.example.domain.PhraseValidationResult
import com.example.domain.PhraseologyValidator
import com.example.speech.IcaoSpeechController
import com.example.ui.theme.CautionAmber
import com.example.ui.theme.ConflictRed
import com.example.ui.theme.PhosphorMint
import com.example.ui.theme.TelemetryCyan
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun VoicePhraseologyPanel(
    onDrillAttempted: (drillId: String, passed: Boolean) -> Unit
) {
    val context = LocalContext.current
    val speechController = remember(context) { IcaoSpeechController(context) }

    DisposableEffect(Unit) {
        onDispose { speechController.destroy() }
    }

    var voiceIndex by remember { mutableIntStateOf(0) }
    val drill = PhraseologyValidator.voiceDrills[voiceIndex]

    var spokenText by remember(voiceIndex) { mutableStateOf("") }
    var validationResult by remember(voiceIndex) { mutableStateOf<PhraseValidationResult?>(null) }
    var hasMicPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) ==
                PackageManager.PERMISSION_GRANTED
        )
    }
    var permissionDeniedNote by remember { mutableStateOf(false) }

    val micPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasMicPermission = granted
        permissionDeniedNote = !granted
        if (granted) {
            speechController.startListening { recognized ->
                spokenText = recognized
                val result = PhraseologyValidator.validate(recognized, drill)
                validationResult = result
                onDrillAttempted(drill.id, result.isPassed)
            }
        }
    }

    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        shape = MaterialTheme.shapes.large,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "SESLI RADIGEPLEŞIK ${voiceIndex + 1} / ${PhraseologyValidator.voiceDrills.size}",
                        style = MaterialTheme.typography.labelSmall,
                        color = TelemetryCyan
                    )
                    Text(
                        text = drill.categoryTk,
                        style = MaterialTheme.typography.titleMedium,
                        color = PhosphorMint
                    )
                }
                Icon(
                    imageVector = Icons.Filled.GraphicEq,
                    contentDescription = null,
                    tint = if (speechController.isListening) CautionAmber else TelemetryCyan,
                    modifier = Modifier.size(22.dp)
                )
            }

            Surface(
                color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f),
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "ÝAGDAÝ (IŇLIS DILINDE AÝDYŇ):",
                        style = MaterialTheme.typography.labelSmall,
                        color = TelemetryCyan
                    )
                    Text(
                        text = drill.situationTk,
                        style = MaterialTheme.typography.bodyLarge,
                        color = TextPrimary
                    )
                }
            }

            if (permissionDeniedNote) {
                Surface(
                    color = MaterialTheme.colorScheme.errorContainer,
                    shape = MaterialTheme.shapes.small,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = stringResource(R.string.mic_permission_needed),
                        style = MaterialTheme.typography.bodyMedium,
                        color = ConflictRed,
                        modifier = Modifier.padding(10.dp)
                    )
                }
            }

            // Live Speech-to-Text Microphone Control
            Button(
                onClick = {
                    if (speechController.isListening) {
                        speechController.stopListening()
                    } else if (hasMicPermission) {
                        speechController.startListening { recognized ->
                            spokenText = recognized
                            val result = PhraseologyValidator.validate(recognized, drill)
                            validationResult = result
                            onDrillAttempted(drill.id, result.isPassed)
                        }
                    } else {
                        micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                    }
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (speechController.isListening) ConflictRed else MaterialTheme.colorScheme.primaryContainer,
                    contentColor = if (speechController.isListening) TextPrimary else PhosphorMint
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("voice_mic_button")
            ) {
                Icon(
                    imageVector = if (speechController.isListening) Icons.Filled.Stop else Icons.Filled.Mic,
                    contentDescription = if (speechController.isListening) "Diňlemegi duruz" else "Mikrofony aç",
                    modifier = Modifier.size(20.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = if (speechController.isListening) {
                        "Diňlenýär... (Duruzmak üçin basyň)"
                    } else {
                        "Gürläp barlaň (ICAO English)"
                    }
                )
            }

            if (speechController.isListening) {
                LinearProgressIndicator(
                    progress = { (speechController.rmsDb / 12f).coerceIn(0.15f, 1f) },
                    color = PhosphorMint,
                    trackColor = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(MaterialTheme.shapes.extraSmall)
                )
                if (speechController.partialTranscript.isNotBlank()) {
                    Text(
                        text = "Eşidilýär: \"${speechController.partialTranscript}\"",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TelemetryCyan
                    )
                }
            }

            speechController.errorMessageTk?.let { err ->
                Text(
                    text = err,
                    style = MaterialTheme.typography.bodyMedium,
                    color = CautionAmber
                )
            }

            // Editable transcript field (shows speech-to-text output and lets trainee edit or type if offline)
            OutlinedTextField(
                value = spokenText,
                onValueChange = { spokenText = it },
                label = { Text("Sesden alnan ýa-da girizilen ICAO buýrugy") },
                placeholder = { Text("Mysal: TKM201 wind 170 degrees 10 knots...") },
                singleLine = false,
                maxLines = 3,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("voice_transcript_input")
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = {
                        spokenText = ""
                        validationResult = null
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Arassala")
                }
                Button(
                    onClick = {
                        val result = PhraseologyValidator.validate(spokenText, drill)
                        validationResult = result
                        onDrillAttempted(drill.id, result.isPassed)
                    },
                    enabled = spokenText.isNotBlank(),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("validate_voice_phrase_btn")
                ) {
                    Text("Protokoly Barla")
                }
            }

            // Protocol Validation Breakdown
            validationResult?.let { res ->
                val accent = if (res.isPassed) PhosphorMint else ConflictRed
                Surface(
                    color = if (res.isPassed) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.errorContainer,
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = if (res.isPassed) Icons.Filled.CheckCircle else Icons.Filled.Warning,
                                contentDescription = null,
                                tint = accent,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = if (res.isPassed) {
                                    "Protokol dogry! (${res.scorePercent}%)"
                                } else {
                                    "Protokolda kemçilik bar (${res.scorePercent}%)"
                                },
                                style = MaterialTheme.typography.titleMedium,
                                color = accent
                            )
                        }

                        Text(
                            text = res.feedbackTk,
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextPrimary
                        )

                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            res.matchedLabels.forEach { okLabel ->
                                Surface(
                                    color = PhosphorMint.copy(alpha = 0.16f),
                                    shape = MaterialTheme.shapes.extraSmall
                                ) {
                                    Text(
                                        text = "✓ $okLabel",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = PhosphorMint,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }
                            res.missingLabels.forEach { missLabel ->
                                Surface(
                                    color = ConflictRed.copy(alpha = 0.16f),
                                    shape = MaterialTheme.shapes.extraSmall
                                ) {
                                    Text(
                                        text = "✕ $missLabel",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = ConflictRed,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }

                        Text(
                            text = "Standart nusga: \"${drill.expectedCommand}\"",
                            style = MaterialTheme.typography.labelMedium,
                            color = CautionAmber
                        )
                        Text(
                            text = drill.tipTk,
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )

                        Button(
                            onClick = {
                                voiceIndex = (voiceIndex + 1) % PhraseologyValidator.voiceDrills.size
                            },
                            modifier = Modifier
                                .align(Alignment.End)
                                .testTag("next_voice_drill_btn")
                        ) {
                            Text("Indiki sesli mysal")
                        }
                    }
                }
            }
        }
    }
}
