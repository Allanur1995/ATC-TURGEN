package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.MilitaryTech
import androidx.compose.material.icons.filled.TaskAlt
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.TraineeProfile
import com.example.data.UiState
import com.example.domain.BadgeManager
import com.example.domain.DailyMissionManager
import com.example.ui.theme.CautionAmber
import com.example.ui.theme.PhosphorMint
import com.example.ui.theme.TelemetryCyan
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.viewmodel.TraineeViewModel

@Composable
fun BadgesAndMissionsScreen(
    traineeViewModel: TraineeViewModel,
    onNavigateBack: () -> Unit
) {
    val profileState by traineeViewModel.profileState.collectAsStateWithLifecycle()
    val profile = (profileState as? UiState.Success)?.data ?: TraineeProfile()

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
                    onClick = onNavigateBack,
                    modifier = Modifier.testTag("badges_back_btn")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Yza",
                        tint = TextPrimary
                    )
                }
                Column {
                    Text(
                        text = "Gamification • Bahaşyş we Ýetginlikler",
                        style = MaterialTheme.typography.labelSmall,
                        color = PhosphorMint
                    )
                    Text(
                        text = "Bejergiler we Günlük Tabşyryklar",
                        style = MaterialTheme.typography.headlineMedium,
                        color = TextPrimary
                    )
                }
            }

            // Daily Missions Card
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, TelemetryCyan.copy(alpha = 0.5f)),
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
                            imageVector = Icons.Filled.TaskAlt,
                            contentDescription = null,
                            tint = TelemetryCyan,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = "GÜNLÜK OKUW TABŞYRYKLARY (DAILY MISSIONS)",
                            style = MaterialTheme.typography.titleMedium,
                            color = TelemetryCyan
                        )
                    }

                    DailyMissionManager.missions.forEach { mission ->
                        val isDone = profile.totalXp >= 150L // Simple completion heuristic based on XP
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            shape = MaterialTheme.shapes.small,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = mission.titleTk,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = TextPrimary
                                    )
                                    Text(
                                        text = mission.descriptionTk,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = TextSecondary
                                    )
                                }
                                Surface(
                                    color = if (isDone) PhosphorMint.copy(alpha = 0.2f) else CautionAmber.copy(alpha = 0.2f),
                                    shape = MaterialTheme.shapes.extraSmall
                                ) {
                                    Text(
                                        text = if (isDone) "TAMAMLANYLDY (+${mission.rewardXp} XP)" else "+${mission.rewardXp} XP",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (isDone) PhosphorMint else CautionAmber,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Text(
                text = "ÖŇÜMÇILIK BADAÝLARY (VISUAL BADGES)",
                style = MaterialTheme.typography.labelMedium,
                color = CautionAmber
            )

            BadgeManager.allBadges.forEach { badge ->
                val unlocked = badge.isUnlocked(profile)
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = if (unlocked) MaterialTheme.colorScheme.surface else MaterialTheme.colorScheme.surface.copy(alpha = 0.7f)
                    ),
                    border = BorderStroke(
                        1.dp,
                        if (unlocked) Color(badge.colorHex) else MaterialTheme.colorScheme.outline
                    ),
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("badge_card_${badge.id}")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Surface(
                            color = Color(badge.colorHex).copy(alpha = 0.2f),
                            shape = MaterialTheme.shapes.medium,
                            modifier = Modifier.size(50.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = badge.iconEmoji,
                                    style = MaterialTheme.typography.headlineSmall
                                )
                            }
                        }

                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = badge.titleTk,
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = if (unlocked) TextPrimary else TextMuted
                                )
                            }
                            Text(
                                text = badge.descriptionTk,
                                style = MaterialTheme.typography.bodyMedium,
                                color = if (unlocked) TextSecondary else TextMuted
                            )
                        }

                        Surface(
                            color = if (unlocked) PhosphorMint.copy(alpha = 0.2f) else MaterialTheme.colorScheme.surfaceVariant,
                            shape = MaterialTheme.shapes.extraSmall
                        ) {
                            Text(
                                text = if (unlocked) "AÇYLDY" else "GULPLANAN",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (unlocked) PhosphorMint else TextMuted,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}
