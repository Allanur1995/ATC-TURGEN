package com.example.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.LeaderboardEntry
import com.example.data.TraineeProfile
import com.example.data.TraineeRepository
import com.example.data.TrainingSession
import com.example.data.UiState
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class TraineeViewModel(
    private val repository: TraineeRepository,
    private val currentUserId: String,
    private val defaultDisplayName: String,
    private val preferredCallsign: String = "UTAM-TWR"
) : ViewModel() {

    val profileState: StateFlow<UiState<TraineeProfile?>> = repository.observeProfile(currentUserId)
        .map<TraineeProfile?, UiState<TraineeProfile?>> { UiState.Success(it) }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val rootError = firestoreError ?: error
            Log.w(TAG, "Error observing profile", rootError)
            emit(UiState.Error(rootError.message ?: "Profil ýüklenip bilinmedi"))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = UiState.Loading
        )

    val sessionsState: StateFlow<UiState<List<TrainingSession>>> = repository.observeSessions(currentUserId)
        .map<List<TrainingSession>, UiState<List<TrainingSession>>> { UiState.Success(it) }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val rootError = firestoreError ?: error
            Log.w(TAG, "Error observing sessions", rootError)
            emit(UiState.Error(rootError.message ?: "Žurnal ýüklenip bilinmedi"))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = UiState.Loading
        )

    val leaderboardState: StateFlow<UiState<List<LeaderboardEntry>>> = repository.observeLeaderboard(currentUserId)
        .map<List<LeaderboardEntry>, UiState<List<LeaderboardEntry>>> { UiState.Success(it) }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val rootError = firestoreError ?: error
            Log.w(TAG, "Error observing leaderboard", rootError)
            emit(UiState.Error(rootError.message ?: "Reýting ýüklenip bilinmedi"))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = UiState.Loading
        )

    private val _statusBanner = MutableStateFlow<String?>(null)
    val statusBanner: StateFlow<String?> = _statusBanner.asStateFlow()

    init {
        viewModelScope.launch {
            repository.ensureProfile(currentUserId, defaultDisplayName, preferredCallsign)
        }
    }

    fun clearBanner() {
        _statusBanner.value = null
    }

    fun updateIdentity(displayName: String, callsign: String) {
        viewModelScope.launch {
            val result = repository.updateIdentity(currentUserId, displayName, callsign)
            _statusBanner.value = if (result.isSuccess) {
                "Profil we çagyryş nyşany täzelendi."
            } else {
                result.exceptionOrNull()?.localizedMessage ?: "Täzelemek başartmady."
            }
        }
    }

    fun saveRadarSession(
        scenarioId: String,
        title: String,
        score: Long,
        landed: Long,
        conflicts: Long,
        durationSeconds: Long
    ) {
        viewModelScope.launch {
            val accuracy = (100L - (conflicts * 15L)).coerceIn(20L, 100L)
            val result = repository.recordTrainingSession(
                userId = currentUserId,
                moduleType = "RADAR",
                title = title,
                scenarioId = scenarioId,
                score = score,
                accuracyPercent = accuracy,
                aircraftHandled = landed,
                conflictsCount = conflicts,
                durationSeconds = durationSeconds,
                landedDelta = landed
            )
            _statusBanner.value = if (result.isSuccess) {
                "UTAM Radar netijesi (+${(score / 5L).coerceIn(25L, 400L)} XP) we Reýting täzelendi!"
            } else {
                "Saklamak başartmady: ${result.exceptionOrNull()?.localizedMessage ?: "Näbelli ýalňyşlyk"}"
            }
        }
    }

    fun savePhraseologySession(
        title: String,
        correct: Long,
        attempts: Long,
        completedDrillIds: List<String>,
        durationSeconds: Long
    ) {
        if (attempts <= 0L) return
        viewModelScope.launch {
            val accuracy = ((correct * 100L) / attempts).coerceIn(0L, 100L)
            val score = correct * 120L
            val result = repository.recordTrainingSession(
                userId = currentUserId,
                moduleType = "PHRASEOLOGY",
                title = title,
                scenarioId = null,
                completedDrillIds = completedDrillIds,
                score = score,
                accuracyPercent = accuracy,
                aircraftHandled = attempts,
                conflictsCount = (attempts - correct).coerceAtLeast(0L),
                durationSeconds = durationSeconds,
                phraseologyCorrectDelta = correct,
                phraseologyAttemptsDelta = attempts
            )
            _statusBanner.value = if (result.isSuccess) {
                "Radigepleşik netijesi (+${(score / 5L).coerceIn(25L, 400L)} XP) we Reýting täzelendi!"
            } else {
                "Saklamak başartmady: ${result.exceptionOrNull()?.localizedMessage ?: "Näbelli ýalňyşlyk"}"
            }
        }
    }

    fun saveScenarioResult(
        scenarioId: String,
        title: String,
        isOptimal: Boolean
    ) {
        viewModelScope.launch {
            val score = if (isOptimal) 300L else 80L
            val accuracy = if (isOptimal) 100L else 40L
            val result = repository.recordTrainingSession(
                userId = currentUserId,
                moduleType = "SCENARIO",
                title = title,
                scenarioId = if (isOptimal) scenarioId else null,
                score = score,
                accuracyPercent = accuracy,
                aircraftHandled = 1L,
                conflictsCount = if (isOptimal) 0L else 1L,
                durationSeconds = 45L
            )
            if (result.isSuccess) {
                val xp = (score / 5L).coerceIn(25L, 400L)
                _statusBanner.value = if (isOptimal) {
                    "Ýagdaý üstünlikli çözüldi (+$xp XP) we Reýting täzelendi!"
                } else {
                    "Ýagdaý tamamlandy (+$xp XP). Täzeden synanyşyp bilersiňiz."
                }
            }
        }
    }

    private companion object {
        const val TAG = "TraineeVM"
        const val STOP_TIMEOUT_MILLIS = 5000L
    }
}
