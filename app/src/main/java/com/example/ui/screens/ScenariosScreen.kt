package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.UiState
import com.example.domain.ScenarioChoice
import com.example.domain.TacticalScenario
import com.example.domain.TrainingCatalog
import com.example.ui.theme.CautionAmber
import com.example.ui.theme.ConflictRed
import com.example.ui.theme.PhosphorMint
import com.example.ui.theme.RadarObsidian
import com.example.ui.theme.RadarOutline
import com.example.ui.theme.TelemetryCyan
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.viewmodel.TraineeViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScenariosScreen(
    traineeViewModel: TraineeViewModel
) {
    val profileState by traineeViewModel.profileState.collectAsStateWithLifecycle()
    val completedIds = when (val state = profileState) {
        is UiState.Success -> state.data?.scenariosCompleted ?: emptyList()
        else -> emptyList()
    }

    var selectedTab by remember { mutableIntStateOf(0) } // 0 = Random Emergency Generator, 1 = Curated Tactical
    var activeScenario by remember { mutableStateOf<TacticalScenario?>(null) }

    if (activeScenario != null) {
        BackHandler { activeScenario = null }
        ScenarioDetailPlayer(
            scenario = activeScenario!!,
            onBack = { activeScenario = null },
            onCompleted = { choice ->
                traineeViewModel.saveScenarioResult(
                    scenarioId = activeScenario!!.id,
                    title = activeScenario!!.titleTk,
                    isOptimal = choice.isOptimal
                )
            }
        )
    } else {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(
                modifier = Modifier.widthIn(max = 680.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Gyssagly we Taktiki Ýagdaýlar",
                    style = MaterialTheme.typography.headlineMedium,
                    color = TextPrimary
                )
                Text(
                    text = "Tötänleýin döredilýän adatdan daşary hadysalar we howpsuzlyk çözüwleri.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = TextSecondary
                )

                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    SegmentedButton(
                        selected = selectedTab == 0,
                        onClick = { selectedTab = 0 },
                        shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
                        modifier = Modifier.testTag("tab_emergency_generator")
                    ) {
                        Text("Gyssagly Generator", maxLines = 1)
                    }
                    SegmentedButton(
                        selected = selectedTab == 1,
                        onClick = { selectedTab = 1 },
                        shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
                        modifier = Modifier.testTag("tab_tactical_scenarios")
                    ) {
                        Text("Taktiki Ýagdaýlar", maxLines = 1)
                    }
                }

                if (selectedTab == 0) {
                    EmergencyGeneratorPanel(
                        onScenarioAnswered = { scenario, choice ->
                            traineeViewModel.saveScenarioResult(
                                scenarioId = "emg_${scenario.type.name.lowercase()}",
                                title = "Gyssagly: ${scenario.titleTk}",
                                isOptimal = choice.isOptimal
                            )
                        }
                    )
                } else {
                    TrainingCatalog.tacticalScenarios.forEach { scenario ->
                    val isDone = completedIds.contains(scenario.id)
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(
                            1.dp,
                            if (isDone) PhosphorMint.copy(alpha = 0.6f) else MaterialTheme.colorScheme.outline
                        ),
                        shape = MaterialTheme.shapes.medium,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { activeScenario = scenario }
                            .testTag("scenario_card_${scenario.id}")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Surface(
                                color = if (isDone) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.secondaryContainer,
                                shape = MaterialTheme.shapes.small,
                                modifier = Modifier.size(44.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = if (isDone) Icons.Filled.CheckCircle else Icons.Filled.Shield,
                                        contentDescription = null,
                                        tint = if (isDone) PhosphorMint else TelemetryCyan,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                            }
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Text(
                                        text = scenario.categoryTk,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = TelemetryCyan
                                    )
                                    Text(
                                        text = "• ${scenario.difficultyTk}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = CautionAmber
                                    )
                                }
                                Text(
                                    text = scenario.titleTk,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = TextPrimary
                                )
                                Text(
                                    text = scenario.briefingTk,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = TextSecondary,
                                    maxLines = 2
                                )
                            }
                            Icon(
                                imageVector = Icons.Filled.ChevronRight,
                                contentDescription = "Aç",
                                tint = TextMuted
                            )
                        }
                    }
                }
            }
        }
        }
    }
}

@Composable
private fun ScenarioDetailPlayer(
    scenario: TacticalScenario,
    onBack: () -> Unit,
    onCompleted: (ScenarioChoice) -> Unit
) {
    var selectedChoice by remember(scenario.id) { mutableStateOf<ScenarioChoice?>(null) }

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
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("scenario_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Yza",
                        tint = TextPrimary
                    )
                }
                Column {
                    Text(
                        text = "${scenario.categoryTk} • ${scenario.difficultyTk}",
                        style = MaterialTheme.typography.labelMedium,
                        color = TelemetryCyan
                    )
                    Text(
                        text = scenario.titleTk,
                        style = MaterialTheme.typography.titleLarge,
                        color = TextPrimary
                    )
                }
            }

            // Custom Canvas Tactical Diagram
            TacticalDiagramCanvas(diagramType = scenario.diagramType)

            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = scenario.briefingTk,
                    style = MaterialTheme.typography.bodyLarge,
                    color = TextPrimary,
                    modifier = Modifier.padding(16.dp)
                )
            }

            Text(
                text = "KARAR SAÝLAŇ:",
                style = MaterialTheme.typography.labelMedium,
                color = PhosphorMint
            )

            scenario.choices.forEachIndexed { idx, choice ->
                val isSelected = selectedChoice == choice
                val borderColor = when {
                    selectedChoice == null -> MaterialTheme.colorScheme.outline
                    isSelected && choice.isOptimal -> PhosphorMint
                    isSelected && !choice.isOptimal -> ConflictRed
                    choice.isOptimal -> PhosphorMint.copy(alpha = 0.5f)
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
                            onCompleted(choice)
                        }
                        .testTag("scenario_choice_$idx")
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
                Button(
                    onClick = onBack,
                    modifier = Modifier
                        .align(Alignment.End)
                        .testTag("scenario_done_button")
                ) {
                    Text("Sanawa gaýt")
                }
            }
        }
    }
}

@Composable
private fun TacticalDiagramCanvas(diagramType: String) {
    val labelPaint = remember {
        android.graphics.Paint().apply {
            color = android.graphics.Color.parseColor("#E6F1F8")
            textSize = 26f
            typeface = android.graphics.Typeface.MONOSPACE
            isAntiAlias = true
        }
    }
    val warnPaint = remember {
        android.graphics.Paint().apply {
            color = android.graphics.Color.parseColor("#EF4444")
            textSize = 24f
            typeface = android.graphics.Typeface.MONOSPACE
            isAntiAlias = true
        }
    }

    Card(
        colors = CardDefaults.cardColors(containerColor = RadarObsidian),
        border = BorderStroke(1.dp, RadarOutline),
        shape = MaterialTheme.shapes.medium,
        modifier = Modifier
            .fillMaxWidth()
            .height(170.dp)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val midY = h / 2f

            // Subtle grid
            for (x in 1..5) {
                drawLine(
                    color = PhosphorMint.copy(alpha = 0.08f),
                    start = Offset(w * x / 6f, 0f),
                    end = Offset(w * x / 6f, h),
                    strokeWidth = 1.5f
                )
            }

            when (diagramType) {
                "WAKE" -> {
                    // Heavy A380 ahead + wake vortices + B738 behind
                    drawCircle(color = CautionAmber, radius = 12f, center = Offset(w * 0.72f, midY))
                    drawContext.canvas.nativeCanvas.drawText("A388 (HEAVY)", w * 0.64f, midY - 24f, labelPaint)
                    drawLine(
                        color = CautionAmber.copy(alpha = 0.6f),
                        start = Offset(w * 0.68f, midY - 12f),
                        end = Offset(w * 0.36f, midY - 26f),
                        strokeWidth = 3f,
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 8f), 0f)
                    )
                    drawLine(
                        color = CautionAmber.copy(alpha = 0.6f),
                        start = Offset(w * 0.68f, midY + 12f),
                        end = Offset(w * 0.36f, midY + 26f),
                        strokeWidth = 3f,
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 8f), 0f)
                    )
                    drawCircle(color = TelemetryCyan, radius = 9f, center = Offset(w * 0.28f, midY))
                    drawContext.canvas.nativeCanvas.drawText("B738 (3.5 NM)", w * 0.16f, midY - 24f, warnPaint)
                }
                "HEADON" -> {
                    drawLine(
                        color = ConflictRed.copy(alpha = 0.6f),
                        start = Offset(w * 0.18f, midY),
                        end = Offset(w * 0.82f, midY),
                        strokeWidth = 3f,
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 10f), 0f)
                    )
                    drawCircle(color = PhosphorMint, radius = 10f, center = Offset(w * 0.22f, midY))
                    drawCircle(color = TelemetryCyan, radius = 10f, center = Offset(w * 0.78f, midY))
                    drawContext.canvas.nativeCanvas.drawText("THY402 FL340 ->", w * 0.10f, midY - 24f, labelPaint)
                    drawContext.canvas.nativeCanvas.drawText("<- UAE811 FL340", w * 0.62f, midY + 38f, labelPaint)
                    drawContext.canvas.nativeCanvas.drawText("18 NM", w * 0.46f, midY - 14f, warnPaint)
                }
                "RUNWAY" -> {
                    // Runway + vehicle crossing + arriving jet
                    drawLine(
                        color = TextPrimary,
                        start = Offset(w * 0.42f, midY),
                        end = Offset(w * 0.90f, midY),
                        strokeWidth = 14f
                    )
                    drawCircle(color = ConflictRed, radius = 10f, center = Offset(w * 0.65f, midY))
                    drawContext.canvas.nativeCanvas.drawText("VEHICLE!", w * 0.60f, midY - 24f, warnPaint)
                    drawCircle(color = TelemetryCyan, radius = 10f, center = Offset(w * 0.18f, midY))
                    drawLine(
                        color = TelemetryCyan,
                        start = Offset(w * 0.18f, midY),
                        end = Offset(w * 0.40f, midY),
                        strokeWidth = 3f,
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f), 0f)
                    )
                    drawContext.canvas.nativeCanvas.drawText("LH718 FINAL 1.5 NM", w * 0.08f, midY - 24f, labelPaint)
                }
                else -> {
                    // NORDO / Weather storm cell
                    drawCircle(
                        color = CautionAmber.copy(alpha = 0.28f),
                        radius = 48f,
                        center = Offset(w * 0.56f, midY)
                    )
                    drawCircle(
                        color = CautionAmber,
                        radius = 48f,
                        center = Offset(w * 0.56f, midY),
                        style = Stroke(width = 3f)
                    )
                    drawCircle(color = TelemetryCyan, radius = 10f, center = Offset(w * 0.22f, midY))
                    drawContext.canvas.nativeCanvas.drawText(
                        if (diagramType == "NORDO") "TKM305 [7600]" else "CELL / WIND SHEAR",
                        w * 0.14f,
                        midY - 24f,
                        warnPaint
                    )
                }
            }
        }
    }
}
