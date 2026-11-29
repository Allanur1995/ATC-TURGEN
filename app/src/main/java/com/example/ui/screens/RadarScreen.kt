package com.example.ui.screens

import androidx.compose.animation.animateColor
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.FlightLand
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.domain.AircraftTarget
import com.example.domain.ConflictPair
import com.example.domain.RadarScenarios
import com.example.domain.RadioLogEntry
import com.example.ui.theme.CautionAmber
import com.example.ui.theme.ConflictRed
import com.example.ui.theme.PhosphorMint
import com.example.ui.theme.RadarObsidian
import com.example.ui.theme.RadarOutline
import com.example.ui.theme.RadarSurface
import com.example.ui.theme.TelemetryCyan
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.viewmodel.RadarViewModel
import com.example.ui.viewmodel.TraineeViewModel
import kotlinx.coroutines.delay
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

@Composable
fun RadarScreen(
    radarViewModel: RadarViewModel,
    traineeViewModel: TraineeViewModel
) {
    val state by radarViewModel.uiState.collectAsStateWithLifecycle()
    val selectedAircraft = state.aircraft.find { it.id == state.selectedAircraftId && !it.isLanded }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 14.dp, vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Column(
            modifier = Modifier.widthIn(max = 720.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Scenario Selector Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                RadarScenarios.all.forEach { scenario ->
                    val selected = scenario.id == state.scenario.id
                    FilterChip(
                        selected = selected,
                        onClick = { radarViewModel.selectScenario(scenario) },
                        label = {
                            Text(
                                text = scenario.difficultyLabel,
                                style = MaterialTheme.typography.labelLarge
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                            selectedLabelColor = MaterialTheme.colorScheme.primary
                        ),
                        modifier = Modifier.testTag("scenario_chip_${scenario.id}")
                    )
                }
            }

            // KPI Strip + Simulation Controls
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shape = MaterialTheme.shapes.medium,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                        KpiBadge(
                            label = "GONDY",
                            value = "${state.landedCount}/${state.scenario.targetLandings}",
                            color = PhosphorMint
                        )
                        KpiBadge(
                            label = "ÇAKNYŞMA",
                            value = "${state.totalConflictsTriggered}",
                            color = if (state.activeConflicts.isNotEmpty()) ConflictRed else TextSecondary
                        )
                        KpiBadge(
                            label = "BAL",
                            value = "${state.score}",
                            color = TelemetryCyan
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Surface(
                            color = if (state.speedMultiplier == 2) MaterialTheme.colorScheme.tertiaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                            shape = MaterialTheme.shapes.small,
                            modifier = Modifier
                                .clickable { radarViewModel.toggleSpeedMultiplier() }
                                .testTag("radar_speed_button")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Speed,
                                    contentDescription = "Simulyasiýa tizligi",
                                    tint = if (state.speedMultiplier == 2) CautionAmber else TextSecondary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = "${state.speedMultiplier}x",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (state.speedMultiplier == 2) CautionAmber else TextPrimary
                                )
                            }
                        }

                        IconButton(
                            onClick = { radarViewModel.toggleRunning() },
                            modifier = Modifier.testTag("radar_play_pause_button")
                        ) {
                            Icon(
                                imageVector = if (state.isRunning) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                                contentDescription = if (state.isRunning) "Duruz" else "Dowam et",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }

                        IconButton(
                            onClick = { radarViewModel.resetScenario() },
                            modifier = Modifier.testTag("radar_reset_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Refresh,
                                contentDescription = "Täzeden başla",
                                tint = TextSecondary
                            )
                        }
                    }
                }
            }

            // Completion Banner
            if (state.isCompleted) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                    border = BorderStroke(1.dp, PhosphorMint),
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.CheckCircle,
                                    contentDescription = null,
                                    tint = PhosphorMint,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = "Missiýa tamamlandy!",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = PhosphorMint
                                )
                            }
                            Text(
                                text = "Jemi bal: ${state.score} • Çaknyşmalar: ${state.totalConflictsTriggered}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextPrimary
                            )
                        }

                        if (!state.resultSaved) {
                            Button(
                                onClick = {
                                    traineeViewModel.saveRadarSession(
                                        scenarioId = state.scenario.id,
                                        title = state.scenario.titleTk,
                                        score = state.score,
                                        landed = state.landedCount.toLong(),
                                        conflicts = state.totalConflictsTriggered.toLong(),
                                        durationSeconds = state.elapsedSeconds
                                    )
                                    radarViewModel.markResultSaved()
                                },
                                modifier = Modifier.testTag("radar_save_result_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Save,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Ýatda sakla")
                            }
                        } else {
                            Text(
                                text = "Saklandy ✓",
                                style = MaterialTheme.typography.labelLarge,
                                color = PhosphorMint
                            )
                        }
                    }
                }
            }

            // Interactive ATC Radar Scope Canvas
            RadarScopeCanvas(
                aircraft = state.aircraft,
                selectedId = state.selectedAircraftId,
                conflicts = state.activeConflicts,
                runwayLabel = state.scenario.runwayLabel,
                windLabel = state.scenario.windLabel,
                onSelectAircraft = { radarViewModel.selectAircraft(it) }
            )

            // Quick Aircraft Flight Strip Selector
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                state.aircraft.filter { !it.isLanded }.forEach { ac ->
                    val isSelected = ac.id == state.selectedAircraftId
                    val isInConflict = state.activeConflicts.any { it.firstId == ac.id || it.secondId == ac.id }
                    val borderColor = when {
                        isInConflict -> ConflictRed
                        ac.isEmergency -> CautionAmber
                        isSelected -> PhosphorMint
                        else -> RadarOutline
                    }
                    Surface(
                        color = if (isSelected) MaterialTheme.colorScheme.primaryContainer else RadarSurface,
                        shape = MaterialTheme.shapes.small,
                        border = BorderStroke(1.5.dp, borderColor),
                        modifier = Modifier
                            .clickable { radarViewModel.selectAircraft(ac.id) }
                            .testTag("flight_strip_${ac.callsign}")
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = ac.callsign,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (ac.isEmergency) CautionAmber else TextPrimary
                                )
                                if (ac.isEmergency) {
                                    Text(
                                        text = "7700",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = ConflictRed
                                    )
                                }
                            }
                            Text(
                                text = "${ac.altitudeFt / 100}FL • ${ac.headingDeg.toInt().toString().padStart(3, '0')}° • ${ac.speedKt}kt",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextSecondary
                            )
                        }
                    }
                }
            }

            // Selected Aircraft Command Deck
            if (selectedAircraft != null) {
                AircraftCommandDeck(
                    aircraft = selectedAircraft,
                    runwayLabel = state.scenario.runwayLabel,
                    onHeadingChange = { radarViewModel.commandHeading(selectedAircraft.id, it) },
                    onAltitudeChange = { radarViewModel.commandAltitude(selectedAircraft.id, it) },
                    onSpeedChange = { radarViewModel.commandSpeed(selectedAircraft.id, it) },
                    onClearIls = { radarViewModel.clearIlsApproach(selectedAircraft.id) }
                )
            }

            // Live ICAO Radio Readback Log
            RadioLogCard(logs = state.radioLogs)
        }
    }
}

@Composable
private fun KpiBadge(label: String, value: String, color: Color) {
    Column {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = TextMuted
        )
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = color
        )
    }
}

@Composable
private fun RadarScopeCanvas(
    aircraft: List<AircraftTarget>,
    selectedId: String?,
    conflicts: List<ConflictPair>,
    runwayLabel: String,
    windLabel: String,
    onSelectAircraft: (String) -> Unit
) {
    var sweepAngle by remember { mutableFloatStateOf(0f) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(40L)
            sweepAngle = (sweepAngle + 3f) % 360f
        }
    }

    val infiniteTransition = rememberInfiniteTransition(label = "conflict_pulse")
    val pulseColor by infiniteTransition.animateColor(
        initialValue = ConflictRed,
        targetValue = ConflictRed.copy(alpha = 0.25f),
        animationSpec = infiniteRepeatable(
            animation = tween(550),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_color"
    )

    val textPaint = remember {
        android.graphics.Paint().apply {
            color = android.graphics.Color.parseColor("#E6F1F8")
            textSize = 26f
            typeface = android.graphics.Typeface.MONOSPACE
            isAntiAlias = true
        }
    }
    val subTextPaint = remember {
        android.graphics.Paint().apply {
            color = android.graphics.Color.parseColor("#93AABF")
            textSize = 22f
            typeface = android.graphics.Typeface.MONOSPACE
            isAntiAlias = true
        }
    }
    val waypointPaint = remember {
        android.graphics.Paint().apply {
            color = android.graphics.Color.parseColor("#38BDF8")
            textSize = 21f
            typeface = android.graphics.Typeface.MONOSPACE
            isAntiAlias = true
        }
    }

    Card(
        colors = CardDefaults.cardColors(containerColor = RadarObsidian),
        border = BorderStroke(1.5.dp, RadarOutline),
        shape = MaterialTheme.shapes.large,
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(1.05f)
            .clip(MaterialTheme.shapes.large)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .pointerInput(aircraft) {
                        detectTapGestures { tapOffset ->
                            val scopeRadiusPx = minOf(size.width, size.height) * 0.45f
                            val centerX = size.width / 2f
                            val centerY = size.height / 2f
                            val pxPerNm = scopeRadiusPx / 28f

                            val nearest = aircraft
                                .filter { !it.isLanded }
                                .minByOrNull { ac ->
                                    val ax = centerX + ac.xNm * pxPerNm
                                    val ay = centerY + ac.yNm * pxPerNm
                                    hypot(tapOffset.x - ax, tapOffset.y - ay)
                                }
                            if (nearest != null) {
                                val ax = centerX + nearest.xNm * pxPerNm
                                val ay = centerY + nearest.yNm * pxPerNm
                                if (hypot(tapOffset.x - ax, tapOffset.y - ay) < 75f) {
                                    onSelectAircraft(nearest.id)
                                }
                            }
                        }
                    }
            ) {
                val center = Offset(size.width / 2f, size.height / 2f)
                val maxRadius = minOf(size.width, size.height) * 0.45f
                val pxPerNm = maxRadius / 28f

                // Range rings (10 NM, 20 NM, 28 NM)
                listOf(10f, 20f, 28f).forEach { ringNm ->
                    drawCircle(
                        color = PhosphorMint.copy(alpha = 0.16f),
                        radius = ringNm * pxPerNm,
                        center = center,
                        style = Stroke(width = 1.5f)
                    )
                }

                // Crosshairs
                drawLine(
                    color = PhosphorMint.copy(alpha = 0.12f),
                    start = Offset(center.x - maxRadius, center.y),
                    end = Offset(center.x + maxRadius, center.y),
                    strokeWidth = 1f
                )
                drawLine(
                    color = PhosphorMint.copy(alpha = 0.12f),
                    start = Offset(center.x, center.y - maxRadius),
                    end = Offset(center.x, center.y + maxRadius),
                    strokeWidth = 1f
                )

                // Radar sweep beam
                val sweepRad = Math.toRadians(sweepAngle.toDouble())
                val sweepEnd = Offset(
                    x = center.x + (sin(sweepRad) * maxRadius).toFloat(),
                    y = center.y - (cos(sweepRad) * maxRadius).toFloat()
                )
                drawLine(
                    brush = Brush.linearGradient(
                        colors = listOf(PhosphorMint.copy(alpha = 0.05f), PhosphorMint.copy(alpha = 0.45f)),
                        start = center,
                        end = sweepEnd
                    ),
                    start = center,
                    end = sweepEnd,
                    strokeWidth = 3f
                )

                // UTAM Mary Parallel Runways 17R/35L (170 deg) & 17L/35R + Extended ILS Localizer (350 deg radial)
                val ilsRad = Math.toRadians(350.0)
                val ilsEnd = Offset(
                    x = center.x + (sin(ilsRad) * 15f * pxPerNm).toFloat(),
                    y = center.y - (cos(ilsRad) * 15f * pxPerNm).toFloat()
                )
                drawLine(
                    color = TelemetryCyan.copy(alpha = 0.5f),
                    start = center,
                    end = ilsEnd,
                    strokeWidth = 2f,
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f), 0f)
                )
                val rwyRad = Math.toRadians(170.0)
                val rwyHalf = 1.6f * pxPerNm
                // Primary RWY 17R/35L (3800m)
                drawLine(
                    color = TextPrimary,
                    start = Offset(
                        center.x - (sin(rwyRad) * rwyHalf).toFloat(),
                        center.y + (cos(rwyRad) * rwyHalf).toFloat()
                    ),
                    end = Offset(
                        center.x + (sin(rwyRad) * rwyHalf).toFloat(),
                        center.y - (cos(rwyRad) * rwyHalf).toFloat()
                    ),
                    strokeWidth = 5f
                )
                // Parallel RWY 17L/35R (2800m) offset slightly East
                val parallelOffsetX = 6f
                val parallelHalf = 1.2f * pxPerNm
                drawLine(
                    color = TextSecondary,
                    start = Offset(
                        center.x + parallelOffsetX - (sin(rwyRad) * parallelHalf).toFloat(),
                        center.y + (cos(rwyRad) * parallelHalf).toFloat()
                    ),
                    end = Offset(
                        center.x + parallelOffsetX + (sin(rwyRad) * parallelHalf).toFloat(),
                        center.y - (cos(rwyRad) * parallelHalf).toFloat()
                    ),
                    strokeWidth = 3f
                )

                // Waypoints
                RadarScenarios.waypoints.forEach { wp ->
                    val wx = center.x + wp.xNm * pxPerNm
                    val wy = center.y + wp.yNm * pxPerNm
                    drawCircle(
                        color = TelemetryCyan.copy(alpha = 0.6f),
                        radius = 4f,
                        center = Offset(wx, wy),
                        style = Stroke(width = 2f)
                    )
                    drawContext.canvas.nativeCanvas.drawText(
                        wp.name,
                        wx + 8f,
                        wy + 6f,
                        waypointPaint
                    )
                }

                // Aircraft targets
                aircraft.filter { !it.isLanded }.forEach { ac ->
                    val pos = Offset(center.x + ac.xNm * pxPerNm, center.y + ac.yNm * pxPerNm)
                    val isSelected = ac.id == selectedId
                    val isInConflict = conflicts.any { it.firstId == ac.id || it.secondId == ac.id }

                    // History trail dots
                    ac.trail.forEachIndexed { idx, (tx, ty) ->
                        val alpha = ((idx + 1).toFloat() / (ac.trail.size + 1)) * 0.45f
                        drawCircle(
                            color = PhosphorMint.copy(alpha = alpha),
                            radius = 2.5f,
                            center = Offset(center.x + tx * pxPerNm, center.y + ty * pxPerNm)
                        )
                    }

                    // Conflict pulsing ring (5 NM scale indicator)
                    if (isInConflict) {
                        drawCircle(
                            color = pulseColor,
                            radius = 2.5f * pxPerNm,
                            center = pos,
                            style = Stroke(width = 3f)
                        )
                    }

                    val targetColor = when {
                        isInConflict -> ConflictRed
                        ac.isEmergency -> CautionAmber
                        ac.clearedApproach -> TelemetryCyan
                        isSelected -> PhosphorMint
                        else -> PhosphorMint.copy(alpha = 0.85f)
                    }

                    // Velocity vector leader line
                    val hdgRad = Math.toRadians(ac.headingDeg.toDouble())
                    val leaderLen = (ac.speedKt / 240f) * 38f
                    drawLine(
                        color = targetColor,
                        start = pos,
                        end = Offset(
                            pos.x + (sin(hdgRad) * leaderLen).toFloat(),
                            pos.y - (cos(hdgRad) * leaderLen).toFloat()
                        ),
                        strokeWidth = 2.5f
                    )

                    // Target symbol
                    drawCircle(
                        color = targetColor,
                        radius = if (isSelected) 9f else 6.5f,
                        center = pos
                    )
                    if (isSelected) {
                        drawCircle(
                            color = Color.White,
                            radius = 14f,
                            center = pos,
                            style = Stroke(width = 2f)
                        )
                    }

                    // Data block
                    val trend = when {
                        ac.targetAltitudeFt > ac.altitudeFt -> "↑"
                        ac.targetAltitudeFt < ac.altitudeFt -> "↓"
                        else -> "="
                    }
                    val flLabel = "${(ac.altitudeFt / 100).toString().padStart(2, '0')}$trend ${ac.speedKt}"
                    val labelX = (pos.x + 14f).coerceAtMost(size.width - 140f)
                    val labelY = (pos.y - 6f).coerceAtLeast(30f)

                    drawContext.canvas.nativeCanvas.drawText(
                        if (ac.isEmergency) "${ac.callsign} !" else ac.callsign,
                        labelX,
                        labelY,
                        textPaint
                    )
                    drawContext.canvas.nativeCanvas.drawText(
                        flLabel,
                        labelX,
                        labelY + 24f,
                        subTextPaint
                    )
                }
            }

            // Corner telemetry overlay
            Surface(
                color = RadarSurface.copy(alpha = 0.85f),
                shape = MaterialTheme.shapes.extraSmall,
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(10.dp)
            ) {
                Text(
                    text = "UTAA $runwayLabel • $windLabel",
                    style = MaterialTheme.typography.labelSmall,
                    color = TelemetryCyan,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }

            if (conflicts.isNotEmpty()) {
                Surface(
                    color = MaterialTheme.colorScheme.errorContainer,
                    shape = MaterialTheme.shapes.extraSmall,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(10.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Warning,
                            contentDescription = "Conflict alert",
                            tint = ConflictRed,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = "ÇAKNYŞMA HOWPY",
                            style = MaterialTheme.typography.labelSmall,
                            color = ConflictRed
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AircraftCommandDeck(
    aircraft: AircraftTarget,
    runwayLabel: String,
    onHeadingChange: (Int) -> Unit,
    onAltitudeChange: (Int) -> Unit,
    onSpeedChange: (Int) -> Unit,
    onClearIls: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        shape = MaterialTheme.shapes.medium,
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
                Column {
                    Text(
                        text = "${aircraft.callsign} • ${aircraft.aircraftType} (${aircraft.wakeCategory.code})",
                        style = MaterialTheme.typography.titleMedium,
                        color = if (aircraft.isEmergency) CautionAmber else PhosphorMint
                    )
                    Text(
                        text = "Squawk ${aircraft.squawk} • ${if (aircraft.clearedApproach) "ILS aktiw" else "Enroute/Vector"}",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary
                    )
                }

                Button(
                    onClick = onClearIls,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (aircraft.clearedApproach) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.secondary,
                        contentColor = if (aircraft.clearedApproach) TelemetryCyan else RadarObsidian
                    ),
                    modifier = Modifier.testTag("cmd_ils_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.FlightLand,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "ILS $runwayLabel",
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }

            // Heading / Altitude / Speed quick steppers
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CommandStepperColumn(
                    label = "KURS (HDG)",
                    valueText = "${aircraft.targetHeadingDeg.toInt().toString().padStart(3, '0')}°",
                    onDecrement = { onHeadingChange(aircraft.targetHeadingDeg.toInt() - 15) },
                    onIncrement = { onHeadingChange(aircraft.targetHeadingDeg.toInt() + 15) },
                    decTag = "cmd_hdg_left",
                    incTag = "cmd_hdg_right",
                    modifier = Modifier.weight(1f)
                )
                CommandStepperColumn(
                    label = "BELENTLIK",
                    valueText = "${aircraft.targetAltitudeFt} ft",
                    onDecrement = { onAltitudeChange(aircraft.targetAltitudeFt - 1000) },
                    onIncrement = { onAltitudeChange(aircraft.targetAltitudeFt + 1000) },
                    decTag = "cmd_alt_down",
                    incTag = "cmd_alt_up",
                    modifier = Modifier.weight(1f)
                )
                CommandStepperColumn(
                    label = "TIZLIK",
                    valueText = "${aircraft.targetSpeedKt} kt",
                    onDecrement = { onSpeedChange(aircraft.targetSpeedKt - 20) },
                    onIncrement = { onSpeedChange(aircraft.targetSpeedKt + 20) },
                    decTag = "cmd_spd_down",
                    incTag = "cmd_spd_up",
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun CommandStepperColumn(
    label: String,
    valueText: String,
    onDecrement: () -> Unit,
    onIncrement: () -> Unit,
    decTag: String,
    incTag: String,
    modifier: Modifier = Modifier
) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceVariant,
        shape = MaterialTheme.shapes.small,
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = TextMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = valueText,
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                color = TextPrimary
            )
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                OutlinedButton(
                    onClick = onDecrement,
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(0.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(40.dp)
                        .testTag(decTag)
                ) {
                    Text("-", style = MaterialTheme.typography.titleMedium)
                }
                OutlinedButton(
                    onClick = onIncrement,
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(0.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(40.dp)
                        .testTag(incTag)
                ) {
                    Text("+", style = MaterialTheme.typography.titleMedium)
                }
            }
        }
    }
}

@Composable
private fun RadioLogCard(logs: List<RadioLogEntry>) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        shape = MaterialTheme.shapes.medium,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = "RADIO ARAGATNAŞYK LOGY (119.300 MHz)",
                style = MaterialTheme.typography.labelSmall,
                color = TelemetryCyan
            )
            logs.take(5).forEach { entry ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "[${entry.sender}]",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = when {
                            entry.isAlert -> ConflictRed
                            entry.sender == "ATC" -> PhosphorMint
                            else -> TelemetryCyan
                        }
                    )
                    Text(
                        text = entry.message,
                        style = MaterialTheme.typography.bodyMedium,
                        color = if (entry.isAlert) ConflictRed else TextPrimary,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}
