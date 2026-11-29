package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.domain.EmergencyScenarioGenerator
import com.example.domain.EmergencyType
import com.example.domain.GeneratedEmergencyScenario
import com.example.domain.ScenarioChoice
import com.example.ui.theme.CautionAmber
import com.example.ui.theme.ConflictRed
import com.example.ui.theme.PhosphorMint
import com.example.ui.theme.TelemetryCyan
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun EmergencyGeneratorPanel(
    onScenarioAnswered: (scenario: GeneratedEmergencyScenario, choice: ScenarioChoice) -> Unit
) {
    var selectedFilter by remember { mutableStateOf<EmergencyType?>(null) }
    var generationCounter by remember { mutableIntStateOf(0) }
    var currentScenario by remember {
        mutableStateOf(EmergencyScenarioGenerator.generate())
    }
    var selectedChoice by remember(currentScenario.instanceId) {
        mutableStateOf<ScenarioChoice?>(null)
    }
    var solvedCount by remember { mutableIntStateOf(0) }

    fun generateNext(filter: EmergencyType? = selectedFilter) {
        generationCounter++
        currentScenario = EmergencyScenarioGenerator.generate(preferredType = filter)
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        // Generator Header & Roll Button
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, ConflictRed.copy(alpha = 0.55f)),
            shape = MaterialTheme.shapes.large,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "TÖTÄNLEÝIN GYSSAGLY ÝAGDAÝ GENERATORY",
                            style = MaterialTheme.typography.labelSmall,
                            color = ConflictRed
                        )
                        Text(
                            text = "Çözülen hadysa: $solvedCount • Çagyryş #${generationCounter + 1}",
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary
                        )
                    }
                    Button(
                        onClick = { generateNext() },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.errorContainer,
                            contentColor = ConflictRed
                        ),
                        modifier = Modifier.testTag("generate_emergency_btn")
                    ) {
                        Icon(Icons.Filled.Casino, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Täze Ýagdaý")
                    }
                }

                // Type Filter Chips
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    FilterChip(
                        selected = selectedFilter == null,
                        onClick = {
                            selectedFilter = null
                            generateNext(null)
                        },
                        label = { Text("Tötänleýin") }
                    )
                    EmergencyType.entries.forEach { eType ->
                        FilterChip(
                            selected = selectedFilter == eType,
                            onClick = {
                                selectedFilter = eType
                                generateNext(eType)
                            },
                            label = { Text(eType.badgeCode) }
                        )
                    }
                }
            }
        }

        // Active Emergency Telemetry Card
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            shape = MaterialTheme.shapes.large,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Warning,
                            contentDescription = null,
                            tint = ConflictRed,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "SQUAWK ${currentScenario.type.squawkCode} • ${currentScenario.type.badgeCode}",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            color = ConflictRed
                        )
                    }
                    Surface(
                        color = CautionAmber.copy(alpha = 0.16f),
                        shape = MaterialTheme.shapes.extraSmall
                    ) {
                        Text(
                            text = currentScenario.airportRunway,
                            style = MaterialTheme.typography.labelSmall,
                            color = CautionAmber,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }

                Text(
                    text = currentScenario.titleTk,
                    style = MaterialTheme.typography.titleLarge,
                    color = TextPrimary
                )

                // Telemetry Mini Strip
                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    shape = MaterialTheme.shapes.small,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        EmergencyTelemetryItem("Belentlik", currentScenario.altitudeLabel)
                        EmergencyTelemetryItem("Aralyk", currentScenario.distanceLabel)
                        EmergencyTelemetryItem("POB", "${currentScenario.soulsOnBoard}")
                        EmergencyTelemetryItem("Ýangyç", "${currentScenario.fuelRemainingMin} min")
                    }
                }

                Text(
                    text = currentScenario.briefingTk,
                    style = MaterialTheme.typography.bodyLarge,
                    color = TextPrimary
                )
            }
        }

        Text(
            text = "DISPETÇER HEREKETINI SAÝLAŇ:",
            style = MaterialTheme.typography.labelMedium,
            color = PhosphorMint
        )

        currentScenario.choices.forEachIndexed { idx, choice ->
            val isSelected = selectedChoice == choice
            val borderColor = when {
                selectedChoice == null -> MaterialTheme.colorScheme.outline
                isSelected && choice.isOptimal -> PhosphorMint
                isSelected && !choice.isOptimal -> ConflictRed
                choice.isOptimal -> PhosphorMint.copy(alpha = 0.55f)
                else -> MaterialTheme.colorScheme.outline
            }

            Card(
                colors = CardDefaults.cardColors(
                    containerColor = if (isSelected) MaterialTheme.colorScheme.surfaceVariant else MaterialTheme.colorScheme.surface
                ),
                border = BorderStroke(1.5.dp, borderColor),
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(enabled = selectedChoice == null) {
                        selectedChoice = choice
                        if (choice.isOptimal) solvedCount++
                        onScenarioAnswered(currentScenario, choice)
                    }
                    .testTag("emergency_choice_$idx")
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = choice.labelTk,
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary
                    )
                    if (selectedChoice != null && (isSelected || choice.isOptimal)) {
                        Text(
                            text = "ICAO: \"${choice.phraseologyExample}\"",
                            style = MaterialTheme.typography.labelMedium,
                            color = TelemetryCyan
                        )
                        Text(
                            text = choice.feedbackTk,
                            style = MaterialTheme.typography.bodyMedium,
                            color = if (choice.isOptimal) PhosphorMint else ConflictRed
                        )
                    }
                }
            }
        }

        if (selectedChoice != null) {
            Surface(
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f),
                border = BorderStroke(1.dp, PhosphorMint.copy(alpha = 0.45f)),
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "GYSSAGLY CHECKLIST (ICAO / UTAM):",
                        style = MaterialTheme.typography.labelSmall,
                        color = PhosphorMint
                    )
                    currentScenario.criticalChecklistTk.forEach { step ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.CheckCircle,
                                contentDescription = null,
                                tint = PhosphorMint,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = step,
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextPrimary
                            )
                        }
                    }

                    Button(
                        onClick = { generateNext() },
                        modifier = Modifier
                            .align(Alignment.End)
                            .testTag("next_random_emergency_btn")
                    ) {
                        Text("Indiki tötänleýin ýagdaý")
                    }
                }
            }
        }
    }
}

@Composable
private fun EmergencyTelemetryItem(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = label, style = MaterialTheme.typography.labelSmall, color = TextMuted)
        Text(
            text = value,
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
            color = TelemetryCyan
        )
    }
}
