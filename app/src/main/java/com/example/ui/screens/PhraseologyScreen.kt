package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Abc
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.HeadsetMic
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.domain.TrainingCatalog
import com.example.ui.theme.CautionAmber
import com.example.ui.theme.ConflictRed
import com.example.ui.theme.PhosphorMint
import com.example.ui.theme.TelemetryCyan
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.viewmodel.TraineeViewModel

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun PhraseologyScreen(
    traineeViewModel: TraineeViewModel
) {
    var selectedMode by remember { mutableIntStateOf(0) } // 0 = Readback, 1 = Builder
    var showNatoDialog by remember { mutableStateOf(false) }

    // Readback drill state
    var readbackIndex by remember { mutableIntStateOf(0) }
    var readbackAnsweredCorrect by remember { mutableStateOf<Boolean?>(null) }
    var totalAttempts by remember { mutableIntStateOf(0) }
    var correctCount by remember { mutableIntStateOf(0) }
    val completedDrillIds = remember { mutableStateListOf<String>() }

    // Phrase builder state
    var builderIndex by remember { mutableIntStateOf(0) }
    val selectedTokens = remember(builderIndex) { mutableStateListOf<String>() }
    var builderCheckedCorrect by remember { mutableStateOf<Boolean?>(null) }

    val readbackDrill = TrainingCatalog.readbackDrills[readbackIndex]
    val builderDrill = TrainingCatalog.phraseBuilderDrills[builderIndex]
    val availableTokens = remember(builderIndex) {
        (builderDrill.correctTokens + builderDrill.distractorTokens).shuffled()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(
            modifier = Modifier.widthIn(max = 680.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "ICAO Radigepleşik",
                        style = MaterialTheme.typography.headlineMedium,
                        color = TextPrimary
                    )
                    Text(
                        text = "Dogry: $correctCount / $totalAttempts",
                        style = MaterialTheme.typography.labelMedium,
                        color = PhosphorMint
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = { showNatoDialog = true },
                        modifier = Modifier.testTag("nato_alphabet_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Abc,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("NATO Elipbiýi")
                    }

                    if (totalAttempts > 0) {
                        Button(
                            onClick = {
                                traineeViewModel.savePhraseologySession(
                                    title = "UTAM ICAO Radigepleşik Türgenleşigi",
                                    correct = correctCount.toLong(),
                                    attempts = totalAttempts.toLong(),
                                    completedDrillIds = completedDrillIds.toList(),
                                    durationSeconds = (totalAttempts * 25L)
                                )
                                totalAttempts = 0
                                correctCount = 0
                                completedDrillIds.clear()
                            },
                            modifier = Modifier.testTag("save_phraseology_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Save,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Ýatda sakla")
                        }
                    }
                }
            }

            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                SegmentedButton(
                    selected = selectedMode == 0,
                    onClick = { selectedMode = 0 },
                    shape = SegmentedButtonDefaults.itemShape(index = 0, count = 3),
                    modifier = Modifier.testTag("mode_readback_tab")
                ) {
                    Text("Readback", maxLines = 1)
                }
                SegmentedButton(
                    selected = selectedMode == 1,
                    onClick = { selectedMode = 1 },
                    shape = SegmentedButtonDefaults.itemShape(index = 1, count = 3),
                    modifier = Modifier.testTag("mode_builder_tab")
                ) {
                    Text("Sözlem", maxLines = 1)
                }
                SegmentedButton(
                    selected = selectedMode == 2,
                    onClick = { selectedMode = 2 },
                    shape = SegmentedButtonDefaults.itemShape(index = 2, count = 3),
                    modifier = Modifier.testTag("mode_voice_tab")
                ) {
                    Text("Sesli (STT)", maxLines = 1)
                }
            }

            if (selectedMode == 0) {
                // Mode 0: Pilot Readback Error Detection
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    shape = MaterialTheme.shapes.large,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "DRILL ${readbackIndex + 1} / ${TrainingCatalog.readbackDrills.size}",
                                style = MaterialTheme.typography.labelMedium,
                                color = TelemetryCyan
                            )
                            Icon(
                                imageVector = Icons.Filled.GraphicEq,
                                contentDescription = null,
                                tint = PhosphorMint,
                                modifier = Modifier.size(20.dp)
                            )
                        }

                        // Controller Transmission
                        Surface(
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                            shape = MaterialTheme.shapes.medium,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = "DISPETÇER (ATC):",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = PhosphorMint
                                )
                                Text(
                                    text = "\"${readbackDrill.controllerCall}\"",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = TextPrimary
                                )
                            }
                        }

                        // Pilot Readback
                        Surface(
                            color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f),
                            shape = MaterialTheme.shapes.medium,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.HeadsetMic,
                                        contentDescription = null,
                                        tint = TelemetryCyan,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = "PILOT GAÝTALAMASY (READBACK):",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = TelemetryCyan
                                    )
                                }
                                Text(
                                    text = "\"${readbackDrill.pilotReadback}\"",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = TextPrimary
                                )
                            }
                        }

                        Text(
                            text = "Pilot buýrugy dogry gaýtaladymy?",
                            style = MaterialTheme.typography.bodyLarge,
                            color = TextSecondary
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Button(
                                onClick = {
                                    if (readbackAnsweredCorrect == null) {
                                        val isRight = readbackDrill.isCorrect
                                        readbackAnsweredCorrect = isRight
                                        totalAttempts++
                                        if (isRight) correctCount++
                                        if (!completedDrillIds.contains(readbackDrill.id)) {
                                            completedDrillIds.add(readbackDrill.id)
                                        }
                                    }
                                },
                                enabled = readbackAnsweredCorrect == null,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                                    contentColor = PhosphorMint
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(50.dp)
                                    .testTag("readback_correct_btn")
                            ) {
                                Icon(Icons.Filled.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Dogry")
                            }

                            Button(
                                onClick = {
                                    if (readbackAnsweredCorrect == null) {
                                        val isRight = !readbackDrill.isCorrect
                                        readbackAnsweredCorrect = isRight
                                        totalAttempts++
                                        if (isRight) correctCount++
                                        if (!completedDrillIds.contains(readbackDrill.id)) {
                                            completedDrillIds.add(readbackDrill.id)
                                        }
                                    }
                                },
                                enabled = readbackAnsweredCorrect == null,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.errorContainer,
                                    contentColor = ConflictRed
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(50.dp)
                                    .testTag("readback_error_btn")
                            ) {
                                Icon(Icons.Filled.Close, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Ýalňyşlyk bar!")
                            }
                        }

                        if (readbackAnsweredCorrect != null) {
                            val ok = readbackAnsweredCorrect == true
                            Surface(
                                color = if (ok) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.errorContainer,
                                shape = MaterialTheme.shapes.medium,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = if (ok) "Dogry jogap! • ${readbackDrill.errorCategoryTk}" else "Ýalňyş! • ${readbackDrill.errorCategoryTk}",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = if (ok) PhosphorMint else ConflictRed
                                    )
                                    Text(
                                        text = readbackDrill.explanationTk,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = TextPrimary
                                    )
                                    Button(
                                        onClick = {
                                            readbackIndex = (readbackIndex + 1) % TrainingCatalog.readbackDrills.size
                                            readbackAnsweredCorrect = null
                                        },
                                        modifier = Modifier
                                            .align(Alignment.End)
                                            .testTag("next_readback_btn")
                                    ) {
                                        Text("Indiki sorag")
                                    }
                                }
                            }
                        }
                    }
                }
            } else if (selectedMode == 1) {
                // Mode 1: ICAO Clearance Phraseology Builder
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    shape = MaterialTheme.shapes.large,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Text(
                            text = "SÖZLEM DÜZMEK ${builderIndex + 1} / ${TrainingCatalog.phraseBuilderDrills.size}",
                            style = MaterialTheme.typography.labelMedium,
                            color = TelemetryCyan
                        )

                        Text(
                            text = builderDrill.situationTk,
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary
                        )

                        // Assembled Phrase Box
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                            shape = MaterialTheme.shapes.medium,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = "DÜZÜLEN BUÝRUK:",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextMuted
                                )
                                if (selectedTokens.isEmpty()) {
                                    Text(
                                        text = "Aşakdaky bölekleri dogry tertipde saýlaň...",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = TextMuted
                                    )
                                } else {
                                    Text(
                                        text = selectedTokens.joinToString(", "),
                                        style = MaterialTheme.typography.titleMedium,
                                        color = PhosphorMint
                                    )
                                }
                            }
                        }

                        // Available Phrase Chips
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            availableTokens.forEach { token ->
                                val isPicked = selectedTokens.contains(token)
                                Surface(
                                    color = if (isPicked) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                                    border = BorderStroke(
                                        1.dp,
                                        if (isPicked) PhosphorMint else MaterialTheme.colorScheme.outline
                                    ),
                                    shape = MaterialTheme.shapes.small,
                                    modifier = Modifier.clickable(enabled = builderCheckedCorrect == null) {
                                        if (isPicked) selectedTokens.remove(token) else selectedTokens.add(token)
                                    }
                                ) {
                                    Text(
                                        text = token,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = if (isPicked) PhosphorMint else TextPrimary,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                    )
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedButton(
                                onClick = {
                                    selectedTokens.clear()
                                    builderCheckedCorrect = null
                                },
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Arassala")
                            }
                            Button(
                                onClick = {
                                    val isRight = selectedTokens.toList() == builderDrill.correctTokens
                                    builderCheckedCorrect = isRight
                                    totalAttempts++
                                    if (isRight) correctCount++
                                    if (!completedDrillIds.contains(builderDrill.id)) {
                                        completedDrillIds.add(builderDrill.id)
                                    }
                                },
                                enabled = selectedTokens.isNotEmpty() && builderCheckedCorrect == null,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("check_phrase_btn")
                            ) {
                                Text("Barla")
                            }
                        }

                        if (builderCheckedCorrect != null) {
                            val ok = builderCheckedCorrect == true
                            Surface(
                                color = if (ok) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.errorContainer,
                                shape = MaterialTheme.shapes.medium,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = if (ok) "Ajaýyp! ICAO standartyna doly laýyk." else "Tertip ýa-da bölek ýalňyş!",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = if (ok) PhosphorMint else ConflictRed
                                    )
                                    Text(
                                        text = "Dogry görnüşi: ${builderDrill.correctTokens.joinToString(", ")}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = CautionAmber
                                    )
                                    Text(
                                        text = builderDrill.explanationTk,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = TextPrimary
                                    )
                                    Button(
                                        onClick = {
                                            builderIndex = (builderIndex + 1) % TrainingCatalog.phraseBuilderDrills.size
                                            builderCheckedCorrect = null
                                        },
                                        modifier = Modifier.align(Alignment.End)
                                    ) {
                                        Text("Indiki mysal")
                                    }
                                }
                            }
                        }
                    }
                }
            } else {
                VoicePhraseologyPanel(
                    onDrillAttempted = { drillId, passed ->
                        totalAttempts++
                        if (passed) correctCount++
                        if (!completedDrillIds.contains(drillId)) {
                            completedDrillIds.add(drillId)
                        }
                    }
                )
            }
        }
    }

    if (showNatoDialog) {
        AlertDialog(
            onDismissRequest = { showNatoDialog = false },
            title = { Text("NATO Fonetiki Elipbiýi we Sanlar") },
            text = {
                Column(
                    modifier = Modifier
                        .height(360.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    TrainingCatalog.natoAlphabet.chunked(2).forEach { pair ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            pair.forEach { (key, word) ->
                                Surface(
                                    color = MaterialTheme.colorScheme.surfaceVariant,
                                    shape = MaterialTheme.shapes.extraSmall,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = key,
                                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                            color = PhosphorMint
                                        )
                                        Text(
                                            text = word,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = TextPrimary
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showNatoDialog = false }) {
                    Text("Ýap")
                }
            }
        )
    }
}
