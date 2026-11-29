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
import androidx.compose.material.icons.filled.AltRoute
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.FlightLand
import androidx.compose.material.icons.filled.Radar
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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.UiState
import com.example.domain.MaryAirportCatalog
import com.example.domain.MaryAirportScenario
import com.example.domain.ScenarioChoice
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
fun MaryAirportScreen(
    traineeViewModel: TraineeViewModel,
    onNavigateBack: () -> Unit,
    onLaunchRadar: () -> Unit
) {
    val profileState by traineeViewModel.profileState.collectAsStateWithLifecycle()
    val completedIds = when (val state = profileState) {
        is UiState.Success -> state.data?.scenariosCompleted ?: emptyList()
        else -> emptyList()
    }

    var selectedTab by remember { mutableIntStateOf(0) } // 0 = Runways & Patterns, 1 = Mary Scenarios
    var useSouthRunways by remember { mutableStateOf(true) } // true = 17R/17L, false = 35L/35R
    var activeScenario by remember { mutableStateOf<MaryAirportScenario?>(null) }

    BackHandler {
        if (activeScenario != null) {
            activeScenario = null
        } else {
            onNavigateBack()
        }
    }

    if (activeScenario != null) {
        MaryScenarioPlayer(
            scenario = activeScenario!!,
            onBack = { activeScenario = null },
            onCompleted = { choice ->
                traineeViewModel.saveScenarioResult(
                    scenarioId = activeScenario!!.id,
                    title = "UTAM/UMAM: ${activeScenario!!.titleTk}",
                    isOptimal = choice.isOptimal
                )
            }
        )
        return
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(
            modifier = Modifier.widthIn(max = 700.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Top bar with Back
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                IconButton(
                    onClick = onNavigateBack,
                    modifier = Modifier.testTag("mary_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Yza",
                        tint = TextPrimary
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "UTAM / UMAM • MARY HALKARA HOWA MENZILI",
                        style = MaterialTheme.typography.labelSmall,
                        color = PhosphorMint
                    )
                    Text(
                        text = "Mary Aerodrom & Aýlaw Moduly",
                        style = MaterialTheme.typography.titleLarge,
                        color = TextPrimary
                    )
                }
                Button(
                    onClick = onLaunchRadar,
                    modifier = Modifier.testTag("mary_launch_radar_btn")
                ) {
                    Icon(Icons.Filled.Radar, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Radar")
                }
            }

            // Aerodrome Quick Spec Card
            Surface(
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    MarySpecMini("Belentlik", "${MaryAirportCatalog.ELEVATION_FT} ft (${MaryAirportCatalog.ELEVATION_M}m)")
                    MarySpecMini("Tower", MaryAirportCatalog.TOWER_FREQ)
                    MarySpecMini("Approach", MaryAirportCatalog.APPROACH_FREQ)
                    MarySpecMini("Meteo", MaryAirportCatalog.METEO_FREQ)
                }
            }

            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                SegmentedButton(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
                    modifier = Modifier.testTag("mary_tab_patterns")
                ) {
                    Text("Zolaklar we Aýlaw")
                }
                SegmentedButton(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
                    modifier = Modifier.testTag("mary_tab_scenarios")
                ) {
                    Text("UTAM Ýagdaýlar (${MaryAirportCatalog.scenarios.size})")
                }
            }

            if (selectedTab == 0) {
                // Runway Configuration Selector
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        color = if (useSouthRunways) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
                        border = BorderStroke(
                            1.dp,
                            if (useSouthRunways) PhosphorMint else MaterialTheme.colorScheme.outline
                        ),
                        shape = MaterialTheme.shapes.small,
                        modifier = Modifier
                            .weight(1f)
                            .clickable { useSouthRunways = true }
                            .testTag("cfg_south_17")
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Text(
                                text = "Günorta (170°)",
                                style = MaterialTheme.typography.labelLarge,
                                color = if (useSouthRunways) PhosphorMint else TextPrimary
                            )
                            Text(
                                text = "RWY 17R (ILS) & 17L",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextSecondary
                            )
                        }
                    }
                    Surface(
                        color = if (!useSouthRunways) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
                        border = BorderStroke(
                            1.dp,
                            if (!useSouthRunways) PhosphorMint else MaterialTheme.colorScheme.outline
                        ),
                        shape = MaterialTheme.shapes.small,
                        modifier = Modifier
                            .weight(1f)
                            .clickable { useSouthRunways = false }
                            .testTag("cfg_north_35")
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Text(
                                text = "Demirgazyk (350°)",
                                style = MaterialTheme.typography.labelLarge,
                                color = if (!useSouthRunways) PhosphorMint else TextPrimary
                            )
                            Text(
                                text = "RWY 35L & 35R",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextSecondary
                            )
                        }
                    }
                }

                // Aerodrome & Traffic Pattern Diagram Canvas
                MaryAerodromeSchematicCanvas(useSouthRunways = useSouthRunways)

                // Active Runway Specs
                val activeRunways = if (useSouthRunways) {
                    MaryAirportCatalog.runwaysSouthOps
                } else {
                    MaryAirportCatalog.runwaysNorthOps
                }

                Text(
                    text = "AKTIV ZOLAK KONFIGURASIÝALARY",
                    style = MaterialTheme.typography.labelMedium,
                    color = TelemetryCyan
                )

                activeRunways.forEach { rwy ->
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        shape = MaterialTheme.shapes.medium,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.FlightLand,
                                        contentDescription = null,
                                        tint = PhosphorMint,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text(
                                        text = "${rwy.designator} (${rwy.trueHeadingDeg}°)",
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                        color = PhosphorMint
                                    )
                                }
                                Text(
                                    text = "${rwy.lengthMeters}m × ${rwy.widthMeters}m",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = CautionAmber
                                )
                            }
                            Text(
                                text = "Yaklaşma: ${rwy.approachTypeTk}${rwy.ilsFreqMhz?.let { " • ILS $it" } ?: ""}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextPrimary
                            )
                            Text(
                                text = "Aýlaw: ${rwy.patternDirectionTk} (${rwy.patternAltitudeFt} ft MSL)",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TelemetryCyan
                            )
                            Text(
                                text = "Örtük: ${rwy.surfaceTk}",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextSecondary
                            )
                        }
                    }
                }

                Text(
                    text = "ÝERLI UÇUŞ AÝLAW SHEMALARY (TRAFFIC PATTERNS)",
                    style = MaterialTheme.typography.labelMedium,
                    color = CautionAmber
                )

                MaryAirportCatalog.trafficPatterns.forEach { pattern ->
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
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
                                    imageVector = Icons.Filled.AltRoute,
                                    contentDescription = null,
                                    tint = CautionAmber,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = pattern.titleTk,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = TextPrimary
                                )
                            }
                            Text(
                                text = "${pattern.runwayPair} • ${pattern.circuitSideTk}",
                                style = MaterialTheme.typography.labelMedium,
                                color = TelemetryCyan
                            )
                            Text(
                                text = "Belentlik: ${pattern.patternAltitudeMslFt} ft MSL (${pattern.patternAltitudeAglFt} ft AGL) • Maks. tizlik: ${pattern.maxSpeedKt} KT",
                                style = MaterialTheme.typography.labelSmall,
                                color = PhosphorMint
                            )
                            Text(
                                text = "Giriş: ${pattern.entryFix}",
                                style = MaterialTheme.typography.labelSmall,
                                color = CautionAmber
                            )
                            Text(
                                text = pattern.notesTk,
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextSecondary
                            )
                        }
                    }
                }
            } else {
                // Dedicated Mary Airport Scenarios List
                Text(
                    text = "Mary Halkara Howa Menzili (UTAM/UMAM) üçin ýörite zolak konfigurasiýasy we aýlaw ýagdaýlary:",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )

                MaryAirportCatalog.scenarios.forEach { scenario ->
                    val isDone = completedIds.contains(scenario.id)
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(
                            1.dp,
                            if (isDone) PhosphorMint.copy(alpha = 0.65f) else MaterialTheme.colorScheme.outline
                        ),
                        shape = MaterialTheme.shapes.medium,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { activeScenario = scenario }
                            .testTag("mary_scenario_${scenario.id}")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Surface(
                                color = if (isDone) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.secondaryContainer,
                                shape = MaterialTheme.shapes.small,
                                modifier = Modifier.size(42.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = if (isDone) Icons.Filled.CheckCircle else Icons.Filled.FlightLand,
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
                                Text(
                                    text = "${scenario.runwayConfigLabel} • ${scenario.difficultyTk}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = CautionAmber
                                )
                                Text(
                                    text = scenario.titleTk,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = TextPrimary
                                )
                                Text(
                                    text = scenario.trafficPatternLabel,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TelemetryCyan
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

@Composable
private fun MarySpecMini(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = label, style = MaterialTheme.typography.labelSmall, color = TextMuted)
        Text(
            text = value,
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
            color = TextPrimary
        )
    }
}

@Composable
private fun MaryAerodromeSchematicCanvas(useSouthRunways: Boolean) {
    val labelPaint = remember {
        android.graphics.Paint().apply {
            color = android.graphics.Color.parseColor("#E6F1F8")
            textSize = 24f
            typeface = android.graphics.Typeface.MONOSPACE
            isAntiAlias = true
        }
    }
    val mintPaint = remember {
        android.graphics.Paint().apply {
            color = android.graphics.Color.parseColor("#00E5A3")
            textSize = 24f
            typeface = android.graphics.Typeface.MONOSPACE
            isAntiAlias = true
        }
    }
    val cyanPaint = remember {
        android.graphics.Paint().apply {
            color = android.graphics.Color.parseColor("#38BDF8")
            textSize = 22f
            typeface = android.graphics.Typeface.MONOSPACE
            isAntiAlias = true
        }
    }
    val amberPaint = remember {
        android.graphics.Paint().apply {
            color = android.graphics.Color.parseColor("#F59E0B")
            textSize = 22f
            typeface = android.graphics.Typeface.MONOSPACE
            isAntiAlias = true
        }
    }

    Card(
        colors = CardDefaults.cardColors(containerColor = RadarObsidian),
        border = BorderStroke(1.dp, RadarOutline),
        shape = MaterialTheme.shapes.large,
        modifier = Modifier
            .fillMaxWidth()
            .height(250.dp)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            // Grid lines
            for (i in 1..5) {
                drawLine(
                    color = PhosphorMint.copy(alpha = 0.07f),
                    start = Offset(w * i / 6f, 0f),
                    end = Offset(w * i / 6f, h),
                    strokeWidth = 1f
                )
            }

            // Left-hand Circuit (West side of 17R/35L)
            drawRoundRect(
                color = TelemetryCyan.copy(alpha = 0.55f),
                topLeft = Offset(w * 0.14f, h * 0.22f),
                size = Size(w * 0.24f, h * 0.56f),
                cornerRadius = CornerRadius(24f, 24f),
                style = Stroke(width = 3f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 8f), 0f))
            )

            // Right-hand Circuit (East side of 17L/35R)
            drawRoundRect(
                color = CautionAmber.copy(alpha = 0.55f),
                topLeft = Offset(w * 0.62f, h * 0.27f),
                size = Size(w * 0.24f, h * 0.46f),
                cornerRadius = CornerRadius(24f, 24f),
                style = Stroke(width = 3f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f), 0f))
            )

            // Primary Runway 17R / 35L (3800m, West)
            val rwy17Rx = w * 0.39f
            drawLine(
                color = TextPrimary,
                start = Offset(rwy17Rx, h * 0.18f),
                end = Offset(rwy17Rx, h * 0.82f),
                strokeWidth = 12f
            )

            // Secondary Runway 17L / 35R (2800m, East)
            val rwy17Lx = w * 0.61f
            drawLine(
                color = TextSecondary,
                start = Offset(rwy17Lx, h * 0.25f),
                end = Offset(rwy17Lx, h * 0.75f),
                strokeWidth = 9f
            )

            // Taxiways TWY A, B, C + Terminal Apron
            drawLine(
                color = CautionAmber.copy(alpha = 0.7f),
                start = Offset(rwy17Rx, h * 0.50f),
                end = Offset(rwy17Lx, h * 0.50f),
                strokeWidth = 4f
            )
            drawRect(
                color = PhosphorMint.copy(alpha = 0.3f),
                topLeft = Offset(w * 0.45f, h * 0.44f),
                size = Size(w * 0.10f, h * 0.12f)
            )
            drawContext.canvas.nativeCanvas.drawText("APRON", w * 0.455f, h * 0.59f, amberPaint)

            // Approach cone & labels depending on South (17R/17L) vs North (35L/35R)
            if (useSouthRunways) {
                drawLine(
                    color = PhosphorMint,
                    start = Offset(rwy17Rx, h * 0.04f),
                    end = Offset(rwy17Rx, h * 0.17f),
                    strokeWidth = 4f,
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 6f), 0f)
                )
                drawContext.canvas.nativeCanvas.drawText("17R (3800m)", rwy17Rx - 55f, h * 0.15f, mintPaint)
                drawContext.canvas.nativeCanvas.drawText("17L (2800m)", rwy17Lx - 45f, h * 0.21f, labelPaint)
                drawContext.canvas.nativeCanvas.drawText("ILS 109.7", rwy17Rx - 55f, h * 0.92f, mintPaint)
            } else {
                drawLine(
                    color = PhosphorMint,
                    start = Offset(rwy17Rx, h * 0.96f),
                    end = Offset(rwy17Rx, h * 0.83f),
                    strokeWidth = 4f,
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 6f), 0f)
                )
                drawContext.canvas.nativeCanvas.drawText("35L (3800m)", rwy17Rx - 55f, h * 0.92f, mintPaint)
                drawContext.canvas.nativeCanvas.drawText("35R (2800m)", rwy17Lx - 45f, h * 0.84f, labelPaint)
                drawContext.canvas.nativeCanvas.drawText("VOR/RNAV", rwy17Rx - 50f, h * 0.14f, mintPaint)
            }

            drawContext.canvas.nativeCanvas.drawText("DOWNWIND", w * 0.04f, h * 0.45f, cyanPaint)
            drawContext.canvas.nativeCanvas.drawText("2400 FT", w * 0.05f, h * 0.54f, cyanPaint)
            drawContext.canvas.nativeCanvas.drawText("VFR 1900 FT", w * 0.72f, h * 0.48f, amberPaint)
        }
    }
}

@Composable
private fun MaryScenarioPlayer(
    scenario: MaryAirportScenario,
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
                IconButton(onClick = onBack) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Yza",
                        tint = TextPrimary
                    )
                }
                Column {
                    Text(
                        text = "UTAM/UMAM • ${scenario.runwayConfigLabel}",
                        style = MaterialTheme.typography.labelMedium,
                        color = PhosphorMint
                    )
                    Text(
                        text = scenario.titleTk,
                        style = MaterialTheme.typography.titleLarge,
                        color = TextPrimary
                    )
                }
            }

            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = scenario.trafficPatternLabel,
                        style = MaterialTheme.typography.labelMedium,
                        color = TelemetryCyan
                    )
                    Text(
                        text = scenario.briefingTk,
                        style = MaterialTheme.typography.bodyLarge,
                        color = TextPrimary
                    )
                }
            }

            Text(
                text = "DISPETÇER KARARYNY SAÝLAŇ:",
                style = MaterialTheme.typography.labelMedium,
                color = CautionAmber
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
                        .testTag("mary_choice_$idx")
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
                        .testTag("mary_scenario_done")
                ) {
                    Text("Sanawa gaýt")
                }
            }
        }
    }
}
