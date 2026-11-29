package com.example.data

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

@Keep
@IgnoreExtraProperties
data class TraineeProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "Dispetçer",
    val controllerCallsign: String = "UTAM-TWR",
    val totalXp: Long = 0L,
    val radarBestScore: Long = 0L,
    val phraseologyBestScore: Long = 0L,
    val totalLandedAircraft: Long = 0L,
    val phraseologyCorrect: Long = 0L,
    val phraseologyAttempts: Long = 0L,
    val phraseologyDrillsCompleted: List<String> = emptyList(),
    val totalSimulationSeconds: Long = 0L,
    val scenariosCompleted: List<String> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class TrainingSession(
    @DocumentId val id: String = "",
    val userId: String = "",
    val moduleType: String = "RADAR",
    val title: String = "",
    val score: Long = 0L,
    val accuracyPercent: Long = 0L,
    val aircraftHandled: Long = 0L,
    val conflictsCount: Long = 0L,
    val durationSeconds: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class LeaderboardEntry(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "Dispetçer",
    val controllerCallsign: String = "UTAM-TWR",
    val totalXp: Long = 0L,
    val radarBestScore: Long = 0L,
    val phraseologyScore: Long = 0L,
    val totalLandedAircraft: Long = 0L,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

enum class TraineeRank(val titleTk: String, val minXp: Long) {
    TRAINEE("Stažýor", 0L),
    JUNIOR("Kiçi Dispetçer", 300L),
    SENIOR("Uly Dispetçer", 1000L),
    CHIEF("Baş Dispetçer", 2500L);

    companion object {
        fun forXp(xp: Long): TraineeRank {
            return entries.lastOrNull { xp >= it.minXp } ?: TRAINEE
        }
    }
}
