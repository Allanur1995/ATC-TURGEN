package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Air
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.MilitaryTech
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.auth.signOutUser
import com.example.data.TraineeProfile
import com.example.data.TraineeRank
import com.example.data.UiState
import com.example.domain.EmergencyType
import com.example.domain.MaryAirportCatalog
import com.example.domain.MetarTokenInfo
import com.example.domain.PhraseologyValidator
import com.example.domain.RadarScenarios
import com.example.domain.TrainingCatalog
import com.example.ui.theme.CautionAmber
import com.example.ui.theme.ConflictRed
import com.example.ui.theme.PhosphorMint
import com.example.ui.theme.TelemetryCyan
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.viewmodel.TraineeViewModel
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AcademyScreen(
    traineeViewModel: TraineeViewModel,
    onNavigateToBadges: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember { CredentialManager.create(context) }

    val profileState by traineeViewModel.profileState.collectAsStateWithLifecycle()
    val sessionsState by traineeViewModel.sessionsState.collectAsStateWithLifecycle()

    var showEditDialog by remember { mutableStateOf(false) }
    var selectedSampleIdx by remember { mutableIntStateOf(0) }
    val activeSample = TrainingCatalog.metarSamples[selectedSampleIdx]
    var selectedToken by remember(selectedSampleIdx) { mutableStateOf<MetarTokenInfo?>(activeSample.tokens.firstOrNull()) }

    // Wind component calculator state for UTAM RWY 17R (170 deg)
    var windDirDeg by remember { mutableFloatStateOf(210f) }
    var windSpeedKt by remember { mutableFloatStateOf(18f) }

    val currentProfile = (profileState as? UiState.Success)?.data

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
            // User Profile Dashboard Card (Simulation Hours, Completion Rates, Rank)
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                shape = MaterialTheme.shapes.large,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(125.dp)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_radar_briefing_1795802459255),
                            contentDescription = "Radar okuw şekili",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        listOf(Color.Transparent, MaterialTheme.colorScheme.surface)
                                    )
                                )
                        )
                        Row(
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = currentProfile?.controllerCallsign ?: "UTAM-TWR",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = PhosphorMint
                                )
                                Text(
                                    text = currentProfile?.displayName ?: "Dispetçer",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = TextPrimary
                                )
                            }
                            Row {
                                IconButton(
                                    onClick = { showEditDialog = true },
                                    modifier = Modifier.testTag("edit_profile_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Edit,
                                        contentDescription = "Profili üýtget",
                                        tint = TelemetryCyan
                                    )
                                }
                                IconButton(
                                    onClick = { signOutUser(credentialManager, scope) },
                                    modifier = Modifier.testTag("sign_out_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.Logout,
                                        contentDescription = stringResource(R.string.sign_out),
                                        tint = ConflictRed
                                    )
                                }
                            }
                        }
                    }

                    when (val pState = profileState) {
                        is UiState.Loading -> {
                            Row(
                                modifier = Modifier.padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                                Text("Profil ýüklenýär...", style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                        is UiState.Error -> {
                            Text(
                                text = pState.message,
                                style = MaterialTheme.typography.bodyMedium,
                                color = ConflictRed,
                                modifier = Modifier.padding(16.dp)
                            )
                        }
                        is UiState.Success -> {
                            ProfileStatsBody(profile = pState.data ?: TraineeProfile())
                        }
                    }
                }
            }

            // Gamification Badges & Daily Missions Navigation Card
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, PhosphorMint.copy(alpha = 0.5f)),
                shape = MaterialTheme.shapes.large,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onNavigateToBadges() }
                    .testTag("card_navigate_badges")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Surface(
                        color = PhosphorMint.copy(alpha = 0.2f),
                        shape = MaterialTheme.shapes.medium,
                        modifier = Modifier.size(46.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Filled.MilitaryTech,
                                contentDescription = null,
                                tint = PhosphorMint,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "GAMLIFICATION • BADAÝLAR & GÜNLÜK TABŞYRYKLAR",
                            style = MaterialTheme.typography.labelSmall,
                            color = PhosphorMint
                        )
                        Text(
                            text = "Baş Dispetçer we Gyssagly Pro Badaýlary",
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary
                        )
                    }
                }
            }

            // D3 / Recharts style Progress Trend Chart
            when (val sState = sessionsState) {
                is UiState.Success -> {
                    ProgressChartCard(sessions = sState.data)
                }
                else -> {
                    ProgressChartCard(sessions = emptyList())
                }
            }

            // ATC Audio Manager Panel (Radio Static & Cockpit Engine Drone)
            AtcAudioPanel()

            // Extra ATC Tool 1: UTAM Runway 17R/17L Crosswind & Headwind Calculator
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                shape = MaterialTheme.shapes.large,
                modifier = Modifier.fillMaxWidth()
            ) {
                val angleRad = Math.toRadians((windDirDeg - 170f).toDouble())
                val headwind = (windSpeedKt * cos(angleRad)).roundToInt()
                val crosswind = abs((windSpeedKt * sin(angleRad)).roundToInt())
                val crosswindWarning = crosswind >= 20

                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Air,
                            contentDescription = null,
                            tint = TelemetryCyan,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = "UTAM Şemal Komponenti (RWY 17R — 170°)",
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary
                        )
                    }

                    Text(
                        text = "Şemalyň ugry: ${windDirDeg.roundToInt().toString().padStart(3, '0')}° • Tizligi: ${windSpeedKt.roundToInt()} KT",
                        style = MaterialTheme.typography.labelMedium,
                        color = PhosphorMint
                    )

                    Slider(
                        value = windDirDeg,
                        onValueChange = { windDirDeg = it },
                        valueRange = 0f..360f
                    )
                    Slider(
                        value = windSpeedKt,
                        onValueChange = { windSpeedKt = it },
                        valueRange = 0f..40f
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        StatBox(
                            label = if (headwind >= 0) "Garşy şemal (Head)" else "Arka şemal (Tail)",
                            value = "${abs(headwind)} KT",
                            accent = if (headwind >= 0) PhosphorMint else CautionAmber,
                            modifier = Modifier.weight(1f)
                        )
                        StatBox(
                            label = "Gapdal şemal (Crosswind)",
                            value = "$crosswind KT",
                            accent = if (crosswindWarning) ConflictRed else TelemetryCyan,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // Extra ATC Tool 2: Tower Light Gun Signals Reference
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
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Lightbulb,
                            contentDescription = null,
                            tint = CautionAmber,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = "Mary Tower Light Gun Signallary (7600 NORDO)",
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary
                        )
                    }

                    TrainingCatalog.lightGunSignals.forEach { sig ->
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            shape = MaterialTheme.shapes.small,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Surface(
                                    color = Color(sig.colorCodeHex),
                                    shape = MaterialTheme.shapes.extraSmall,
                                    modifier = Modifier.size(18.dp)
                                ) {}
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = sig.signalNameTk,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = Color(sig.colorCodeHex)
                                    )
                                    Text(
                                        text = "Ýerde: ${sig.groundMeaningTk}",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = TextPrimary
                                    )
                                    Text(
                                        text = "Howada: ${sig.airMeaningTk}",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = TextSecondary
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Interactive UTAM METAR Weather Decoder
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
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Cloud,
                                contentDescription = null,
                                tint = TelemetryCyan,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = "UTAM METAR Howa Kody Derňeýjisi",
                                style = MaterialTheme.typography.titleMedium,
                                color = TextPrimary
                            )
                        }
                        TextButton(
                            onClick = {
                                selectedSampleIdx = (selectedSampleIdx + 1) % TrainingCatalog.metarSamples.size
                            }
                        ) {
                            Text("Başga mysal")
                        }
                    }

                    Text(
                        text = activeSample.stationTitle,
                        style = MaterialTheme.typography.labelMedium,
                        color = PhosphorMint
                    )

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        activeSample.tokens.forEach { tokenInfo ->
                            val isSelected = selectedToken == tokenInfo
                            Surface(
                                color = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                                border = BorderStroke(
                                    1.dp,
                                    if (isSelected) PhosphorMint else MaterialTheme.colorScheme.outline
                                ),
                                shape = MaterialTheme.shapes.extraSmall,
                                modifier = Modifier.clickable { selectedToken = tokenInfo }
                            ) {
                                Text(
                                    text = tokenInfo.token,
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    color = if (isSelected) PhosphorMint else TextPrimary,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }

                    if (selectedToken != null) {
                        Surface(
                            color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.4f),
                            shape = MaterialTheme.shapes.small,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = "${selectedToken!!.token} — ${selectedToken!!.titleTk}",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = TelemetryCyan
                                )
                                Text(
                                    text = selectedToken!!.detailTk,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = TextPrimary
                                )
                            }
                        }
                    }
                }
            }

            // Recent Training Sessions Logbook (Firestore)
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.History,
                            contentDescription = null,
                            tint = PhosphorMint,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "Türgenleşik Žurnaly",
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary
                        )
                    }

                    when (val sState = sessionsState) {
                        is UiState.Loading -> {
                            Text("Ýazgylar ýüklenýär...", style = MaterialTheme.typography.bodyMedium, color = TextMuted)
                        }
                        is UiState.Error -> {
                            Text(sState.message, style = MaterialTheme.typography.bodyMedium, color = ConflictRed)
                        }
                        is UiState.Success -> {
                            if (sState.data.isEmpty()) {
                                Text(
                                    text = "Entek tamamlanan türgenleşik ýazgysy ýok. Radar ýa-da Radigepleşik türgenleşigini tamamlap ýatda saklaň.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = TextSecondary
                                )
                            } else {
                                sState.data.take(8).forEach { session ->
                                    Surface(
                                        color = MaterialTheme.colorScheme.surfaceVariant,
                                        shape = MaterialTheme.shapes.small,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 12.dp, vertical = 10.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = session.moduleType,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = TelemetryCyan
                                                )
                                                Text(
                                                    text = session.title,
                                                    style = MaterialTheme.typography.bodyMedium,
                                                    color = TextPrimary
                                                )
                                            }
                                            Column(horizontalAlignment = Alignment.End) {
                                                Text(
                                                    text = "${session.score} bal",
                                                    style = MaterialTheme.typography.labelLarge,
                                                    color = PhosphorMint
                                                )
                                                Text(
                                                    text = "${session.accuracyPercent}% • ${session.durationSeconds}s",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = TextSecondary
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showEditDialog) {
        var nameInput by remember { mutableStateOf(currentProfile?.displayName ?: "") }
        var callsignInput by remember { mutableStateOf(currentProfile?.controllerCallsign ?: "UTAM-TWR") }

        AlertDialog(
            onDismissRequest = { showEditDialog = false },
            title = { Text("Dispetçer Profilini Üýtgetmek") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = nameInput,
                        onValueChange = { nameInput = it },
                        label = { Text("Adyňyz") },
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = callsignInput,
                        onValueChange = { callsignInput = it },
                        label = { Text("Çagyryş nyşany (mysal: UTAM-TWR)") },
                        singleLine = true
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        traineeViewModel.updateIdentity(nameInput, callsignInput)
                        showEditDialog = false
                    }
                ) {
                    Text("Ýatda sakla")
                }
            },
            dismissButton = {
                TextButton(onClick = { showEditDialog = false }) {
                    Text("Ýatyr")
                }
            }
        )
    }
}

@Composable
private fun ProfileStatsBody(profile: TraineeProfile) {
    val rank = TraineeRank.forXp(profile.totalXp)
    val nextRank = TraineeRank.entries.firstOrNull { it.minXp > profile.totalXp }
    val xpProgress = if (nextRank != null) {
        ((profile.totalXp - rank.minXp).toFloat() / (nextRank.minXp - rank.minXp).coerceAtLeast(1L)).coerceIn(0f, 1f)
    } else 1f

    val phraseAccuracy = if (profile.phraseologyAttempts > 0L) {
        (profile.phraseologyCorrect * 100L / profile.phraseologyAttempts)
    } else 0L

    val totalDrills = TrainingCatalog.readbackDrills.size +
        TrainingCatalog.phraseBuilderDrills.size +
        PhraseologyValidator.voiceDrills.size
    val phraseCompletionPct = if (totalDrills > 0) {
        ((profile.phraseologyDrillsCompleted.size * 100) / totalDrills).coerceIn(0, 100)
    } else 0

    val simHours = profile.totalSimulationSeconds / 3600.0
    val simMinutes = profile.totalSimulationSeconds / 60L
    val simTimeText = if (simMinutes < 60L) {
        "$simMinutes min"
    } else {
        String.format("%.2f sag", simHours)
    }

    Column(
        modifier = Modifier.padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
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
                    imageVector = Icons.Filled.MilitaryTech,
                    contentDescription = null,
                    tint = CautionAmber,
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = "Dereje: ${rank.titleTk}",
                    style = MaterialTheme.typography.titleMedium,
                    color = CautionAmber
                )
            }
            Text(
                text = "${profile.totalXp} XP",
                style = MaterialTheme.typography.labelLarge,
                color = PhosphorMint
            )
        }

        LinearProgressIndicator(
            progress = { xpProgress },
            color = PhosphorMint,
            trackColor = MaterialTheme.colorScheme.surfaceVariant,
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(MaterialTheme.shapes.extraSmall)
        )

        // Detailed Training Progress Statistics
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            StatBox("Simulyasiýa wagty", simTimeText, TelemetryCyan, Modifier.weight(1f))
            StatBox("Sapak tamamlama", "$phraseCompletionPct%", PhosphorMint, Modifier.weight(1f))
            StatBox("Radio Takyklyk", "$phraseAccuracy%", CautionAmber, Modifier.weight(1f))
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            StatBox("Radar Rekord", "${profile.radarBestScore}", TextPrimary, Modifier.weight(1f))
            StatBox("Gondurylan uçar", "${profile.totalLandedAircraft}", TextPrimary, Modifier.weight(1f))
            val totalScenariosCount = RadarScenarios.all.size +
                TrainingCatalog.tacticalScenarios.size +
                MaryAirportCatalog.scenarios.size +
                EmergencyType.entries.size
            StatBox("Ýagdaýlar", "${profile.scenariosCompleted.size}/$totalScenariosCount", TextPrimary, Modifier.weight(1f))
        }

        // Phraseology Lesson Completion Progress Bar
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Timer, contentDescription = null, tint = TextMuted, modifier = Modifier.size(14.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = "ICAO Radigepleşik sapaklary: ${profile.phraseologyDrillsCompleted.size}/$totalDrills",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary
                    )
                }
                Text(
                    text = "$phraseCompletionPct%",
                    style = MaterialTheme.typography.labelSmall,
                    color = TelemetryCyan
                )
            }
            LinearProgressIndicator(
                progress = { phraseCompletionPct / 100f },
                color = TelemetryCyan,
                trackColor = MaterialTheme.colorScheme.surfaceVariant,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(MaterialTheme.shapes.extraSmall)
            )
        }
    }
}

@Composable
private fun StatBox(
    label: String,
    value: String,
    accent: Color = TextPrimary,
    modifier: Modifier = Modifier
) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceVariant,
        shape = MaterialTheme.shapes.small,
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = accent
            )
            Text(text = label, style = MaterialTheme.typography.labelSmall, color = TextMuted)
        }
    }
}
