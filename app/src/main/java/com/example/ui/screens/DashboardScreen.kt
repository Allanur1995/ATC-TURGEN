package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.FlightLand
import androidx.compose.material.icons.filled.FlightTakeoff
import androidx.compose.material.icons.filled.Leaderboard
import androidx.compose.material.icons.filled.Radar
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.TraineeProfile
import com.example.data.TraineeRank
import com.example.data.UiState
import com.example.domain.PhraseologyValidator
import com.example.domain.TrainingCatalog
import com.example.ui.theme.CautionAmber
import com.example.ui.theme.PhosphorMint
import com.example.ui.theme.TelemetryCyan
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.viewmodel.TraineeViewModel

@Composable
fun DashboardScreen(
    traineeViewModel: TraineeViewModel,
    onNavigateToRadar: () -> Unit,
    onNavigateToPhraseology: () -> Unit,
    onNavigateToMaryAirport: () -> Unit,
    onNavigateToScenarios: () -> Unit,
    onNavigateToLeaderboard: () -> Unit,
    onNavigateToProfile: () -> Unit
) {
    val profileState by traineeViewModel.profileState.collectAsStateWithLifecycle()
    val profile = (profileState as? UiState.Success)?.data ?: TraineeProfile()
    val rank = TraineeRank.forXp(profile.totalXp)

    val totalDrills = TrainingCatalog.readbackDrills.size +
        TrainingCatalog.phraseBuilderDrills.size +
        PhraseologyValidator.voiceDrills.size
    val phraseCompletionPct = if (totalDrills > 0) {
        ((profile.phraseologyDrillsCompleted.size * 100) / totalDrills).coerceIn(0, 100)
    } else 0
    val simMinutes = profile.totalSimulationSeconds / 60L
    val simHoursFormatted = String.format("%.1f sag", profile.totalSimulationSeconds / 3600.0)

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
            // Mary International Airport (UTAM) Header Hero
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                shape = MaterialTheme.shapes.large,
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(155.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_tower_hero_1795802459170),
                        contentDescription = "Mary Halkara Howa Menzili",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    listOf(
                                        Color.Transparent,
                                        MaterialTheme.colorScheme.surface.copy(alpha = 0.95f)
                                    )
                                )
                            )
                    )
                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Surface(
                                color = MaterialTheme.colorScheme.primaryContainer,
                                shape = MaterialTheme.shapes.extraSmall
                            ) {
                                Text(
                                    text = "UTAM / MYP • MARY",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = PhosphorMint,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                            Text(
                                text = "ELEV 728 FT • TWR 122.200",
                                style = MaterialTheme.typography.labelSmall,
                                color = TelemetryCyan
                            )
                        }
                        Text(
                            text = "Salam, ${profile.displayName}!",
                            style = MaterialTheme.typography.titleLarge,
                            color = TextPrimary
                        )
                        Text(
                            text = "${profile.controllerCallsign} • Dereje: ${rank.titleTk} (${profile.totalXp} XP)",
                            style = MaterialTheme.typography.bodyMedium,
                            color = CautionAmber
                        )
                    }
                }
            }

            // Quick Progress Summary Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                DashboardMetricChip(
                    label = "Simulyasiýa",
                    value = if (simMinutes < 60) "${simMinutes} min" else simHoursFormatted,
                    accent = PhosphorMint,
                    modifier = Modifier.weight(1f)
                )
                DashboardMetricChip(
                    label = "Radigepleşik",
                    value = "$phraseCompletionPct%",
                    accent = TelemetryCyan,
                    modifier = Modifier.weight(1f)
                )
                DashboardMetricChip(
                    label = "Radar Rekord",
                    value = "${profile.radarBestScore}",
                    accent = CautionAmber,
                    modifier = Modifier.weight(1f)
                )
            }

            // Active UTAM ATIS & Runway Strip
            Surface(
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.FlightTakeoff,
                            contentDescription = null,
                            tint = TelemetryCyan,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "MARY ATIS INFO ALFA • METEO 128.300 MHz",
                            style = MaterialTheme.typography.labelSmall,
                            color = TelemetryCyan
                        )
                    }
                    Text(
                        text = "RWY 17R (3800m) & RWY 17L (2800m) işjeň • Şemal 170°/12KT • Görünüş 10km+ • QNH 1016 hPa",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextPrimary
                    )
                }
            }

            Text(
                text = "OKUW TÜRGENLEŞIK MODULLARY",
                style = MaterialTheme.typography.labelMedium,
                color = TextMuted
            )

            // Primary Navigation Cards: Radar Simulator & ICAO Phraseology
            DashboardModuleCard(
                icon = Icons.Filled.Radar,
                badgeText = "ESASY SIMULÝATOR",
                title = "UTAM Radar Simulyatory",
                description = "Mary Howa Menzilinde uçarlara kurs, belentlik we tizlik berip RWY 17R/17L gonuşyny dolandyryň.",
                accentColor = PhosphorMint,
                onClick = onNavigateToRadar,
                testTag = "dash_radar_card"
            )

            DashboardModuleCard(
                icon = Icons.Filled.RecordVoiceOver,
                badgeText = "ICAO STANDARTY • SESLI (STT)",
                title = "ICAO Radigepleşik",
                description = "Readback ýalňyşlyklaryny tapyň, sözlem düzüň we mikrofon arkaly gepläp ICAO protokolyny barlaň.",
                accentColor = TelemetryCyan,
                onClick = onNavigateToPhraseology,
                testTag = "dash_phraseology_card"
            )

            DashboardModuleCard(
                icon = Icons.Filled.FlightLand,
                badgeText = "UTAM / UMAM ÝÖRITE MODUL",
                title = "Mary Halkara Howa Menzili",
                description = "RWY 17R/17L we 35L/35R zolak konfigurasiýalary, ýerli uçuş aýlaw shemalary we aerodrom ýagdaýlary.",
                accentColor = PhosphorMint,
                onClick = onNavigateToMaryAirport,
                testTag = "dash_mary_airport_card"
            )

            DashboardModuleCard(
                icon = Icons.Filled.Shield,
                badgeText = "GYSSAGLY GENERATOR • TAKTIKA",
                title = "Gyssagly Ýagdaý Generatory",
                description = "Tötänleýin döredilýän hereketlendiriji näsazlygy, guş çaknyşmasy, kabin basyşy we howpsuzlyk ýagdaýlary.",
                accentColor = CautionAmber,
                onClick = onNavigateToScenarios,
                testTag = "dash_scenarios_card"
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                CompactActionCard(
                    icon = Icons.Filled.Leaderboard,
                    title = "Reýting",
                    subtitle = "Dispetçer ballary",
                    accentColor = PhosphorMint,
                    onClick = onNavigateToLeaderboard,
                    modifier = Modifier.weight(1f),
                    testTag = "dash_leaderboard_card"
                )
                CompactActionCard(
                    icon = Icons.Filled.School,
                    title = "Profil & Gurallar",
                    subtitle = "METAR, Şemal, Light Gun",
                    accentColor = TelemetryCyan,
                    onClick = onNavigateToProfile,
                    modifier = Modifier.weight(1f),
                    testTag = "dash_profile_card"
                )
            }
        }
    }
}

@Composable
private fun DashboardMetricChip(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        shape = MaterialTheme.shapes.medium,
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = accent
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = TextMuted
            )
        }
    }
}

@Composable
private fun DashboardModuleCard(
    icon: ImageVector,
    badgeText: String,
    title: String,
    description: String,
    accentColor: Color,
    onClick: () -> Unit,
    testTag: String
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.45f)),
        shape = MaterialTheme.shapes.large,
        modifier = Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.large)
            .clickable(onClick = onClick)
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Surface(
                color = accentColor.copy(alpha = 0.16f),
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier.size(52.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = accentColor,
                        modifier = Modifier.size(28.dp)
                    )
                }
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = badgeText,
                    style = MaterialTheme.typography.labelSmall,
                    color = accentColor
                )
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = TextPrimary
                )
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )
            }
            Icon(
                imageVector = Icons.Filled.ChevronRight,
                contentDescription = "Aç",
                tint = accentColor
            )
        }
    }
}

@Composable
private fun CompactActionCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    accentColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    testTag: String
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        shape = MaterialTheme.shapes.medium,
        modifier = modifier
            .clip(MaterialTheme.shapes.medium)
            .clickable(onClick = onClick)
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = accentColor,
                modifier = Modifier.size(24.dp)
            )
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary
                )
            }
        }
    }
}
